package msq.musiqulapi.infrastructure.query.collab_for_search

import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.name
import org.jooq.impl.DSL.table
import org.jooq.impl.SQLDataType

object PlayerSummaryTable {
  val TABLE = table(name("musiqul_query", "player_summary"))
  val PLAYER_ID = field(name("musiqul_query", "player_summary", "player_id"), SQLDataType.UUID)
  val NAME = field(name("musiqul_query", "player_summary", "name"), SQLDataType.VARCHAR(20))
  val PUBLIC_BIRTH_YEAR =
    field(name("musiqul_query", "player_summary", "public_birth_year"), SQLDataType.SMALLINT)
}
