package msq.musiqulapi.application.query.colab.collab_for_search

import msq.musiqulapi.application.query.colab.RecruitedPart
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import java.time.Instant
import java.util.Base64
import java.util.UUID

interface SearchRecruitmentsQueryService {
  fun search(input: SearchRecruitmentsInput): SearchRecruitmentsOutput

  fun findOpenNow(id: UUID, viewer: UUID): RecruitmentSummary?
}

data class SearchRecruitmentsInput(
  val keyword: String? = null,
  val genres: Set<MusicGenre> = emptySet(),
  val instruments: Set<Instrument> = emptySet(),
  val generations: Set<Generation> = emptySet(),
  val genders: Set<Gender> = emptySet(),
  val after: SearchCursor? = null,
  val viewer: UUID? = null,
  val limit: Int = 20,
)

data class SearchRecruitmentsOutput(val items: List<RecruitmentSummary>, val next: SearchCursor?)

data class RecruitmentSummary(
  val id: UUID,
  val ownerId: UUID,
  /** プロフィールを登録していない募集者なら null */
  val ownerName: String?,
  val name: String,
  val songTitle: String,
  val artist: String,
  val genres: List<MusicGenre>,
  val ownerInstruments: List<Instrument>,
  val parts: List<RecruitedPart>,
  val requiredGenerations: List<Generation>,
  val requiredGenders: List<Gender>,
  val deadline: Instant,
  val memo: String,
  val mine: Boolean,
  /** 見ている利用者が、承認待ちか参加中の応募をしているか */
  val applied: Boolean,
)

data class SearchCursor(val deadline: Instant, val id: UUID) {
  fun encode(): String =
    Base64.getUrlEncoder().withoutPadding().encodeToString("$deadline|$id".toByteArray())

  companion object {
    fun decode(value: String): SearchCursor {
      val (deadline, id) = String(Base64.getUrlDecoder().decode(value)).split("|", limit = 2)
      return SearchCursor(Instant.parse(deadline), UUID.fromString(id))
    }
  }
}
