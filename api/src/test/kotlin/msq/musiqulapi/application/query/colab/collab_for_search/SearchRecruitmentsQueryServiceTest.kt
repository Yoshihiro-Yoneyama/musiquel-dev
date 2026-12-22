@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.application.query.colab.collab_for_search

import msq.musiqulapi.DatabaseTest
import msq.musiqulapi.application.command.collab.application.ApplicationCommandService
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.GenerationType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.InstrumentType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.MusicGenreType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.RequiredGenderType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandService
import msq.musiqulapi.application.command.player.RegisterProfileInput
import msq.musiqulapi.application.command.player.RegisterProfileService
import msq.musiqulapi.application.query.colab.RecruitedPart
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentClosedEvent
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import org.jooq.DSLContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class SearchRecruitmentsQueryServiceTest : DatabaseTest() {
  @Autowired lateinit var sut: SearchRecruitmentsQueryService

  @Autowired lateinit var recruitCommandService: RecruitCommandService

  @Autowired lateinit var projector: CollabForSearchProjector

  @Autowired lateinit var applicationCommandService: ApplicationCommandService

  @Autowired lateinit var registerProfileService: RegisterProfileService

  @Autowired lateinit var dsl: DSLContext

  private val isolationKey = UUID.randomUUID().toString()

  private val owner: UUID by lazy {
    val id = UUID.randomUUID()
    dsl.execute("insert into musiqul_command.player (player_id) values (?)", id)
    saveProfile(id, "募集者")
    id
  }

  private fun saveProfile(owner: UUID, name: String) = registerProfileService.save(
    RegisterProfileInput(owner, name, 1995, true, listOf(Instrument.GUITAR), ""),
  )

  private fun apply(recruitment: UUID, instrument: Instrument): UUID {
    val applicant = UUID.randomUUID()
    dsl.execute("insert into musiqul_command.player (player_id) values (?)", applicant)
    saveProfile(applicant, "応募者")
    return applicationCommandService.apply(recruitment, applicant, instrument).getOrNull()!!
  }

  private fun recruit(
    name: String = "募集",
    songTitle: String = "曲",
    artist: String = "",
    genres: List<MusicGenreType> = emptyList(),
    instruments: Map<InstrumentType, Short> = mapOf(InstrumentType.DRUM to 1),
    generations: Set<GenerationType> = emptySet(),
    genders: Set<RequiredGenderType> = emptySet(),
    deadline: Instant = Instant.now().plus(7, ChronoUnit.DAYS),
  ): UUID = recruitCommandService
    .recruit(
      RecruitCommandInput(
        owner = owner,
        ownerInstruments = emptyList(),
        songTitle = songTitle,
        artist = artist,
        name = "$name $isolationKey",
        genre = genres,
        deadline = deadline,
        generations = generations,
        requiredGenders = genders,
        recruitedInstruments = instruments,
        memo = "",
      ),
    ).getOrNull()!!
    .id

  private fun search(input: SearchRecruitmentsInput = SearchRecruitmentsInput()) =
    sut.search(input.copy(keyword = input.keyword ?: isolationKey))

  private fun ids(input: SearchRecruitmentsInput = SearchRecruitmentsInput()) = search(input)
    .items
    .map {
      it.id
    }.toSet()

  @Test
  fun キーワードはコラボ名と曲名とアーティスト名に大文字小文字を区別せず部分一致する() {
    val byName = recruit(name = "Sakura Band")
    val bySong = recruit(songTitle = "Sakura")
    val byArtist = recruit(artist = "sakura sisters")
    recruit(songTitle = "桜")

    val found =
      sut.search(SearchRecruitmentsInput(keyword = "SAKURA")).items.map { it.id }.filter {
        it in
          setOf(byName, bySong, byArtist)
      }

    assertEquals(setOf(byName, bySong, byArtist), found.toSet())
    assertEquals(4, ids().size)
  }

  @Test
  fun 締め切りが過ぎた募集と締め切った募集は出ない() {
    val open = recruit()
    val passed = recruit()
    dsl.execute(
      "update musiqul_query.recruitment set deadline = now() - interval '1 day' where recruitment_id = ?",
      passed,
    )
    val closed = recruit()
    projector.on(
      RecruitmentClosedEvent(DomainEventId(UUID.randomUUID()), RecruitmentId.from(closed)),
    )

    assertEquals(setOf(open), ids())
  }

  @Test
  fun ジャンルと募集パートはどれかが一致すれば出る() {
    val rock =
      recruit(
        genres = listOf(MusicGenreType.ROCK),
        instruments =
        mapOf(InstrumentType.DRUM to 1),
      )
    val jazz =
      recruit(
        genres = listOf(MusicGenreType.JAZZ),
        instruments =
        mapOf(InstrumentType.PIANO to 2),
      )
    recruit(genres = listOf(MusicGenreType.ANIME), instruments = mapOf(InstrumentType.VOCAL to 1))

    assertEquals(
      setOf(rock, jazz),
      ids(SearchRecruitmentsInput(genres = setOf(MusicGenre.ROCK, MusicGenre.JAZZ))),
    )
    assertEquals(setOf(jazz), ids(SearchRecruitmentsInput(instruments = setOf(Instrument.PIANO))))
    assertEquals(
      setOf(rock),
      ids(
        SearchRecruitmentsInput(
          genres = setOf(MusicGenre.ROCK, MusicGenre.JAZZ),
          instruments = setOf(Instrument.DRUM),
        ),
      ),
    )
  }

  @Test
  fun 楽器で絞り込むとその楽器のパートに空きのある募集だけが出る() {
    val drumFilled =
      recruit(instruments = mapOf(InstrumentType.DRUM to 1, InstrumentType.GUITAR to 1))
    applicationCommandService.approve(apply(drumFilled, Instrument.DRUM), owner)
    val drumPending = recruit(instruments = mapOf(InstrumentType.DRUM to 1))
    apply(drumPending, Instrument.DRUM)
    val drumHalf = recruit(instruments = mapOf(InstrumentType.DRUM to 2))
    applicationCommandService.approve(apply(drumHalf, Instrument.DRUM), owner)

    assertEquals(
      setOf(drumPending, drumHalf),
      ids(SearchRecruitmentsInput(instruments = setOf(Instrument.DRUM))),
    )
    assertEquals(
      setOf(drumFilled),
      ids(SearchRecruitmentsInput(instruments = setOf(Instrument.GUITAR))),
    )
    assertEquals(
      setOf(drumFilled, drumPending, drumHalf),
      ids(SearchRecruitmentsInput(instruments = setOf(Instrument.DRUM, Instrument.GUITAR))),
    )
    assertEquals(setOf(drumFilled, drumPending, drumHalf), ids())
  }

  @Test
  fun 年齢と性別は指定していない募集も出る() {
    val twenties =
      recruit(
        generations = setOf(GenerationType.TWENTIES),
        genders = setOf(RequiredGenderType.FEMALE_ONLY),
      )
    val unspecified = recruit()
    recruit(generations = setOf(GenerationType.FORTIES))
    recruit(genders = setOf(RequiredGenderType.MALE_ONLY))

    assertEquals(
      setOf(twenties, unspecified),
      ids(
        SearchRecruitmentsInput(
          generations = setOf(Generation.TWENTIES),
          genders = setOf(Gender.FEMALE_ONLY),
        ),
      ),
    )
  }

  @Test
  fun 締切日の近い順に20件ずつ返し続きの位置で残りを返す() {
    val base = Instant.now().plus(1, ChronoUnit.DAYS)
    val created = (0 until 25).map { recruit(deadline = base.plus(it.toLong(), ChronoUnit.HOURS)) }

    val first = search()
    val second = search(SearchRecruitmentsInput(after = SearchCursor.decode(first.next!!.encode())))

    assertEquals(created.take(20), first.items.map { it.id })
    assertEquals(created.drop(20), second.items.map { it.id })
    assertNull(second.next)
  }

  @Test
  fun 楽器ごとの募集人数を楽器の並び順で返す() {
    val id = recruit(instruments = mapOf(InstrumentType.GUITAR to 2, InstrumentType.VOCAL to 1))

    assertEquals(
      listOf(
        RecruitedPart(Instrument.VOCAL, approved = 0, capacity = 1),
        RecruitedPart(Instrument.GUITAR, approved = 0, capacity = 2),
      ),
      search().items.single { it.id == id }.parts,
    )
  }

  @Test
  fun 募集者の名前はプロフィールの名前で変えると一覧の名前も変わる() {
    val id = recruit()
    fun ownerName() = search().items.single { it.id == id }.ownerName

    assertEquals("募集者", ownerName())
    saveProfile(owner, "よしひろ")
    assertEquals("よしひろ", ownerName())
  }
}
