@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.application.command.collab.recruit

import msq.musiqulapi.DatabaseTest
import msq.musiqulapi.application.command.player.RegisterProfileInput
import msq.musiqulapi.application.command.player.RegisterProfileService
import msq.musiqulapi.domain.model.collab.recruitment.RecruitError
import msq.musiqulapi.domain.model.collab.recruitment.RecruitedEvent
import msq.musiqulapi.domain.model.util.Instrument
import org.jooq.DSLContext
import org.jooq.impl.DSL.table
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Import
import org.springframework.context.event.EventListener
import java.time.Instant
import java.util.UUID

@Import(RecruitCommandTransactionTest.Config::class)
class RecruitCommandTransactionTest : DatabaseTest() {
  @Autowired lateinit var sut: RecruitCommandService

  @Autowired lateinit var dsl: DSLContext

  @Autowired lateinit var registerProfileService: RegisterProfileService

  @Autowired lateinit var failingListener: FailingListener

  class FailingListener {
    var fail = false

    @EventListener
    fun on(event: RecruitedEvent) {
      if (fail) throw IllegalStateException("イベントの処理に失敗した")
    }
  }

  @TestConfiguration
  class Config {
    @Bean
    fun failingListener() = FailingListener()
  }

  @AfterEach
  fun tearDown() {
    failingListener.fail = false
  }

  private fun input(
    owner: UUID,
    name: String = "トランザクションのテスト",
    deadline: Instant = Instant.now().plusSeconds(3600),
    drums: Short = 1,
  ) = RecruitCommandInput(
    owner = owner,
    ownerInstruments = listOf(RecruitCommandInput.InstrumentType.GUITAR),
    songTitle = "テストの曲",
    artist = "",
    name = name,
    genre = listOf(RecruitCommandInput.MusicGenreType.ROCK),
    deadline = deadline,
    generations = setOf(RecruitCommandInput.GenerationType.TWENTIES),
    requiredGenders = emptySet(),
    recruitedInstruments = mapOf(RecruitCommandInput.InstrumentType.DRUM to drums),
    memo = "",
  )

  private fun newPlayerWithoutProfile(): UUID {
    val id = UUID.randomUUID()
    dsl.execute("insert into musiqul_command.player (player_id) values (?)", id)
    return id
  }

  private fun registerProfile(player: UUID) = registerProfileService.save(
    RegisterProfileInput(player, "募集者", 1995, true, listOf(Instrument.GUITAR), ""),
  )

  private fun newPlayer(): UUID = newPlayerWithoutProfile().also(::registerProfile)

  private fun countRecruitments(owner: UUID, tableName: String = "musiqul_command.recruitment") =
    dsl.fetchCount(
      table(tableName),
      org.jooq.impl.DSL
        .field("owner_id")
        .eq(owner),
    )

  private fun countRows(tableName: String, recruitmentId: UUID) = dsl.fetchCount(
    table(tableName),
    org.jooq.impl.DSL
      .field("recruitment_id")
      .eq(recruitmentId),
  )

  @Test
  fun イベントの処理が成功すれば募集が保存される() {
    val owner = newPlayer()

    val output = sut.recruit(input(owner)).getOrNull()!!

    assertEquals(1, countRecruitments(owner))
    assertEquals(1, countRows("musiqul_command.recruitment_recruited_instrument", output.id))
  }

  @Test
  fun イベントの処理が失敗したら募集の保存も取り消される() {
    val owner = newPlayer()
    failingListener.fail = true

    assertThrows<IllegalStateException> { sut.recruit(input(owner)) }

    assertEquals(0, countRecruitments(owner))
  }

  @Test
  fun プロフィールを登録するまでは募集を作れず何も保存されない() {
    val owner = newPlayerWithoutProfile()

    assertEquals(RecruitError.ProfileRequired, sut.recruit(input(owner)).leftOrNull())
    assertEquals(0, countRecruitments(owner))
    assertEquals(0, countRecruitments(owner, "musiqul_query.recruitment"))

    registerProfile(owner)
    assertNull(sut.recruit(input(owner)).leftOrNull())
    assertEquals(1, countRecruitments(owner))
    assertEquals(1, countRecruitments(owner, "musiqul_query.recruitment"))
  }

  private fun assertRefusedWithoutSaving(expected: RecruitError, input: RecruitCommandInput) {
    assertEquals(expected, sut.recruit(input).leftOrNull())
    assertEquals(0, countRecruitments(input.owner))
    assertEquals(0, countRecruitments(input.owner, "musiqul_query.recruitment"))
  }

  @Test
  fun 締切が過ぎた募集は作れず何も保存されない() {
    val owner = newPlayer()

    assertRefusedWithoutSaving(
      RecruitError.DeadlinePassed,
      input(owner, deadline = Instant.parse("2020-01-01T00:00:00Z")),
    )
  }

  @Test
  fun 名前が空や空白だけの募集は作れず何も保存されない() {
    val owner = newPlayer()

    for (name in listOf("", "   ", "\u3000")) {
      assertRefusedWithoutSaving(RecruitError.InvalidName, input(owner, name = name))
    }
  }

  @Test
  fun 募集する人数が1から99の外なら作れず何も保存されない() {
    val owner = newPlayer()

    for (drums in listOf<Short>(0, -1, 100, 999)) {
      assertRefusedWithoutSaving(
        RecruitError.InvalidRecruitedInstruments,
        input(owner, drums = drums),
      )
    }
  }

  @Test
  fun 募集する人数は1から99までなら作れる() {
    val owner = newPlayer()

    assertNull(sut.recruit(input(owner, drums = 1)).leftOrNull())
    assertNull(sut.recruit(input(owner, drums = 99)).leftOrNull())

    assertEquals(2, countRecruitments(owner, "musiqul_query.recruitment"))
  }
}
