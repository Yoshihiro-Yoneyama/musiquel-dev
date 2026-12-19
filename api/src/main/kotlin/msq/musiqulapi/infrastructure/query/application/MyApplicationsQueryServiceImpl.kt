package msq.musiqulapi.infrastructure.query.application

import msq.musiqulapi.application.query.colab.application.MyApplication
import msq.musiqulapi.application.query.colab.application.MyApplicationStatus
import msq.musiqulapi.application.query.colab.application.MyApplicationsQueryService
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.infrastructure.query.collab_for_search.PlayerSummaryTable
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.name
import org.jooq.impl.SQLDataType
import org.springframework.stereotype.Repository
import java.time.Clock
import java.time.Instant
import java.util.UUID
import msq.musiqulapi.infrastructure.query.application.ApplicationForListTable as A

@Repository
class MyApplicationsQueryServiceImpl(private val dsl: DSLContext, private val clock: Clock) :
  MyApplicationsQueryService {
  private fun recruitmentColumn(column: String) = name("musiqul_query", "recruitment", column)

  private val recruitmentId = field(recruitmentColumn("recruitment_id"), SQLDataType.UUID)
  private val recruitmentName = field(recruitmentColumn("name"), SQLDataType.CLOB)
  private val songTitle = field(recruitmentColumn("song_title"), SQLDataType.CLOB)
  private val artist = field(recruitmentColumn("artist"), SQLDataType.CLOB)
  private val recruitmentStatus = field(recruitmentColumn("status"), SQLDataType.CLOB)
  private val deadline = field(recruitmentColumn("deadline"), SQLDataType.INSTANT)
  private val ownerId = field(recruitmentColumn("owner_id"), SQLDataType.UUID)
  private val ownerName =
    DSL
      .field(
        DSL
          .select(PlayerSummaryTable.NAME)
          .from(PlayerSummaryTable.TABLE)
          .where(PlayerSummaryTable.PLAYER_ID.eq(ownerId)),
      ).`as`("owner_name")

  override fun list(applicant: UUID): List<MyApplication> {
    val now = clock.instant()
    return dsl
      .select(A.APPLICATION_ID, A.RECRUITMENT_ID, A.INSTRUMENT, A.STATUS, A.APPLIED_AT)
      .select(recruitmentName, songTitle, artist, recruitmentStatus, deadline, ownerName)
      .from(A.TABLE)
      .join(RecruitmentForSearchTable.TABLE)
      .on(recruitmentId.eq(A.RECRUITMENT_ID))
      .where(A.APPLICANT_ID.eq(applicant))
      .orderBy(A.APPLIED_AT.desc(), A.APPLICATION_ID)
      .fetch()
      .map {
        val status = ApplicationStatus.valueOf(it[A.STATUS]!!)
        val ended =
          it[recruitmentStatus] != RecruitmentStatus.OPEN.name ||
            !it.get(deadline, Instant::class.java).isAfter(now)
        MyApplication(
          id = it[A.APPLICATION_ID]!!,
          recruitmentId = it[A.RECRUITMENT_ID]!!,
          name = it[recruitmentName]!!,
          songTitle = it[songTitle]!!,
          artist = it[artist]!!,
          ownerName = it[ownerName],
          instrument = Instrument.valueOf(it[A.INSTRUMENT]!!),
          status =
          when {
            status == ApplicationStatus.REJECTED -> MyApplicationStatus.REJECTED
            status == ApplicationStatus.APPROVED -> MyApplicationStatus.APPROVED
            ended -> MyApplicationStatus.ENDED
            else -> MyApplicationStatus.PENDING
          },
          appliedAt = it.get(A.APPLIED_AT, Instant::class.java),
        )
      }
  }
}
