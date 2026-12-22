@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.domain.model.collab.recruitment

import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.IdFactory
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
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

  private fun command(
    songTitle: String = "曲",
    artist: String = "",
    deadline: Instant = now.plusSeconds(1),
  ) = RecruitCommand(
    owner = PlayerId.from(UUID.randomUUID()),
    ownerInstruments = emptyList(),
    songTitle = SongTitle(songTitle),
    artist = Artist(artist),
    name = RecruitmentName.of("コラボ").getOrNull()!!,
    genres = emptyList(),
    deadline = DeadLine(deadline),
    requiredGenerations = emptySet(),
    requiredGenders = emptySet(),
    recruitedInstruments =
    RequiredInstrumentsAndCounts.of(mapOf(Instrument.DRUM to 1.toShort())).getOrNull()!!,
    memo = Memo(""),
  )

  private fun recruit(deadline: Instant) =
    Recruitment.recruit(eventIds, ids, command(deadline = deadline), now)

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
    assertEquals("\u001c", RecruitmentName.of("\u001c").getOrNull()?.value)
  }

  @Test
  fun 名前は前後の空白を除いて100文字までなら作れて前後の空白は残さない() {
    assertEquals("a b", RecruitmentName.of(" \ufeffa b\u3000\n").getOrNull()?.value)
    assertEquals(
      "a".repeat(100),
      RecruitmentName.of(" " + "a".repeat(100) + " ").getOrNull()?.value,
    )
  }

  @Test
  fun 名前が空や空白だけや101文字以上なら作れない() {
    for (name in listOf("", "   ", "\u3000", "\ufeff", "\u00a0", "\u2028", "a".repeat(101))) {
      assertEquals(RecruitError.InvalidName, RecruitmentName.of(name).leftOrNull())
    }
  }

  @Test
  fun 空白とみなす文字は画面のtrimと同じ() {
    for (c in Char.MIN_VALUE..Char.MAX_VALUE) {
      val expected = if (c in JS_TRIMMED) RecruitError.InvalidName else null
      assertEquals(expected, RecruitmentName.of(c.toString()).leftOrNull(), "U+%04X".format(c.code))
    }
  }

  @Test
  fun 曲名とアーティスト名が空白だけでジャンルもなければ作れない() {
    assertThrows<IllegalArgumentException> { command(songTitle = "\ufeff", artist = "") }
    assertThrows<IllegalArgumentException> { command(songTitle = "", artist = " \u2029") }
  }

  @Test
  fun 曲名かアーティスト名に空白でない文字があれば作れる() {
    assertDoesNotThrow { command(songTitle = "", artist = "\u001c") }
    assertDoesNotThrow { command(songTitle = "\u001f", artist = "") }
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

  companion object {
    // node で String.fromCharCode(c).trim() === "" となる U+0000〜U+FFFF の文字
    private const val JS_TRIMMED =
      "\t\n\u000B\u000C\r \u00A0\u1680" +
        "\u2000\u2001\u2002\u2003\u2004\u2005\u2006\u2007\u2008\u2009\u200A" +
        "\u2028\u2029\u202F\u205F\u3000\uFEFF"
  }
}
