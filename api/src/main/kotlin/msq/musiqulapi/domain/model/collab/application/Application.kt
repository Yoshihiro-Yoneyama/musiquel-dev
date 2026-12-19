package msq.musiqulapi.domain.model.collab.application

import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.raise.either
import arrow.core.raise.ensure
import msq.musiqulapi.domain.DomainEvent
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.recruitment.Recruitment
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.IdFactory
import java.time.Instant

data class Application private constructor(
  val occurredEvents: List<DomainEvent>,
  val id: ApplicationId,
  val recruitmentId: RecruitmentId,
  val applicant: PlayerId,
  val instrument: Instrument,
  val status: ApplicationStatus,
  val appliedAt: Instant,
) {
  companion object {
    fun apply(
      eventIdFactory: IdFactory<DomainEventId>,
      idFactory: IdFactory<ApplicationId>,
      recruitment: Recruitment,
      applicant: PlayerId,
      instrument: Instrument,
      approvedInPart: Int,
      now: Instant,
    ): Either<ApplyError, Application> = either {
      ensure(
        recruitment.recruitmentStatus == RecruitmentStatus.OPEN &&
          !recruitment.deleted &&
          recruitment.deadline.value.isAfter(now),
      ) { ApplyError.RecruitmentNotOpen }
      ensure(recruitment.owner != applicant) { ApplyError.OwnRecruitment }
      ensure(instrument in recruitment.recruitedInstruments.value.map.keys) {
        ApplyError.InstrumentNotRecruited
      }
      ensure(!recruitment.isPartFilled(instrument, approvedInPart)) { ApplyError.PartFilled }
      val id = idFactory.generate()
      Application(
        listOf(
          ApplicationSubmittedEvent(
            eventIdFactory.generate(),
            id,
            recruitment.id,
            applicant,
            instrument,
            now,
          ),
        ),
        id,
        recruitment.id,
        applicant,
        instrument,
        ApplicationStatus.PENDING,
        now,
      )
    }

    fun reconstruct(
      id: ApplicationId,
      recruitmentId: RecruitmentId,
      applicant: PlayerId,
      instrument: Instrument,
      status: ApplicationStatus,
      appliedAt: Instant,
    ): Application =
      Application(emptyList(), id, recruitmentId, applicant, instrument, status, appliedAt)
  }

  fun cancel(
    eventIdFactory: IdFactory<DomainEventId>,
    by: PlayerId,
  ): Either<CancelApplicationError, Application> = either {
    ensure(applicant == by) { CancelApplicationError.NotFound }
    ensure(status == ApplicationStatus.PENDING) { CancelApplicationError.NotPending }
    copy(
      occurredEvents = listOf(ApplicationCancelledEvent(eventIdFactory.generate(), id)),
      status = ApplicationStatus.CANCELLED,
    )
  }

  fun approve(
    eventIdFactory: IdFactory<DomainEventId>,
    recruitment: Recruitment,
    approvedInPart: Int,
    by: PlayerId,
  ): Either<DecideApplicationError, Application> = either {
    ensureDecidable(recruitment, by)
    ensure(!recruitment.isPartFilled(instrument, approvedInPart)) {
      DecideApplicationError.PartFilled
    }
    copy(
      occurredEvents = listOf(ApplicationApprovedEvent(eventIdFactory.generate(), id)),
      status = ApplicationStatus.APPROVED,
    )
  }

  fun reject(
    eventIdFactory: IdFactory<DomainEventId>,
    recruitment: Recruitment,
    by: PlayerId,
  ): Either<DecideApplicationError, Application> = either {
    ensureDecidable(recruitment, by)
    copy(
      occurredEvents = listOf(ApplicationRejectedEvent(eventIdFactory.generate(), id)),
      status = ApplicationStatus.REJECTED,
    )
  }

  fun rejectBecausePartFilled(eventIdFactory: IdFactory<DomainEventId>): Application = copy(
    occurredEvents = listOf(ApplicationRejectedEvent(eventIdFactory.generate(), id)),
    status = ApplicationStatus.REJECTED,
  )

  private fun Raise<DecideApplicationError>.ensureDecidable(
    recruitment: Recruitment,
    by: PlayerId,
  ) {
    ensure(recruitment.id == recruitmentId) { DecideApplicationError.NotFound }
    ensure(recruitment.owner == by) { DecideApplicationError.NotOwner }
    ensure(status == ApplicationStatus.PENDING) { DecideApplicationError.NotPending }
    ensure(recruitment.recruitmentStatus == RecruitmentStatus.OPEN && !recruitment.deleted) {
      DecideApplicationError.RecruitmentClosed
    }
  }
}

data class ApplicationSubmittedEvent(
  override val eventId: DomainEventId,
  val id: ApplicationId,
  val recruitmentId: RecruitmentId,
  val applicant: PlayerId,
  val instrument: Instrument,
  val appliedAt: Instant,
) : DomainEvent

data class ApplicationCancelledEvent(override val eventId: DomainEventId, val id: ApplicationId) :
  DomainEvent

data class ApplicationApprovedEvent(override val eventId: DomainEventId, val id: ApplicationId) :
  DomainEvent

data class ApplicationRejectedEvent(override val eventId: DomainEventId, val id: ApplicationId) :
  DomainEvent
