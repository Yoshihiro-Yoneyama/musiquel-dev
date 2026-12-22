package msq.musiqulapi.domain.model.collab.recruitment

import arrow.core.Either
import arrow.core.raise.either
import arrow.core.raise.ensure
import msq.musiqulapi.domain.DomainEvent
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import msq.musiqulapi.lib.IdFactory
import msq.musiqulapi.lib.trimWhitespace
import java.time.Instant

sealed interface Recruitment {
  val occurredEvents: List<DomainEvent>
  val id: RecruitmentId
  val owner: PlayerId
  val ownerInstruments: List<Instrument>
  val songTitle: SongTitle
  val artist: Artist
  val name: RecruitmentName
  val genres: List<MusicGenre>
  val deadline: DeadLine
  val requiredGenerations: Set<Generation>
  val requiredGenders: Set<Gender>
  val recruitedInstruments: RequiredInstrumentsAndCounts
  val memo: Memo
  val recruitmentStatus: RecruitmentStatus
  val deleted: Boolean

  companion object {
    fun reconstruct(
      id: RecruitmentId,
      owner: PlayerId,
      ownerInstruments: List<Instrument>,
      songTitle: SongTitle,
      artist: Artist,
      name: RecruitmentName,
      genres: List<MusicGenre>,
      deadline: DeadLine,
      requiredGenerations: Set<Generation>,
      requiredGenders: Set<Gender>,
      recruitedInstruments: RequiredInstrumentsAndCounts,
      memo: Memo,
      recruitmentStatus: RecruitmentStatus,
      deleted: Boolean,
    ): Recruitment = Data(
      emptyList(),
      id,
      owner,
      ownerInstruments,
      songTitle,
      artist,
      name,
      genres,
      deadline,
      requiredGenerations,
      requiredGenders,
      recruitedInstruments,
      memo,
      recruitmentStatus,
      deleted,
    )

    fun recruit(
      eventIdFactory: IdFactory<DomainEventId>,
      idFactory: IdFactory<RecruitmentId>,
      command: RecruitCommand,
      now: Instant,
    ): Either<RecruitError.DeadlinePassed, Recruitment> = either {
      ensure(command.deadline.value > now) { RecruitError.DeadlinePassed }
      val eventId = eventIdFactory.generate()
      val id = idFactory.generate()
      val recruitedEvent =
        RecruitedEvent(
          eventId,
          id,
          command.owner,
          command.ownerInstruments,
          command.songTitle,
          command.artist,
          command.name,
          command.genres,
          command.deadline,
          command.requiredGenerations,
          command.requiredGenders,
          command.recruitedInstruments,
          command.memo,
        )
      Data(
        listOf(recruitedEvent),
        id,
        command.owner,
        command.ownerInstruments,
        command.songTitle,
        command.artist,
        command.name,
        command.genres,
        command.deadline,
        command.requiredGenerations,
        command.requiredGenders,
        command.recruitedInstruments,
        command.memo,
        RecruitmentStatus.OPEN,
        false,
      )
    }
  }

  fun edit(eventIdFactory: IdFactory<DomainEventId>, command: RecruitEditedCommand): Recruitment {
    val eventId = eventIdFactory.generate()
    val recruitmentEditedEvent =
      RecruitmentEditedEvent(
        eventId,
        this.id,
        command.ownerInstruments,
        command.songTitle,
        command.artist,
        command.name,
        command.genres,
        command.deadline,
        command.requiredGenerations,
        command.requiredGenders,
        command.recruitedInstruments,
        command.memo,
      )

    return when (this) {
      is Data ->
        copy(
          occurredEvents = this.occurredEvents.plus(recruitmentEditedEvent),
          ownerInstruments = command.ownerInstruments,
          songTitle = command.songTitle,
          artist = command.artist,
          name = command.name,
          genres = command.genres,
          deadline = command.deadline,
          requiredGenerations = command.requiredGenerations,
          requiredGenders = command.requiredGenders,
          recruitedInstruments = command.recruitedInstruments,
          memo = command.memo,
        )
    }
  }

