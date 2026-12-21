package msq.musiqulapi.application.command.collab.application

import arrow.core.Either
import arrow.core.left
import arrow.core.raise.either
import arrow.core.raise.ensure
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.application.Application
import msq.musiqulapi.domain.model.collab.application.ApplicationId
import msq.musiqulapi.domain.model.collab.application.ApplicationRepository
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.application.ApplyError
import msq.musiqulapi.domain.model.collab.application.CancelApplicationError
import msq.musiqulapi.domain.model.collab.application.DecideApplicationError
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentRepository
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.player.PlayerProfileRepository
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.IdFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.util.UUID

@Service
@Transactional
class ApplicationCommandService(
  private val domainEventIdFactory: IdFactory<DomainEventId>,
  private val applicationIdFactory: IdFactory<ApplicationId>,
  private val recruitmentRepository: RecruitmentRepository,
  private val applicationRepository: ApplicationRepository,
  private val playerProfileRepository: PlayerProfileRepository,
  private val eventPublisher: ApplicationEventPublisher,
  private val clock: Clock,
) {
  fun apply(
    recruitmentId: UUID,
    applicant: UUID,
    instrument: Instrument,
  ): Either<ApplyError, UUID> = either {
    val player = PlayerId.from(applicant)
    ensure(playerProfileRepository.exists(player)) { ApplyError.ProfileRequired }
    val recruitment =
      recruitmentRepository.findByIdForShare(RecruitmentId.from(recruitmentId)).getOrNull()
        ?: raise(ApplyError.RecruitmentNotFound)
    ensure(
      !applicationRepository.existsPendingOrApproved(recruitment.id, player),
    ) { ApplyError.AlreadyApplied }
    val application =
      Application
        .apply(
          domainEventIdFactory,
          applicationIdFactory,
          recruitment,
          player,
          instrument,
          applicationRepository.countApprovedByInstrument(recruitment.id)[instrument] ?: 0,
          clock.instant(),
        ).bind()
    ensure(applicationRepository.insert(application)) { ApplyError.AlreadyApplied }
    application.occurredEvents.forEach(eventPublisher::publishEvent)
    application.id.value
  }

  fun cancel(applicationId: UUID, by: UUID): Either<CancelApplicationError, Unit> {
    val application =
      applicationRepository.findById(ApplicationId.from(applicationId))
        ?: return CancelApplicationError.NotFound.left()
    return either {
      val cancelled = application.cancel(domainEventIdFactory, PlayerId.from(by)).bind()
      ensure(applicationRepository.updateIfStatus(cancelled, ApplicationStatus.PENDING)) {
        CancelApplicationError.NotPending
      }
      cancelled.occurredEvents.forEach(eventPublisher::publishEvent)
    }
  }

  /** ロックの取り方と数える順番は formal/application-approval/check.sh で検証している */
  fun approve(applicationId: UUID, by: UUID): Either<DecideApplicationError, Unit> = either {
    val application =
      applicationRepository.findById(ApplicationId.from(applicationId))
        ?: raise(DecideApplicationError.NotFound)
    val recruitment =
      recruitmentRepository.findByIdForUpdate(application.recruitmentId).getOrNull()
        ?: raise(DecideApplicationError.NotFound)
    val approvedBefore = applicationRepository.countApprovedByInstrument(recruitment.id)
    val instrument = application.instrument
    val approved =
      application
        .approve(
          domainEventIdFactory,
          recruitment,
          approvedBefore[instrument] ?: 0,
          PlayerId.from(by),
        ).bind()
    ensure(applicationRepository.updateIfStatus(approved, ApplicationStatus.PENDING)) {
      DecideApplicationError.NotPending
    }
    approved.occurredEvents.forEach(eventPublisher::publishEvent)

    val approvedAfter = approvedBefore + (instrument to (approvedBefore[instrument] ?: 0) + 1)
    if (recruitment.isPartFilled(instrument, approvedAfter.getValue(instrument))) {
      applicationRepository.findPending(recruitment.id, instrument).forEach { pending ->
        val rejected = pending.rejectBecausePartFilled(domainEventIdFactory)
        if (applicationRepository.updateIfStatus(rejected, ApplicationStatus.PENDING)) {
          rejected.occurredEvents.forEach(eventPublisher::publishEvent)
        }
      }
    }
    if (recruitment.isAllFilled(approvedAfter)) {
      val closed = recruitment.close(domainEventIdFactory)
      recruitmentRepository.save(closed)
      closed.occurredEvents.forEach(eventPublisher::publishEvent)
    }
  }

  fun reject(applicationId: UUID, by: UUID): Either<DecideApplicationError, Unit> = either {
    val application =
      applicationRepository.findById(ApplicationId.from(applicationId))
        ?: raise(DecideApplicationError.NotFound)
    val recruitment =
      recruitmentRepository.findById(application.recruitmentId).getOrNull()
        ?: raise(DecideApplicationError.NotFound)
    val rejected = application.reject(domainEventIdFactory, recruitment, PlayerId.from(by)).bind()
    ensure(applicationRepository.updateIfStatus(rejected, ApplicationStatus.PENDING)) {
      DecideApplicationError.NotPending
    }
    rejected.occurredEvents.forEach(eventPublisher::publishEvent)
  }
}
