package msq.musiqulapi.infrastructure.command.collab.recruitment

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import msq.musiqulapi.domain.error.NotFound
import msq.musiqulapi.domain.model.collab.recruitment.Artist
import msq.musiqulapi.domain.model.collab.recruitment.DeadLine
import msq.musiqulapi.domain.model.collab.recruitment.Memo
import msq.musiqulapi.domain.model.collab.recruitment.Recruitment
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentName
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentRepository
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.collab.recruitment.RequiredInstrumentsAndCounts
import msq.musiqulapi.domain.model.collab.recruitment.SongTitle
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import msq.musiqulapi.infrastructure.mapper.command.collab.recruitment.*
import msq.musiqulapi.lib.NonEmptyMap
import nu.studer.sample.tables.references.RECRUITMENT
import nu.studer.sample.tables.references.RECRUITMENT_MUSIC_GENRE
import nu.studer.sample.tables.references.RECRUITMENT_OWNER_INSTRUMENT
import nu.studer.sample.tables.references.RECRUITMENT_RECRUITED_INSTRUMENT
import nu.studer.sample.tables.references.RECRUITMENT_REQUIRED_GENDER
import nu.studer.sample.tables.references.RECRUITMENT_REQUIRED_GENERATION
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.ZoneOffset

@Repository
class RecruitmentRepositoryImpl(
  private val recruitmentTranslator: RecruitmentTranslator,
  private val recruitmentMapper: RecruitmentMapper,
  private val recruitmentOwnerInstrumentMapper: RecruitmentOwnerInstrumentMapper,
  private val recruitmentMusicGenreMapper: RecruitmentMusicGenreMapper,
  private val recruitmentRequiredGenerationMapper: RecruitmentRequiredGenerationMapper,
  private val recruitmentRequiredGenderMapper: RecruitmentRequiredGenderMapper,
  private val recruitmentRecruitedInstrumentMapper: RecruitmentRecruitedInstrumentMapper,
  private val dsl: DSLContext,
) : RecruitmentRepository {
  override fun save(recruitment: Recruitment) {
    recruitmentMapper.upsert(recruitmentTranslator.toRecruitmentRecord(recruitment))
    recruitmentOwnerInstrumentMapper.delete(recruitment.id.value)
    recruitmentOwnerInstrumentMapper.insert(
      recruitmentTranslator.toRecruitmentOwnerInstrumentRecord(recruitment),
    )
    recruitmentMusicGenreMapper.delete(recruitment.id.value)
    recruitmentMusicGenreMapper.insert(
      recruitmentTranslator.toRecruitmentMusicGenreRecord(recruitment),
    )
    recruitmentRequiredGenerationMapper.delete(recruitment.id.value)
    recruitmentRequiredGenerationMapper.insert(
      recruitmentTranslator.toRecruitmentRequiredGenerationRecord(recruitment),
    )
    recruitmentRequiredGenderMapper.delete(recruitment.id.value)
    recruitmentRequiredGenderMapper.insert(
      recruitmentTranslator.toRequiredGenderType(recruitment),
    )
    recruitmentRecruitedInstrumentMapper.delete(recruitment.id.value)
    recruitmentRecruitedInstrumentMapper.insert(
      recruitmentTranslator.toRecruitmentRecruitedInstrumentRecord(recruitment),
    )
  }

  override fun findByIdForShare(recruitmentId: RecruitmentId): Either<NotFound, Recruitment> {
    lockRow(recruitmentId).forShare().fetchOne()
    return findById(recruitmentId)
  }

  override fun findByIdForUpdate(recruitmentId: RecruitmentId): Either<NotFound, Recruitment> {
    lockRow(recruitmentId).forUpdate().fetchOne()
    return findById(recruitmentId)
  }

  private fun lockRow(recruitmentId: RecruitmentId) = dsl
    .select(RECRUITMENT.RECRUITMENT_ID)
    .from(RECRUITMENT)
    .where(RECRUITMENT.RECRUITMENT_ID.eq(recruitmentId.value))

  override fun findById(recruitmentId: RecruitmentId): Either<NotFound, Recruitment> {
    val id = recruitmentId.value
    val row =
      dsl.selectFrom(RECRUITMENT).where(RECRUITMENT.RECRUITMENT_ID.eq(id)).fetchOne()
        ?: return NotFound(id.toString(), "recruitment not found").left()
    val ownerInstruments =
      dsl
        .select(RECRUITMENT_OWNER_INSTRUMENT.OWNER_INSTRUMENT)
        .from(RECRUITMENT_OWNER_INSTRUMENT)
        .where(RECRUITMENT_OWNER_INSTRUMENT.RECRUITMENT_ID.eq(id))
        .fetch(RECRUITMENT_OWNER_INSTRUMENT.OWNER_INSTRUMENT)
        .map { Instrument.valueOf(it!!.name) }
    val genres =
      dsl
        .select(RECRUITMENT_MUSIC_GENRE.GENRE)
        .from(RECRUITMENT_MUSIC_GENRE)
        .where(RECRUITMENT_MUSIC_GENRE.RECRUITMENT_ID.eq(id))
        .fetch(RECRUITMENT_MUSIC_GENRE.GENRE)
        .map { MusicGenre.valueOf(it!!.name) }
    val generations =
      dsl
        .select(RECRUITMENT_REQUIRED_GENERATION.GENERATION_TYPE)
        .from(RECRUITMENT_REQUIRED_GENERATION)
        .where(RECRUITMENT_REQUIRED_GENERATION.RECRUITMENT_ID.eq(id))
        .fetch(RECRUITMENT_REQUIRED_GENERATION.GENERATION_TYPE)
        .map { Generation.valueOf(it!!.name) }
        .toSet()
    val genders =
      dsl
        .select(RECRUITMENT_REQUIRED_GENDER.REQUIRED_GENDER)
        .from(RECRUITMENT_REQUIRED_GENDER)
        .where(RECRUITMENT_REQUIRED_GENDER.RECRUITMENT_ID.eq(id))
        .fetch(RECRUITMENT_REQUIRED_GENDER.REQUIRED_GENDER)
        .map { Gender.valueOf(it!!.name) }
        .toSet()
    val recruited =
      dsl
        .select(RECRUITMENT_RECRUITED_INSTRUMENT.INSTRUMENT, RECRUITMENT_RECRUITED_INSTRUMENT.COUNT)
        .from(RECRUITMENT_RECRUITED_INSTRUMENT)
        .where(RECRUITMENT_RECRUITED_INSTRUMENT.RECRUITMENT_ID.eq(id))
        .fetch()
        .associate { Instrument.valueOf(it.value1()!!.name) to it.value2()!! }
    return Recruitment
      .reconstruct(
        id = recruitmentId,
        owner = PlayerId.from(row.ownerId!!),
        ownerInstruments = ownerInstruments,
        songTitle = SongTitle(row.songTitle!!),
        artist = Artist(row.artist!!),
        name = RecruitmentName.reconstruct(row.name!!),
        genres = genres,
        deadline = DeadLine(row.deadline!!.toInstant(ZoneOffset.UTC)),
        requiredGenerations = generations,
        requiredGenders = genders,
        recruitedInstruments = RequiredInstrumentsAndCounts.reconstruct(NonEmptyMap(recruited)),
        memo = Memo(row.memo!!),
        recruitmentStatus = RecruitmentStatus.valueOf(row.status!!.name),
        deleted = row.deleted!!,
      ).right()
  }
}
