package msq.musiqulapi.infrastructure.query.collab_for_search

import msq.musiqulapi.application.query.colab.collab_for_search.RecruitmentSummary
import msq.musiqulapi.application.query.colab.collab_for_search.SearchCursor
import msq.musiqulapi.application.query.colab.collab_for_search.SearchRecruitmentsInput
import msq.musiqulapi.application.query.colab.collab_for_search.SearchRecruitmentsOutput
import msq.musiqulapi.application.query.colab.collab_for_search.SearchRecruitmentsQueryService
import msq.musiqulapi.domain.model.collab.application.ApplicationStatus
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import msq.musiqulapi.infrastructure.query.application.ApplicationCounts
import msq.musiqulapi.infrastructure.query.application.ApplicationForListTable
import msq.musiqulapi.infrastructure.query.player_summary.PlayerSummaryTable
import org.jooq.Condition
import org.jooq.DSLContext
import org.jooq.Field
import org.jooq.Record
import org.jooq.impl.DSL
import org.jooq.impl.DSL.condition
import org.jooq.impl.DSL.name
import org.jooq.impl.DSL.noCondition
import org.jooq.impl.DSL.row
import org.jooq.impl.DSL.`val`
import org.jooq.impl.SQLDataType
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Isolation
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID
import msq.musiqulapi.infrastructure.query.collab_for_search.RecruitmentForSearchTable as T

// 絞り込み（パートの空き）とカードの参加人数を別の SQL で数えるので、同じ時点のデータを読む
@Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
@Repository
class SearchRecruitmentsQueryServiceImpl(val dsl: DSLContext) : SearchRecruitmentsQueryService {
  override fun findOpenNow(id: UUID, viewer: UUID): RecruitmentSummary? = dsl
    .select(columns(viewer))
    .from(T.TABLE)
    .where(openNow())
    .and(T.RECRUITMENT_ID.eq(id))
    .fetchOne()
    ?.let { toSummaries(listOf(it)).single() }

  override fun search(input: SearchRecruitmentsInput): SearchRecruitmentsOutput {
    val records =
      dsl
        .select(columns(input.viewer))
        .from(T.TABLE)
        .where(openNow())
        .and(keyword(input.keyword))
        .and(overlaps(T.GENRES, input.genres.map { it.name }))
        .and(hasOpenPart(input.instruments.map { it.name }))
        .and(unspecifiedOrOverlaps(T.REQUIRED_GENERATIONS, input.generations.map { it.name }))
        .and(unspecifiedOrOverlaps(T.REQUIRED_GENDERS, input.genders.map { it.name }))
        .and(
          input.after?.let { row(T.DEADLINE, T.RECRUITMENT_ID).gt(it.deadline, it.id) }
            ?: noCondition(),
        ).orderBy(T.DEADLINE, T.RECRUITMENT_ID)
        .limit(input.limit + 1)
        .fetch()
    val items = toSummaries(records.take(input.limit))
    val next =
      if (records.size >
        input.limit
      ) {
        items.last().let { SearchCursor(it.deadline, it.id) }
      } else {
        null
      }
    return SearchRecruitmentsOutput(items, next)
  }

  private fun openNow(): Condition =
    T.STATUS.eq(RecruitmentStatus.OPEN.name).and(T.DEADLINE.gt(Instant.now()))

  private val mine = DSL.field(name("mine"), SQLDataType.BOOLEAN)
  private val applied = DSL.field(name("applied"), SQLDataType.BOOLEAN)

  private fun columns(viewer: UUID?): List<Field<*>> {
    val isMine =
      if (viewer ==
        null
      ) {
        DSL.inline(false)
      } else {
        DSL.field(T.QUALIFIED_OWNER_ID.eq(viewer))
      }
    val hasApplied =
      if (viewer == null) {
        DSL.inline(false)
      } else {
        DSL.field(
          DSL.exists(
            DSL
              .selectOne()
              .from(ApplicationForListTable.TABLE)
              .where(ApplicationForListTable.RECRUITMENT_ID.eq(T.QUALIFIED_RECRUITMENT_ID))
              .and(ApplicationForListTable.APPLICANT_ID.eq(viewer))
              .and(
                ApplicationForListTable.STATUS.`in`(
                  ApplicationStatus.PENDING.name,
                  ApplicationStatus.APPROVED.name,
                ),
              ),
          ),
        )
      }
    return T.COLUMNS + ownerName + isMine.`as`(mine) +
      hasApplied.`as`(applied)
  }

