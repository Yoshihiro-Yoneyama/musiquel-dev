@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.domain.model.collab.recruitment

import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.IdFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

class RecruitmentTest {
  private val now = Instant.parse("2026-12-05T00:00:00Z")
  private val eventIds =
    object : IdFactory<DomainEventId> {
      override fun generate() = DomainEventId(UUID.randomUUID())
    }
  private val ids =
    object : IdFactory<RecruitmentId> {
      override fun generate() = RecruitmentId.from(UUID.randomUUID())
    }

  private fun recruit(deadline: Instant) = Recruitment.recruit(
    eventIds,
    ids,
    RecruitCommand(
      owner = PlayerId.from(UUID.randomUUID()),
      ownerInstruments = emptyList(),
      songTitle = SongTitle("曲"),
      artist = Artist(""),
      name = RecruitmentName.of("コラボ").getOrNull()!!,
      genres = emptyList(),
      deadline = DeadLine(deadline),
      requiredGenerations = emptySet(),
      requiredGenders = emptySet(),
      recruitedInstruments =
      RequiredInstrumentsAndCounts.of(mapOf(Instrument.DRUM to 1.toShort())).getOrNull()!!,
      memo = Memo(""),
    ),
    now,
  )

  @Test
  fun 締切が今より後なら募集を作れる() {
    assertNull(recruit(now.plusNanos(1)).leftOrNull())
  }

  @Test
  fun 締切が今ちょうどなら募集を作れない() {
    assertEquals(RecruitError.DeadlinePassed, recruit(now).leftOrNull())
  }

  @Test
  fun 締切が過ぎていたら募集を作れない() {
    assertEquals(RecruitError.DeadlinePassed, recruit(now.minusSeconds(1)).leftOrNull())
  }

  @Test
  fun 名前は空白でなく100文字までなら作れる() {
    assertEquals("a", RecruitmentName.of("a").getOrNull()?.value)
    assertEquals("a".repeat(100), RecruitmentName.of("a".repeat(100)).getOrNull()?.value)
  }

  @Test
  fun 名前が空や空白だけや101文字以上なら作れない() {
    for (name in listOf("", "   ", "\u3000", "a".repeat(101))) {
      assertEquals(RecruitError.InvalidName, RecruitmentName.of(name).leftOrNull())
    }
  }

  @Test
  fun 楽器ごとの人数は1から99までなら作れる() {
    val counts = mapOf(Instrument.DRUM to 1.toShort(), Instrument.VOCAL to 99.toShort())

    val recruited = RequiredInstrumentsAndCounts.of(counts).getOrNull()

    assertEquals(counts, recruited?.value?.map)
  }

  @Test
  fun 楽器がないと作れない() {
    assertEquals(
      RecruitError.InvalidRecruitedInstruments,
      RequiredInstrumentsAndCounts.of(emptyMap()).leftOrNull(),
    )
  }

  @Test
  fun 人数が1から99の外の楽器があると作れない() {
    for (count in listOf<Short>(0, -1, 100)) {
      val counts = mapOf(Instrument.VOCAL to 1.toShort(), Instrument.DRUM to count)
      assertEquals(
        RecruitError.InvalidRecruitedInstruments,
        RequiredInstrumentsAndCounts.of(counts).leftOrNull(),
      )
    }
  }
}
