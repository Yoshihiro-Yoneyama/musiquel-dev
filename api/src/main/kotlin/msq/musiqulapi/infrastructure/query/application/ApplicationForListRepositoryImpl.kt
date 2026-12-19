package msq.musiqulapi.infrastructure.query.application

import msq.musiqulapi.application.query.colab.application.ApplicationForListRepository
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID
import msq.musiqulapi.infrastructure.query.application.ApplicationForListTable as A

@Repository
class ApplicationForListRepositoryImpl(private val dsl: DSLContext) : ApplicationForListRepository {
  override fun insertPending(
    id: UUID,
    applicant: UUID,
    recruitmentId: UUID,
    instrument: String,
    appliedAt: Instant,
  ) {
    dsl
      .insertInto(A.TABLE)
      .set(A.APPLICATION_ID, id)
      .set(A.APPLICANT_ID, applicant)
      .set(A.RECRUITMENT_ID, recruitmentId)
      .set(A.INSTRUMENT, instrument)
      .set(A.STATUS, ApplicationStatus.PENDING.name)
      .set(A.APPLIED_AT, appliedAt)
      .execute()
  }

  override fun updateStatus(id: UUID, status: ApplicationStatus) {
    dsl
      .update(A.TABLE)
      .set(A.STATUS, status.name)
      .where(A.APPLICATION_ID.eq(id))
      .execute()
  }

  override fun delete(id: UUID) {
    dsl.deleteFrom(A.TABLE).where(A.APPLICATION_ID.eq(id)).execute()
  }
}
