package msq.musiqulapi.infrastructure.query.my_recruitment

import msq.musiqulapi.application.query.colab.my_recruitment.Applicant
import msq.musiqulapi.application.query.colab.my_recruitment.MyRecruitment
import msq.musiqulapi.application.query.colab.my_recruitment.MyRecruitmentsQueryService
import msq.musiqulapi.application.query.colab.my_recruitment.RecruitedPart
import msq.musiqulapi.application.query.colab.my_recruitment.RecruitmentApplicants
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.infrastructure.query.collab_for_search.PlayerSummaryTable
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.stereotype.Repository
import java.time.Clock
import java.time.Instant
import java.time.Year
import java.util.UUID
import msq.musiqulapi.infrastructure.query.application.ApplicationForListTable as A
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable as R

@Repository
class MyRecruitmentsQueryServiceImpl(private val dsl: DSLContext, private val clock: Clock) :
  MyRecruitmentsQueryService {
  private val count = DSL.count().`as`("count")

  override fun list(owner: UUID): List<MyRecruitment> = fetchRecruitments(R.OWNER_ID.eq(owner))

  override fun findApplicants(recruitmentId: UUID, owner: UUID): RecruitmentApplicants? {
    val recruitment =
      fetchRecruitments(R.RECRUITMENT_ID.eq(recruitmentId).and(R.OWNER_ID.eq(owner)))
        .singleOrNull() ?: return null
    val currentYear = Year.now(clock)
    val applicants =
      dsl
        .select(A.APPLICATION_ID, A.INSTRUMENT, A.STATUS, A.APPLIED_AT)
        .select(PlayerSummaryTable.NAME, PlayerSummaryTable.PUBLIC_BIRTH_YEAR)
        .from(A.TABLE)
        .leftJoin(PlayerSummaryTable.TABLE)
        .on(PlayerSummaryTable.PLAYER_ID.eq(A.APPLICANT_ID))
        .where(A.RECRUITMENT_ID.eq(recruitmentId))
        .orderBy(A.APPLIED_AT, A.APPLICATION_ID)
        .fetch()
        .map {
          Applicant(
            applicationId = it[A.APPLICATION_ID]!!,
            name = it[PlayerSummaryTable.NAME],
            instrument = Instrument.valueOf(it[A.INSTRUMENT]!!),
            generation =
            it[PlayerSummaryTable.PUBLIC_BIRTH_YEAR]?.let { year ->
              Generation.of(year.toInt(), currentYear)
            },
            appliedAt = it.get(A.APPLIED_AT, Instant::class.java),
            status = ApplicationStatus.valueOf(it[A.STATUS]!!),
          )
        }
    return RecruitmentApplicants(recruitment, applicants)
  }

  private fun fetchRecruitments(condition: Condition): List<MyRecruitment> {
    val rows =
      dsl
        .select(
          R.RECRUITMENT_ID,
          R.NAME,
          R.SONG_TITLE,
          R.ARTIST,
          R.STATUS,
          R.DEADLINE,
          R.RECRUITED_INSTRUMENTS,
        ).from(R.TABLE)
        .where(condition)
        .orderBy(R.DEADLINE.desc(), R.RECRUITMENT_ID)
        .fetch()
    if (rows.isEmpty()) return emptyList()

    val counts =
      dsl
        .select(A.RECRUITMENT_ID, A.INSTRUMENT, A.STATUS, count)
        .from(A.TABLE)
        .where(A.RECRUITMENT_ID.`in`(rows.map { it[R.RECRUITMENT_ID] }))
        .groupBy(A.RECRUITMENT_ID, A.INSTRUMENT, A.STATUS)
        .fetch()
        .groupBy { it[A.RECRUITMENT_ID]!! }

    return rows.map { row ->
      val id = row[R.RECRUITMENT_ID]!!
      val countsOfRecruitment = counts[id].orEmpty()
      val approved =
        countsOfRecruitment
          .filter { it[A.STATUS] == ApplicationStatus.APPROVED.name }
          .associate { Instrument.valueOf(it[A.INSTRUMENT]!!) to it[count] }
      MyRecruitment(
        id = id,
        name = row[R.NAME]!!,
        songTitle = row[R.SONG_TITLE]!!,
        artist = row[R.ARTIST]!!,
        status = RecruitmentStatus.valueOf(row[R.STATUS]!!),
        deadline = row.get(R.DEADLINE, Instant::class.java),
        parts =
        RecruitmentForSearchTable
          .fromJsonb(row[R.RECRUITED_INSTRUMENTS]!!)
          .map { (instrument, capacity) ->
            val part = Instrument.valueOf(instrument)
            RecruitedPart(part, approved[part] ?: 0, capacity)
          }.sortedBy { it.instrument.ordinal },
        pendingCount =
        countsOfRecruitment
          .filter { it[A.STATUS] == ApplicationStatus.PENDING.name }
          .sumOf { it[count] },
      )
    }
  }
}
