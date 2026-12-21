@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.application.query.colab.collab_for_search

import msq.musiqulapi.DatabaseTest
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandService
import msq.musiqulapi.application.command.player.RegisterProfileInput
import msq.musiqulapi.application.command.player.RegisterProfileService
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.recruitment.Artist
import msq.musiqulapi.domain.model.collab.recruitment.DeadLine
import msq.musiqulapi.domain.model.collab.recruitment.Memo
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentClosedEvent
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentEditedEvent
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentName
import msq.musiqulapi.domain.model.collab.recruitment.RequiredInstrumentsAndCounts
import msq.musiqulapi.domain.model.collab.recruitment.SongTitle
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable
import msq.musiqulapi.lib.NonEmptyMap
import org.jooq.DSLContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class CollabForSearchProjectorTest : DatabaseTest() {
  @Autowired lateinit var recruitCommandService: RecruitCommandService

  @Autowired lateinit var projector: CollabForSearchProjector

  @Autowired lateinit var registerProfileService: RegisterProfileService

  @Autowired lateinit var dsl: DSLContext

  private val t = RecruitmentForSearchTable
  private val deadline = Instant.now().plus(7, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MICROS)

  private fun newPlayer(): UUID {
    val id = UUID.randomUUID()
    dsl.execute("insert into musiqul_command.player (player_id) values (?)", id)
    registerProfileService.save(
      RegisterProfileInput(id, "募集者", 1995, true, listOf(Instrument.GUITAR), ""),
    )
    return id
  }

  private fun recruit(owner: UUID): UUID = recruitCommandService
    .recruit(
      RecruitCommandInput(
        owner = owner,
        ownerInstruments = listOf(RecruitCommandInput.InstrumentType.GUITAR),
        songTitle = "桜",
        artist = "X JAPAN",
        name = "読み取りモデルのテスト",
        genre =
        listOf(
          RecruitCommandInput.MusicGenreType.ROCK,
          RecruitCommandInput.MusicGenreType.METAL,
        ),
        deadline = deadline,
        generations = setOf(RecruitCommandInput.GenerationType.TWENTIES),
        requiredGenders = emptySet(),
        recruitedInstruments =
        mapOf(
          RecruitCommandInput.InstrumentType.DRUM to 1.toShort(),
          RecruitCommandInput.InstrumentType.VOCAL to 2.toShort(),
        ),
        memo = "よろしくお願いします",
      ),
    ).getOrNull()!!
    .id

  private fun row(id: UUID) = dsl.selectFrom(t.TABLE).where(t.RECRUITMENT_ID.eq(id)).fetchOne()!!

  @Test
  fun 募集を作ると読み取りモデルに全項目が入る() {
    val owner = newPlayer()

    val id = recruit(owner)

    val row = row(id)
    assertEquals(owner, row[t.OWNER_ID])
    assertEquals("読み取りモデルのテスト", row[t.NAME])
    assertEquals("桜", row[t.SONG_TITLE])
    assertEquals("X JAPAN", row[t.ARTIST])
    assertEquals(setOf("ROCK", "METAL"), row[t.GENRES]!!.toSet())
    assertEquals(listOf("GUITAR"), row[t.OWNER_INSTRUMENTS]!!.toList())
    val counts =
      dsl
        .fetch(
          "select key, value::int from jsonb_each_text(cast(? as jsonb))",
          row[t.RECRUITED_INSTRUMENTS]!!.data(),
        ).associate { it.get(0, String::class.java) to it.get(1, Int::class.java) }
    assertEquals(mapOf("DRUM" to 1, "VOCAL" to 2), counts)
    assertEquals(listOf("TWENTIES"), row[t.REQUIRED_GENERATIONS]!!.toList())
    assertEquals(emptyList<String>(), row[t.REQUIRED_GENDERS]!!.toList())
    assertEquals(deadline, row.get(t.DEADLINE, Instant::class.java))
    assertEquals("よろしくお願いします", row[t.MEMO])
    assertEquals("OPEN", row[t.STATUS])
  }

  @Test
  fun 編集のイベントで内容が書き換わり募集者は変わらない() {
    val owner = newPlayer()
    val id = recruit(owner)

    projector.on(
      RecruitmentEditedEvent(
        DomainEventId(UUID.randomUUID()),
        RecruitmentId.from(id),
        listOf(Instrument.PIANO),
        SongTitle(""),
        Artist("アーティスト"),
        RecruitmentName("編集後"),
        listOf(MusicGenre.JAZZ),
        DeadLine(deadline),
        setOf(Generation.THIRTIES),
        setOf(Gender.OTHER),
        RequiredInstrumentsAndCounts(NonEmptyMap(mapOf(Instrument.GUITAR to 3.toShort()))),
        Memo(""),
      ),
    )

    val row = row(id)
    assertEquals(owner, row[t.OWNER_ID])
    assertEquals("編集後", row[t.NAME])
    assertEquals(listOf("JAZZ"), row[t.GENRES]!!.toList())
    assertEquals(listOf("OTHER"), row[t.REQUIRED_GENDERS]!!.toList())
    assertEquals("OPEN", row[t.STATUS])
  }

  @Test
  fun 締め切りのイベントでCLOSEになる() {
    val id = recruit(newPlayer())

    projector.on(RecruitmentClosedEvent(DomainEventId(UUID.randomUUID()), RecruitmentId.from(id)))

    assertEquals("CLOSE", row(id)[t.STATUS])
  }
}
