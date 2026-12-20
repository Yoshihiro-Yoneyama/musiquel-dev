package msq.musiqulapi.domain.model.player

import msq.musiqulapi.domain.DomainEvent
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.util.Instrument

data class PlayerProfileSavedEvent(
  override val eventId: DomainEventId,
  val playerId: PlayerId,
  val name: PlayerName,
  val publicBirthYear: BirthYear?,
  val instruments: Set<Instrument>,
  val introduction: Introduction,
) : DomainEvent
