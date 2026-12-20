package msq.musiqulapi.infrastructure.query.player_summary

import msq.musiqulapi.application.query.player_summary.PlayerSummaryRepository
import msq.musiqulapi.domain.model.util.Instrument
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.util.UUID
import msq.musiqulapi.infrastructure.query.player_summary.PlayerSummaryTable as P

@Repository
class PlayerSummaryRepositoryImpl(private val dsl: DSLContext) : PlayerSummaryRepository {
  override fun save(
    playerId: UUID,
    name: String,
    publicBirthYear: Int?,
    instruments: List<Instrument>,
    introduction: String,
  ) {
    val values =
      mapOf(
        P.NAME to name,
        P.PUBLIC_BIRTH_YEAR to publicBirthYear?.toShort(),
        P.INSTRUMENTS to instruments.map { it.name }.toTypedArray(),
        P.INTRODUCTION to introduction,
      )
    dsl
      .insertInto(P.TABLE)
      .set(P.PLAYER_ID, playerId)
      .set(values)
      .onConflict(P.PLAYER_ID)
      .doUpdate()
      .set(values)
      .execute()
  }
}
