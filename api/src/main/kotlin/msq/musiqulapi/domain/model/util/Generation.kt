package msq.musiqulapi.domain.model.util

import java.time.Year

enum class Generation {
  TEEN,
  TWENTIES,
  THIRTIES,
  FORTIES,
  FIFTIES,
  MORE_THAN_SIXTIES,
  ;

  companion object {
    fun of(birthYear: Int, currentYear: Year): Generation {
      val age = currentYear.value - birthYear
      return when {
        age < 20 -> TEEN
        age < 30 -> TWENTIES
        age < 40 -> THIRTIES
        age < 50 -> FORTIES
        age < 60 -> FIFTIES
        else -> MORE_THAN_SIXTIES
      }
    }
  }
}