  private val ownerName =
    DSL
      .field(
        DSL
          .select(PlayerSummaryTable.NAME)
          .from(PlayerSummaryTable.TABLE)
          .where(PlayerSummaryTable.PLAYER_ID.eq(T.QUALIFIED_OWNER_ID)),
      ).`as`("owner_name")

  private fun keyword(keyword: String?): Condition {
    if (keyword.isNullOrBlank()) return noCondition()
    val k = keyword.trim()
    return T.NAME
      .containsIgnoreCase(
        k,
      ).or(T.SONG_TITLE.containsIgnoreCase(k))
      .or(T.ARTIST.containsIgnoreCase(k))
  }

  private fun overlaps(field: Field<Array<String>?>, values: List<String>): Condition =
    if (values.isEmpty()) {
      noCondition()
    } else {
      condition(
        "{0} && {1}",
        field,
        `val`(values.toTypedArray(), field),
      )
    }

  private fun unspecifiedOrOverlaps(field: Field<Array<String>?>, values: List<String>): Condition =
    if (values.isEmpty()) {
      noCondition()
    } else {
      condition(
        "cardinality({0}) = 0",
        field,
      ).or(overlaps(field, values))
    }

  private fun hasOpenPart(instruments: List<String>): Condition {
    if (instruments.isEmpty()) return noCondition()
    val part =
      DSL
        .table(
          "jsonb_each_text({0})",
          T.RECRUITED_INSTRUMENTS,
        ).`as`("part", "instrument", "capacity")
    val instrument = DSL.field(name("part", "instrument"), SQLDataType.CLOB)
    val capacity = DSL.field(name("part", "capacity"), SQLDataType.CLOB)
    val approved =
      DSL
        .selectCount()
        .from(ApplicationForListTable.TABLE)
        .where(ApplicationForListTable.RECRUITMENT_ID.eq(T.QUALIFIED_RECRUITMENT_ID))
        .and(ApplicationForListTable.INSTRUMENT.eq(instrument))
        .and(ApplicationForListTable.STATUS.eq(ApplicationStatus.APPROVED.name))
    return DSL.exists(
      DSL
        .selectOne()
        .from(part)
        .where(instrument.`in`(instruments))
        .and(capacity.cast(SQLDataType.INTEGER).gt(approved)),
    )
  }

  private fun toSummaries(records: List<Record>): List<RecruitmentSummary> {
    val counts = ApplicationCounts.fetch(dsl, records.map { it[T.RECRUITMENT_ID]!! })
    return records.map { toSummary(it, counts) }
  }

  private fun toSummary(r: Record, counts: ApplicationCounts) = RecruitmentSummary(
    id = r[T.RECRUITMENT_ID]!!,
    ownerId = r[T.OWNER_ID]!!,
    ownerName = r.get(ownerName),
    name = r[T.NAME]!!,
    songTitle = r[T.SONG_TITLE]!!,
    artist = r[T.ARTIST]!!,
    genres = r[T.GENRES]!!.map(MusicGenre::valueOf),
    ownerInstruments = r[T.OWNER_INSTRUMENTS]!!.map(Instrument::valueOf),
    parts = counts.parts(r[T.RECRUITMENT_ID]!!, r[T.RECRUITED_INSTRUMENTS]!!),
    requiredGenerations = r[T.REQUIRED_GENERATIONS]!!.map(Generation::valueOf),
    requiredGenders = r[T.REQUIRED_GENDERS]!!.map(Gender::valueOf),
    deadline = r.get(T.DEADLINE, Instant::class.java),
    memo = r[T.MEMO]!!,
    mine = r[mine] == true,
    applied = r[applied] == true,
  )
}