  fun close(eventIdFactory: IdFactory<DomainEventId>): Recruitment {
    val eventId = eventIdFactory.generate()
    val event = RecruitmentClosedEvent(eventId, this.id)

    return when (this) {
      is Data ->
        copy(
          occurredEvents = this.occurredEvents.plus(event),
          recruitmentStatus = RecruitmentStatus.CLOSE,
        )
    }
  }

  fun delete() {}

  fun isPartFilled(instrument: Instrument, approved: Int): Boolean =
    approved >= (recruitedInstruments.value.map[instrument] ?: 0)

  fun isAllFilled(approvedByInstrument: Map<Instrument, Int>): Boolean =
    recruitedInstruments.value.map.keys
      .all { isPartFilled(it, approvedByInstrument[it] ?: 0) }

  private data class Data(
    override val occurredEvents: List<DomainEvent>,
    override val id: RecruitmentId,
    override val owner: PlayerId,
    override val ownerInstruments: List<Instrument>,
    override val songTitle: SongTitle,
    override val artist: Artist,
    override val name: RecruitmentName,
    override val genres: List<MusicGenre>,
    override val deadline: DeadLine,
    override val requiredGenerations: Set<Generation>,
    override val requiredGenders: Set<Gender>,
    override val recruitedInstruments: RequiredInstrumentsAndCounts,
    override val memo: Memo,
    override val recruitmentStatus: RecruitmentStatus,
    override val deleted: Boolean,
  ) : Recruitment
}

data class RecruitCommand(
  val owner: PlayerId,
  val ownerInstruments: List<Instrument>,
  val songTitle: SongTitle,
  val artist: Artist,
  val name: RecruitmentName,
  val genres: List<MusicGenre>,
  val deadline: DeadLine,
  val requiredGenerations: Set<Generation>,
  val requiredGenders: Set<Gender>,
  val recruitedInstruments: RequiredInstrumentsAndCounts,
  val memo: Memo,
) {
  init {
    requireSongInfo(songTitle, artist, genres)
  }
}

data class RecruitEditedCommand(
  val ownerInstruments: List<Instrument>,
  val songTitle: SongTitle,
  val artist: Artist,
  val name: RecruitmentName,
  val genres: List<MusicGenre>,
  val deadline: DeadLine,
  val requiredGenerations: Set<Generation>,
  val requiredGenders: Set<Gender>,
  val recruitedInstruments: RequiredInstrumentsAndCounts,
  val memo: Memo,
) {
  init {
    requireSongInfo(songTitle, artist, genres)
  }
}

private fun requireSongInfo(songTitle: SongTitle, artist: Artist, genres: List<MusicGenre>) {
  require(
    songTitle.value.trimWhitespace().isNotEmpty() ||
      artist.value.trimWhitespace().isNotEmpty() ||
      genres.isNotEmpty(),
  ) {
    "At least one of song title, artist, or genres is required"
  }
}

data class RecruitedEvent(
  override val eventId: DomainEventId,
  val id: RecruitmentId,
  val owner: PlayerId,
  val ownerInstruments: List<Instrument>,
  val songTitle: SongTitle,
  val artist: Artist,
  val name: RecruitmentName,
  val genres: List<MusicGenre>,
  val deadline: DeadLine,
  val requiredGenerations: Set<Generation>,
  val requiredGenders: Set<Gender>,
  val recruitedInstruments: RequiredInstrumentsAndCounts,
  val memo: Memo,
) : DomainEvent

data class RecruitmentEditedEvent(
  override val eventId: DomainEventId,
  val id: RecruitmentId,
  val ownerInstruments: List<Instrument>,
  val songTitle: SongTitle,
  val artist: Artist,
  val name: RecruitmentName,
  val genres: List<MusicGenre>,
  val deadline: DeadLine,
  val requiredGenerations: Set<Generation>,
  val requiredGenders: Set<Gender>,
  val recruitedInstruments: RequiredInstrumentsAndCounts,
  val memo: Memo,
) : DomainEvent

data class RecruitmentClosedEvent(override val eventId: DomainEventId, val id: RecruitmentId) :
  DomainEvent
