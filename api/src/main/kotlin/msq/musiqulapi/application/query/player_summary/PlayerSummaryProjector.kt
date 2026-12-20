package msq.musiqulapi.application.query.player_summary

import msq.musiqulapi.domain.model.player.PlayerProfileSavedEvent
import org.springframework.context.event.EventListener
import org.springframework.stereotype.Component

@Component
class PlayerSummaryProjector(private val repository: PlayerSummaryRepository) {
  @EventListener
  fun on(event: PlayerProfileSavedEvent) {
    repository.save(
      event.playerId.value,
      event.name.value,
      event.publicBirthYear?.value,
      event.instruments.sortedBy { it.ordinal },
      event.introduction.value,
    )
  }
}
