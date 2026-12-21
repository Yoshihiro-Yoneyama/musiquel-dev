package msq.musiqulapi.infrastructure.command.player

import msq.musiqulapi.domain.model.player.BirthYear
import msq.musiqulapi.domain.model.player.Introduction
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.player.PlayerName
import msq.musiqulapi.domain.model.player.PlayerProfile
import msq.musiqulapi.domain.model.player.PlayerProfileRepository
import msq.musiqulapi.domain.model.util.Instrument
import nu.studer.sample.enums.InstrumentType
import nu.studer.sample.tables.references.PLAYER_PROFILE
import nu.studer.sample.tables.references.PLAYER_PROFILE_INSTRUMENT
import org.jooq.DSLContext
import org.jooq.impl.DSL
import org.springframework.stereotype.Repository

@Repository
class PlayerProfileRepositoryImpl(private val dsl: DSLContext) : PlayerProfileRepository {

  override fun find(playerId: PlayerId): PlayerProfile? {
    val row =
      dsl.selectFrom(PLAYER_PROFILE).where(PLAYER_PROFILE.PLAYER_ID.eq(playerId.value)).fetchOne()
        ?: return null
    val instruments =
      dsl
        .select(PLAYER_PROFILE_INSTRUMENT.INSTRUMENT)
        .from(PLAYER_PROFILE_INSTRUMENT)
        .where(PLAYER_PROFILE_INSTRUMENT.PLAYER_ID.eq(playerId.value))
        .fetch(PLAYER_PROFILE_INSTRUMENT.INSTRUMENT)
        .map { Instrument.valueOf(it!!.name) }
        .toSet()
    return PlayerProfile(
      playerId = playerId,
      name = PlayerName(row.name!!),
      birthYear = BirthYear.reconstruct(row.birthYear!!.toInt()),
      birthYearPublic = row.birthYearPublic!!,
      instruments = instruments,
      introduction = Introduction(row.introduction!!),
    )
  }

  override fun exists(playerId: PlayerId): Boolean =
    dsl.fetchExists(PLAYER_PROFILE, PLAYER_PROFILE.PLAYER_ID.eq(playerId.value))

  override fun save(profile: PlayerProfile) {
    val id = profile.playerId.value
    dsl
      .insertInto(PLAYER_PROFILE)
      .set(PLAYER_PROFILE.PLAYER_ID, id)
      .set(PLAYER_PROFILE.NAME, profile.name.value)
      .set(PLAYER_PROFILE.BIRTH_YEAR, profile.birthYear.value.toShort())
      .set(PLAYER_PROFILE.BIRTH_YEAR_PUBLIC, profile.birthYearPublic)
      .set(PLAYER_PROFILE.INTRODUCTION, profile.introduction.value)
      .onConflict(PLAYER_PROFILE.PLAYER_ID)
      .doUpdate()
      .set(PLAYER_PROFILE.NAME, profile.name.value)
      .set(PLAYER_PROFILE.BIRTH_YEAR, profile.birthYear.value.toShort())
      .set(PLAYER_PROFILE.BIRTH_YEAR_PUBLIC, profile.birthYearPublic)
      .set(PLAYER_PROFILE.INTRODUCTION, profile.introduction.value)
      .set(PLAYER_PROFILE.UPDATED_AT, DSL.currentLocalDateTime())
      .execute()
    dsl
      .deleteFrom(
        PLAYER_PROFILE_INSTRUMENT,
      ).where(PLAYER_PROFILE_INSTRUMENT.PLAYER_ID.eq(id))
      .execute()
    dsl
      .batch(
        profile.instruments.map { instrument ->
          dsl
            .insertInto(PLAYER_PROFILE_INSTRUMENT)
            .set(PLAYER_PROFILE_INSTRUMENT.PLAYER_ID, id)
            .set(PLAYER_PROFILE_INSTRUMENT.INSTRUMENT, InstrumentType.valueOf(instrument.name))
        },
      ).execute()
  }
}
