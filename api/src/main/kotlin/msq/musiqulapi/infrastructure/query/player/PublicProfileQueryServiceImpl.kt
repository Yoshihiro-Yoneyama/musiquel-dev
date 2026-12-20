package msq.musiqulapi.infrastructure.query.player

import msq.musiqulapi.application.query.player.PublicProfile
import msq.musiqulapi.application.query.player.PublicProfileQueryService
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.stereotype.Repository
import java.time.Clock
import java.time.Year
import java.util.UUID
import msq.musiqulapi.infrastructure.query.application.ApplicationForListTable as A
import msq.musiqulapi.infrastructure.query.player_summary.PlayerSummaryTable as P

@Repository
class PublicProfileQueryServiceImpl(private val dsl: DSLContext, private val clock: Clock) :
  PublicProfileQueryService {
  private val collabCount =
    DSL
      .field(
        DSL
          .selectCount()
          .from(A.TABLE)
          .where(A.APPLICANT_ID.eq(P.PLAYER_ID))
          .and(A.STATUS.eq(ApplicationStatus.APPROVED.name)),
      ).`as`("collab_count")

  override fun find(playerId: UUID): PublicProfile? = dsl
    .select(P.PLAYER_ID, P.NAME, P.PUBLIC_BIRTH_YEAR, P.INSTRUMENTS, P.INTRODUCTION, collabCount)
    .from(P.TABLE)
    .where(P.PLAYER_ID.eq(playerId))
    .fetchOne()
    ?.let {
      PublicProfile(
        playerId = it[P.PLAYER_ID]!!,
        name = it[P.NAME]!!,
        generation =
        it[P.PUBLIC_BIRTH_YEAR]?.let { year ->
          Generation.of(
            year.toInt(),
            Year.now(clock),
          )
        },
        instruments = it[P.INSTRUMENTS]!!.map(Instrument::valueOf),
        introduction = it[P.INTRODUCTION]!!,
        collabCount = it[collabCount]!!,
      )
    }
}
