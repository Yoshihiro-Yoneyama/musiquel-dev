package msq.musiqulapi.application.query.colab.collab_for_search

import msq.musiqulapi.domain.model.player.PlayerProfileSavedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class PlayerSummaryProjector(val repository: CollabForSearchQueryRepository) {
  @EventListener
  fun on(event: PlayerProfileSavedEvent) {
    repository.savePlayerSummary(
      event.playerId.value,
      event.name.value,
      event.publicBirthYear?.value,
    )
  }
}
