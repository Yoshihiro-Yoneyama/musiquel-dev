package msq.musiqulapi.domain.model.player

import msq.musiqulapi.domain.DomainEvent
import msq.musiqulapi.domain.DomainEventId

data class PlayerProfileSavedEvent(
  override val eventId: DomainEventId,
  val playerId: PlayerId,
  val name: PlayerName,
  val publicBirthYear: BirthYear?,
) : DomainEvent
