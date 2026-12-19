package msq.musiqulapi.application.query.colab.application

import msq.musiqulapi.domain.model.collab.application.ApplicationApprovedEvent
import msq.musiqulapi.domain.model.collab.application.ApplicationCancelledEvent
import msq.musiqulapi.domain.model.collab.application.ApplicationRejectedEvent
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.application.ApplicationSubmittedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class ApplicationForListProjector(private val repository: ApplicationForListRepository) {
  @EventListener
  fun on(event: ApplicationSubmittedEvent) {
    repository.insertPending(
      event.id.value,
      event.applicant.value,
      event.recruitmentId.value,
      event.instrument.name,
      event.appliedAt,
    )
  }

  @EventListener
  fun on(event: ApplicationCancelledEvent) {
    repository.delete(event.id.value)
  }

  @EventListener
  fun on(event: ApplicationApprovedEvent) {
    repository.updateStatus(event.id.value, ApplicationStatus.APPROVED)
  }

  @EventListener
  fun on(event: ApplicationRejectedEvent) {
    repository.updateStatus(event.id.value, ApplicationStatus.REJECTED)
  }
}
