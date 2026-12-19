@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.domain.model.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.Year

class GenerationTest {
  private val thisYear = Year.of(2026)

  @Test
  fun 今年との差の十の位で世代が決まる() {
    assertEquals(Generation.TEEN, Generation.of(2016, thisYear))
    assertEquals(Generation.TEEN, Generation.of(2007, thisYear))
    assertEquals(Generation.TWENTIES, Generation.of(2006, thisYear))
    assertEquals(Generation.FIFTIES, Generation.of(1967, thisYear))
    assertEquals(Generation.MORE_THAN_SIXTIES, Generation.of(1966, thisYear))
    assertEquals(Generation.MORE_THAN_SIXTIES, Generation.of(1900, thisYear))
  }
}
