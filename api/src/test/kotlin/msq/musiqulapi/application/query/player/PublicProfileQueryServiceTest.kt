@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.application.query.player

import msq.musiqulapi.DatabaseTest
import msq.musiqulapi.application.command.collab.application.ApplicationCommandService
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.InstrumentType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandService
import msq.musiqulapi.application.command.player.RegisterProfileInput
import msq.musiqulapi.application.command.player.RegisterProfileService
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

class PublicProfileQueryServiceTest : DatabaseTest() {
  @Autowired lateinit var sut: PublicProfileQueryService

  @Autowired lateinit var registerProfileService: RegisterProfileService

  @Autowired lateinit var recruitCommandService: RecruitCommandService

  @Autowired lateinit var applicationCommandService: ApplicationCommandService

  @Autowired lateinit var dsl: DSLContext

  private fun newPlayer(): UUID = UUID.randomUUID().also {
    dsl.execute("insert into musiqul_command.player (player_id) values (?)", it)
  }

  private fun registerProfile(
    player: UUID,
    birthYearPublic: Boolean = true,
    instruments: List<Instrument> = listOf(Instrument.DRUM, Instrument.VOCAL),
    introduction: String = "よろしくお願いします",
  ) = registerProfileService.save(
    RegisterProfileInput(
      player,
      "名前",
      Year.now().value - 25,
      birthYearPublic,
      instruments,
      introduction,
    ),
  )

  private fun recruit(owner: UUID) = recruitCommandService
    .recruit(
      RecruitCommandInput(
        owner = owner,
        ownerInstruments = emptyList(),
        songTitle = "曲",
        artist = "",
        name = "コラボ",
        genre = emptyList(),
        deadline = Instant.now().plus(7, ChronoUnit.DAYS),
        generations = emptySet(),
        requiredGenders = emptySet(),
        recruitedInstruments = mapOf(InstrumentType.DRUM to 3),
        memo = "",
      ),
    ).getOrNull()!!
    .id

  @Test
  fun 公開プロフィールは名前と世代と楽器の並び順の担当楽器と自己紹介を返す() {
    val player = newPlayer()
    registerProfile(player)

    assertEquals(
      PublicProfile(
        playerId = player,
        name = "名前",
        generation = Generation.TWENTIES,
        instruments = listOf(Instrument.VOCAL, Instrument.DRUM),
        introduction = "よろしくお願いします",
        collabCount = 0,
      ),
      sut.find(player),
    )
  }

  @Test
  fun 生まれた年を公開していなければ世代は出ず保存し直すと内容が変わる() {
    val player = newPlayer()
    registerProfile(player)
    registerProfile(
      player,
      birthYearPublic = false,
      instruments = listOf(Instrument.PIANO),
      introduction = "",
    )

    val profile = sut.find(player)!!
    assertNull(profile.generation)
    assertEquals(listOf(Instrument.PIANO), profile.instruments)
    assertEquals("", profile.introduction)
  }

  @Test
  fun コラボ参加数は承認された応募だけを数える() {
    val owner = newPlayer()
    registerProfile(owner)
    val player = newPlayer()
    registerProfile(player)
    val first = recruit(owner)
    val second = recruit(owner)
    val third = recruit(owner)
    applicationCommandService.approve(
      applicationCommandService.apply(first, player, Instrument.DRUM).getOrNull()!!,
      owner,
    )
    applicationCommandService.reject(
      applicationCommandService.apply(second, player, Instrument.DRUM).getOrNull()!!,
      owner,
    )
    applicationCommandService.apply(third, player, Instrument.DRUM)

    assertEquals(1, sut.find(player)!!.collabCount)
  }

  @Test
  fun プロフィールを登録していなければ見つからない() {
    assertNull(sut.find(newPlayer()))
    assertNull(sut.find(UUID.randomUUID()))
  }
}
