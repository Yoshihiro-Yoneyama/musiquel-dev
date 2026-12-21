@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.application.query.colab.my_recruitment

import msq.musiqulapi.DatabaseTest
import msq.musiqulapi.application.command.collab.application.ApplicationCommandService
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.InstrumentType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandService
import msq.musiqulapi.application.command.player.RegisterProfileInput
import msq.musiqulapi.application.command.player.RegisterProfileService
import msq.musiqulapi.application.query.colab.RecruitedPart
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import org.jooq.DSLContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.time.Year
import java.time.temporal.ChronoUnit
import java.util.UUID

class MyRecruitmentsQueryServiceTest : DatabaseTest() {
  @Autowired lateinit var sut: MyRecruitmentsQueryService

  @Autowired lateinit var recruitCommandService: RecruitCommandService

  @Autowired lateinit var applicationCommandService: ApplicationCommandService

  @Autowired lateinit var registerProfileService: RegisterProfileService

  @Autowired lateinit var dsl: DSLContext

  private fun newPlayer(name: String = "利用者", birthYearPublic: Boolean = true): UUID =
    UUID.randomUUID().also {
      dsl.execute("insert into musiqul_command.player (player_id) values (?)", it)
      registerProfile(it, name, birthYearPublic)
    }

  private fun registerProfile(player: UUID, name: String, birthYearPublic: Boolean) {
    registerProfileService.save(
      RegisterProfileInput(
        playerId = player,
        name = name,
        birthYear = Year.now().value - 25,
        birthYearPublic = birthYearPublic,
        instruments = listOf(Instrument.DRUM),
        introduction = "",
      ),
    )
  }

  private fun recruit(owner: UUID, deadline: Instant = Instant.now().plus(7, ChronoUnit.DAYS)) =
    recruitCommandService
      .recruit(
        RecruitCommandInput(
          owner = owner,
          ownerInstruments = emptyList(),
          songTitle = "曲",
          artist = "アーティスト",
          name = "コラボ",
          genre = emptyList(),
          deadline = deadline,
          generations = emptySet(),
          requiredGenders = emptySet(),
          recruitedInstruments = mapOf(InstrumentType.GUITAR to 1, InstrumentType.DRUM to 2),
          memo = "",
        ),
      ).getOrNull()!!
      .id

  private fun apply(
    recruitment: UUID,
    instrument: Instrument,
    name: String = "応募者",
    birthYearPublic: Boolean = true,
  ): Pair<UUID, UUID> {
    val applicant = newPlayer(name, birthYearPublic)
    val id = applicationCommandService.apply(recruitment, applicant, instrument).getOrNull()!!
    return applicant to id
  }

  @Test
  fun 自分の募集だけを締め切り日の新しい順に楽器の並び順のパートごとの参加人数と承認待ちの件数つきで返す() {
    val owner = newPlayer()
    val earlier = recruit(owner, Instant.now().plus(3, ChronoUnit.DAYS))
    val later = recruit(owner, Instant.now().plus(10, ChronoUnit.DAYS))
    recruit(newPlayer())
    val (_, approved) = apply(earlier, Instrument.DRUM)
    val (_, rejected) = apply(earlier, Instrument.DRUM)
    apply(earlier, Instrument.GUITAR)
    applicationCommandService.approve(approved, owner)
    applicationCommandService.reject(rejected, owner)

    val items = sut.list(owner)

    assertEquals(listOf(later, earlier), items.map { it.id })
    val earlierItem = items.last()
    assertEquals(RecruitmentStatus.OPEN, earlierItem.status)
    assertEquals(
      listOf(
        RecruitedPart(Instrument.GUITAR, approved = 0, capacity = 1),
        RecruitedPart(Instrument.DRUM, approved = 1, capacity = 2),
      ),
      earlierItem.parts,
    )
    assertEquals(1, earlierItem.pendingCount)
    assertEquals(0, items.first().pendingCount)
  }

  @Test
  fun 全パートが埋まって締まった募集も一覧に締切で出る() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    listOf(Instrument.GUITAR, Instrument.DRUM, Instrument.DRUM).forEach {
      applicationCommandService.approve(apply(recruitment, it).second, owner)
    }

    assertEquals(RecruitmentStatus.CLOSE, sut.list(owner).single().status)
  }

  @Test
  fun 応募者一覧は応募した順で名前と状況を返し世代は生まれた年を公開している人だけ出す() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    val (publicApplicant, first) =
      apply(
        recruitment,
        Instrument.DRUM,
        "公開さん",
        birthYearPublic = true,
      )
    val (_, second) = apply(recruitment, Instrument.GUITAR, "非公開さん", birthYearPublic = false)
    applicationCommandService.reject(second, owner)

    val result = sut.findApplicants(recruitment, owner)!!

    assertEquals(recruitment, result.recruitment.id)
    assertEquals(listOf(first, second), result.applicants.map { it.applicationId })
    val (a, b) = result.applicants
    assertEquals("公開さん", a.name)
    assertEquals(publicApplicant, a.applicantId)
    assertEquals(Generation.TWENTIES, a.generation)
    assertEquals(ApplicationStatus.PENDING, a.status)
    assertEquals("非公開さん", b.name)
    assertNull(b.generation)
    assertEquals(ApplicationStatus.REJECTED, b.status)
    assertEquals(Instrument.GUITAR, b.instrument)
  }

  @Test
  fun 生まれた年を非公開に変えると応募者一覧の世代も消える() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    val (applicant, _) = apply(recruitment, Instrument.DRUM, "名前", birthYearPublic = true)
    registerProfile(applicant, "名前", birthYearPublic = false)

    assertNull(
      sut
        .findApplicants(recruitment, owner)!!
        .applicants
        .single()
        .generation,
    )
  }

  @Test
  fun 他人の募集とない募集の応募者一覧は見られない() {
    val recruitment = recruit(newPlayer())

    assertNull(sut.findApplicants(recruitment, newPlayer()))
    assertNull(sut.findApplicants(UUID.randomUUID(), newPlayer()))
  }
}
