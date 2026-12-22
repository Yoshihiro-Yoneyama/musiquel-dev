package msq.musiqulapi.domain.model.collab.recruitment

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.NonEmptyMap
import msq.musiqulapi.lib.trimWhitespace
import java.time.Instant
import java.util.*

@JvmInline
value class RecruitmentId private constructor(val value: UUID) {
  companion object {
    fun from(id: UUID): RecruitmentId = RecruitmentId(id)
  }
}

@JvmInline
value class RecruitmentName private constructor(val value: String) {
  companion object {
    private const val MAX_LENGTH = 100

    fun of(value: String): Either<RecruitError.InvalidName, RecruitmentName> {
      val trimmed = value.trimWhitespace()
      return if (trimmed.isNotEmpty() && trimmed.length <= MAX_LENGTH) {
        RecruitmentName(trimmed).right()
      } else {
        RecruitError.InvalidName.left()
      }
    }

    fun reconstruct(value: String): RecruitmentName = RecruitmentName(value)
  }
}

@JvmInline
value class SongTitle(val value: String) {
  companion object {
    private const val MAX_LENGTH = 500
  }

  init {
    require(value.length <= MAX_LENGTH) {
      "Song title must be $MAX_LENGTH characters or less"
    }
  }
}

@JvmInline
value class Artist(val value: String) {
  companion object {
    private const val MAX_LENGTH = 100
  }

  init {
    require(value.length <= MAX_LENGTH) {
      "artist must be $MAX_LENGTH characters or less"
    }
  }
}

@JvmInline
value class RequiredInstrumentsAndCounts private constructor(
  val value: NonEmptyMap<Instrument, Short>,
) {
  companion object {
    private val COUNT_RANGE = 1..99

    fun of(
      counts: Map<Instrument, Short>,
    ): Either<RecruitError.InvalidRecruitedInstruments, RequiredInstrumentsAndCounts> =
      if (counts.isNotEmpty() && counts.values.all { it in COUNT_RANGE }) {
        RequiredInstrumentsAndCounts(NonEmptyMap(counts)).right()
      } else {
        RecruitError.InvalidRecruitedInstruments.left()
      }

    fun reconstruct(value: NonEmptyMap<Instrument, Short>): RequiredInstrumentsAndCounts =
      RequiredInstrumentsAndCounts(value)
  }
}

@JvmInline
value class DeadLine(val value: Instant)

@JvmInline
value class Memo(val value: String) {
  companion object {
    private const val MAX_LENGTH = 2000
  }

  init {
    require(value.length <= MAX_LENGTH) {
      "Memo must be $MAX_LENGTH characters or less"
    }
  }
}

enum class RecruitmentStatus {
  OPEN,
  CLOSE,
}

sealed interface RecruitError {
  data object ProfileRequired : RecruitError

  data object InvalidName : RecruitError

  data object InvalidRecruitedInstruments : RecruitError

  data object DeadlinePassed : RecruitError
}
