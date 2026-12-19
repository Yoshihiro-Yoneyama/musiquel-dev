package msq.musiqulapi.application.query.colab.my_recruitment

import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import java.time.Instant
import java.util.UUID

interface MyRecruitmentsQueryService {
  /** 締め切り日の新しい順 */
  fun list(owner: UUID): List<MyRecruitment>

  /** 募集がないか、owner の募集でなければ null */
  fun findApplicants(recruitmentId: UUID, owner: UUID): RecruitmentApplicants?
}

data class MyRecruitment(
  val id: UUID,
  val name: String,
  val songTitle: String,
  val artist: String,
  val status: RecruitmentStatus,
  val deadline: Instant,
  val parts: List<RecruitedPart>,
  val pendingCount: Int,
)

data class RecruitedPart(val instrument: Instrument, val approved: Int, val capacity: Int)

data class RecruitmentApplicants(val recruitment: MyRecruitment, val applicants: List<Applicant>)

data class Applicant(
  val applicationId: UUID,
  /** プロフィールを登録していなければ null */
  val name: String?,
  val instrument: Instrument,
  /** プロフィールを登録していないか、生まれた年を公開していなければ null */
  val generation: Generation?,
  val appliedAt: Instant,
  val status: ApplicationStatus,
)
