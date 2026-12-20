package msq.musiqulapi.application.command.player

import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.player.BirthYear
import msq.musiqulapi.domain.model.player.Introduction
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.player.PlayerName
import msq.musiqulapi.domain.model.player.PlayerProfile
import msq.musiqulapi.domain.model.player.PlayerProfileRepository
import msq.musiqulapi.domain.model.player.PlayerProfileSavedEvent
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.IdFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Year
import java.util.UUID

@Service
@Transactional
class RegisterProfileService(
  private val repository: PlayerProfileRepository,
  private val clock: Clock,
  private val domainEventIdFactory: IdFactory<DomainEventId>,
  private val eventPublisher: ApplicationEventPublisher,
) {
  fun save(input: RegisterProfileInput) {
    val profile =
      PlayerProfile(
        playerId = PlayerId.from(input.playerId),
        name = PlayerName(input.name),
        birthYear = BirthYear.of(input.birthYear, Year.now(clock)),
        birthYearPublic = input.birthYearPublic,
        instruments = input.instruments.toSet(),
        introduction = Introduction(input.introduction),
      )
    repository.save(profile)
    eventPublisher.publishEvent(
      PlayerProfileSavedEvent(
        domainEventIdFactory.generate(),
        profile.playerId,
        profile.name,
        profile.birthYear.takeIf { profile.birthYearPublic },
        profile.instruments,
        profile.introduction,
      ),
    )
  }
}

data class RegisterProfileInput(
  val playerId: UUID,
  val name: String,
  val birthYear: Int,
  val birthYearPublic: Boolean,
  val instruments: List<Instrument>,
  val introduction: String,
)
