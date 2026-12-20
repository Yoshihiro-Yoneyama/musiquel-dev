package msq.musiqulapi.application.query.player_summary

import msq.musiqulapi.domain.model.util.Instrument
import java.util.UUID

interface PlayerSummaryRepository {
  fun save(
    playerId: UUID,
    name: String,
    publicBirthYear: Int?,
    instruments: List<Instrument>,
    introduction: String,
  )
}
