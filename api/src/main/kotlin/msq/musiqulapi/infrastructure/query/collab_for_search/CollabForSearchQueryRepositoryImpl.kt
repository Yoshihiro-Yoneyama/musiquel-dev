package msq.musiqulapi.infrastructure.query.collab_for_search

import msq.musiqulapi.application.query.colab.collab_for_search.CollabForSearchQueryRepository
import msq.musiqulapi.application.query.colab.collab_for_search.EditableRecruitmentFields
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.ARTIST
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.DEADLINE
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.GENRES
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.MEMO
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.NAME
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.OWNER_ID
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.OWNER_INSTRUMENTS
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.RECRUITED_INSTRUMENTS
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.RECRUITMENT_ID
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.REQUIRED_GENDERS
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.REQUIRED_GENERATIONS
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.SONG_TITLE
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.STATUS
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.TABLE
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable.toJsonb
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class CollabForSearchQueryRepositoryImpl(val dsl: DSLContext) : CollabForSearchQueryRepository {
  override fun insertOpen(id: UUID, owner: UUID, fields: EditableRecruitmentFields) {
    dsl
      .insertInto(TABLE)
      .set(RECRUITMENT_ID, id)
      .set(OWNER_ID, owner)
      .set(STATUS, RecruitmentStatus.OPEN.name)
      .set(fieldValues(fields))
      .execute()
  }

  override fun updateEditableFields(id: UUID, fields: EditableRecruitmentFields) {
    dsl
      .update(TABLE)
      .set(fieldValues(fields))
      .where(RECRUITMENT_ID.eq(id))
      .execute()
  }

  override fun close(id: UUID) {
    dsl
      .update(
        TABLE,
      ).set(STATUS, RecruitmentStatus.CLOSE.name)
      .where(RECRUITMENT_ID.eq(id))
      .execute()
  }

  private fun fieldValues(fields: EditableRecruitmentFields) = mapOf(
    NAME to fields.name,
    SONG_TITLE to fields.songTitle,
    ARTIST to fields.artist,
    GENRES to fields.genres.toTypedArray(),
    OWNER_INSTRUMENTS to fields.ownerInstruments.toTypedArray(),
    RECRUITED_INSTRUMENTS to toJsonb(fields.recruitedInstruments),
    REQUIRED_GENERATIONS to fields.requiredGenerations.toTypedArray(),
    REQUIRED_GENDERS to fields.requiredGenders.toTypedArray(),
    DEADLINE to fields.deadline,
    MEMO to fields.memo,
  )

  override fun savePlayerSummary(playerId: UUID, name: String, publicBirthYear: Int?) {
    val birthYear = publicBirthYear?.toShort()
    dsl
      .insertInto(PlayerSummaryTable.TABLE)
      .set(PlayerSummaryTable.PLAYER_ID, playerId)
      .set(PlayerSummaryTable.NAME, name)
      .set(PlayerSummaryTable.PUBLIC_BIRTH_YEAR, birthYear)
      .onConflict(PlayerSummaryTable.PLAYER_ID)
      .doUpdate()
      .set(PlayerSummaryTable.NAME, name)
      .set(PlayerSummaryTable.PUBLIC_BIRTH_YEAR, birthYear)
      .execute()
  }
}
