package msq.musiqulapi.application.query.colab.collab_for_search

import java.util.UUID

interface CollabForSearchQueryRepository {
  fun insertOpen(id: UUID, owner: UUID, fields: EditableRecruitmentFields)

  fun updateEditableFields(id: UUID, fields: EditableRecruitmentFields)

  fun close(id: UUID)

  fun savePlayerSummary(playerId: UUID, name: String, publicBirthYear: Int?)
}
