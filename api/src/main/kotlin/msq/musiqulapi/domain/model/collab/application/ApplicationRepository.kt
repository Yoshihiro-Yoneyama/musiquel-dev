package msq.musiqulapi.domain.model.collab.application

import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Instrument

interface ApplicationRepository {
  fun findById(id: ApplicationId): Application?

  fun findPending(recruitmentId: RecruitmentId, instrument: Instrument): List<Application>

  fun existsPendingOrApproved(recruitmentId: RecruitmentId, applicant: PlayerId): Boolean

  fun countApprovedByInstrument(recruitmentId: RecruitmentId): Map<Instrument, Int>

  /** 同じ募集に承認待ちか参加中の応募がすでにあれば（同時に応募されたときも）入れずに false */
  fun insert(application: Application): Boolean

  fun updateIfStatus(application: Application, expected: ApplicationStatus): Boolean
}
