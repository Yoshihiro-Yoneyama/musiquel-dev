package msq.musiqulapi.application.query.player

import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import java.util.UUID

interface PublicProfileQueryService {
  /** プロフィールを登録していなければ null */
  fun find(playerId: UUID): PublicProfile?
}

data class PublicProfile(
  val playerId: UUID,
  val name: String,
  /** 生まれた年を公開していなければ null */
  val generation: Generation?,
  val instruments: List<Instrument>,
  val introduction: String,
  /** 承認された応募の数。自分の募集は数えない */
  val collabCount: Int,
)
