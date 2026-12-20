package msq.musiqulapi.infrastructure.query.application

import msq.musiqulapi.application.query.colab.RecruitedPart
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable
import org.jooq.DSLContext
import org.jooq.JSONB
import org.jooq.impl.DSL
import java.util.UUID
import msq.musiqulapi.infrastructure.query.application.ApplicationForListTable as A

class ApplicationCounts private constructor(
  private val counts: Map<UUID, Map<ApplicationStatus, Map<Instrument, Int>>>,
) {
  fun of(recruitmentId: UUID, status: ApplicationStatus): Map<Instrument, Int> =
    counts[recruitmentId]?.get(status).orEmpty()

  fun parts(recruitmentId: UUID, recruitedInstruments: JSONB): List<RecruitedPart> {
    val approved = of(recruitmentId, ApplicationStatus.APPROVED)
    return RecruitmentForSearchTable
      .fromJsonb(recruitedInstruments)
      .map { (instrument, capacity) ->
        val part = Instrument.valueOf(instrument)
        RecruitedPart(part, approved[part] ?: 0, capacity)
      }.sortedBy { it.instrument.ordinal }
  }

  companion object {
    private val count = DSL.count().`as`("count")

    fun fetch(dsl: DSLContext, recruitmentIds: Collection<UUID>): ApplicationCounts {
      if (recruitmentIds.isEmpty()) return ApplicationCounts(emptyMap())
      val counts =
        dsl
          .select(A.RECRUITMENT_ID, A.STATUS, A.INSTRUMENT, count)
          .from(A.TABLE)
          .where(A.RECRUITMENT_ID.`in`(recruitmentIds))
          .groupBy(A.RECRUITMENT_ID, A.STATUS, A.INSTRUMENT)
          .fetch()
          .groupBy({ it[A.RECRUITMENT_ID]!! }) { it }
          .mapValues { (_, rows) ->
            rows
              .groupBy { ApplicationStatus.valueOf(it[A.STATUS]!!) }
              .mapValues { (_, byStatus) ->
                byStatus.associate { Instrument.valueOf(it[A.INSTRUMENT]!!) to it[count] }
              }
          }
      return ApplicationCounts(counts)
    }
  }
}
