package msq.musiqulapi.domain.model.collab.application

import java.util.UUID

@JvmInline
value class ApplicationId private constructor(val value: UUID) {
  companion object {
    fun from(id: UUID): ApplicationId = ApplicationId(id)
  }
}

enum class ApplicationStatus {
  /** 承認待ち */
  PENDING,

  /** 参加中 */
  APPROVED,

  /** 参加不可 */
  REJECTED,

  /** 応募した人が取り消した */
  CANCELLED,
}

sealed interface ApplyError {
  data object ProfileRequired : ApplyError

  data object RecruitmentNotFound : ApplyError

  /** 募集中でない、または締め切りが過ぎた */
  data object RecruitmentNotOpen : ApplyError

  data object OwnRecruitment : ApplyError

  data object InstrumentNotRecruited : ApplyError

  data object PartFilled : ApplyError

  /** 同じ募集に、承認待ちか参加中の応募がすでにある */
  data object AlreadyApplied : ApplyError
}

sealed interface CancelApplicationError {
  /** 応募がない、または応募した本人でない（他人の応募があるかどうかを外に知らせない） */
  data object NotFound : CancelApplicationError

  data object NotPending : CancelApplicationError
}

sealed interface DecideApplicationError {
  data object NotFound : DecideApplicationError

  data object NotOwner : DecideApplicationError

  data object NotPending : DecideApplicationError

  data object RecruitmentClosed : DecideApplicationError

  data object PartFilled : DecideApplicationError
}
