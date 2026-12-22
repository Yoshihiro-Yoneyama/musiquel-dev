package msq.musiqulapi.application.command.collab.recruit

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.recruitment.*
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.player.PlayerProfileRepository
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import msq.musiqulapi.lib.IdFactory
import msq.musiqulapi.lib.trimWhitespace
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Instant
import java.util.*

@Service
@Transactional
class RecruitCommandService(
  val domainEventIdFactory: IdFactory<DomainEventId>,
  val recruitmentIdFactory: IdFactory<RecruitmentId>,
  val repository: RecruitmentRepository,
  val playerProfileRepository: PlayerProfileRepository,
  // ドメインイベント発行
  val eventPublisher: ApplicationEventPublisher,
  private val clock: Clock,
) {
  fun recruit(input: RecruitCommandInput): Either<RecruitError, RecruitCommandOutput> = either {
    val owner = PlayerId.from(input.owner)
    ensure(playerProfileRepository.exists(owner)) { RecruitError.ProfileRequired }
    val recruitCommand =
      RecruitCommand(
        owner,
        input.ownerInstruments.map { i -> Instrument.valueOf(i.name) },
        SongTitle(input.songTitle.trimWhitespace()),
        Artist(input.artist.trimWhitespace()),
        RecruitmentName.of(input.name).bind(),
        input.genre.map { g -> MusicGenre.valueOf(g.name) },
        DeadLine(input.deadline),
        input.generations
          .map { r ->
            when (r) {
              RecruitCommandInput.GenerationType.TEEN -> Generation.TEEN

              RecruitCommandInput.GenerationType.TWENTIES -> Generation.TWENTIES

              RecruitCommandInput.GenerationType.THIRTIES -> Generation.THIRTIES

              RecruitCommandInput.GenerationType.FORTIES -> Generation.FORTIES

              RecruitCommandInput.GenerationType.FIFTIES -> Generation.FIFTIES

              RecruitCommandInput.GenerationType.MORE_THAN_SIXTIES ->
                Generation.MORE_THAN_SIXTIES
            }
          }.toSet(),
        input.requiredGenders
          .map { gender ->
            when (gender) {
              RecruitCommandInput.RequiredGenderType.MALE_ONLY -> Gender.MALE_ONLY
              RecruitCommandInput.RequiredGenderType.FEMALE_ONLY -> Gender.FEMALE_ONLY
              RecruitCommandInput.RequiredGenderType.OTHER -> Gender.OTHER
            }
          }.toSet(),
        RequiredInstrumentsAndCounts
          .of(
            input.recruitedInstruments.entries.associate { e ->
              Pair(Instrument.valueOf(e.key.name), e.value)
            },
          ).bind(),
        Memo(input.memo.trimWhitespace()),
      )
    val recruitment =
      Recruitment
        .recruit(
          domainEventIdFactory,
          recruitmentIdFactory,
          recruitCommand,
          clock.instant(),
        ).bind()
    repository.save(recruitment)

    // ドメインイベントを発行する
    recruitment.occurredEvents.forEach { e -> eventPublisher.publishEvent(e) }

    RecruitCommandOutput(recruitment.id.value)
  }
}

data class RecruitCommandInput(
  val owner: UUID,
  val ownerInstruments: List<InstrumentType>,
  val songTitle: String,
  val artist: String,
  val name: String,
  val genre: List<MusicGenreType>,
  val deadline: Instant,
  val generations: Set<GenerationType>,
  val requiredGenders: Set<RequiredGenderType>,
  val recruitedInstruments: Map<InstrumentType, Short>,
  val memo: String,
) {
  enum class MusicGenreType {
    ROCK,
    J_POP,
    ANIME,
    JAZZ,
    CLASSIC,
    METAL,
    OTHER,
  }

  enum class InstrumentType {
    VOCAL,
    GUITAR,
    ELECTRIC_BASE,
    DRUM,
    KEY_BOARD,
    PIANO,
    VIOLIN,
    OTHER,
  }

  enum class GenerationType {
    TEEN,
    TWENTIES,
    THIRTIES,
    FORTIES,
    FIFTIES,
    MORE_THAN_SIXTIES,
  }

  enum class RequiredGenderType {
    MALE_ONLY,
    FEMALE_ONLY,
    OTHER,
  }
}

data class RecruitCommandOutput(val id: UUID)
