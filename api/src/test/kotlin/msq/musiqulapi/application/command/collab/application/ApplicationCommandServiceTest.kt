@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.application.command.collab.application

import msq.musiqulapi.DatabaseTest
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput.InstrumentType
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandService
import msq.musiqulapi.application.command.player.RegisterProfileInput
import msq.musiqulapi.application.command.player.RegisterProfileService
import msq.musiqulapi.application.query.colab.RecruitedPart
import msq.musiqulapi.application.query.colab.application.MyApplicationStatus
import msq.musiqulapi.application.query.colab.application.MyApplicationsQueryService
import msq.musiqulapi.application.query.colab.collab_for_search.CollabForSearchProjector
import msq.musiqulapi.application.query.colab.collab_for_search.SearchRecruitmentsQueryService
import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.application.ApplyError
import msq.musiqulapi.domain.model.collab.application.CancelApplicationError
import msq.musiqulapi.domain.model.collab.application.DecideApplicationError
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentClosedEvent
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.util.Instrument
import org.jooq.DSLContext
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import java.time.Instant
import java.time.Year
import java.time.temporal.ChronoUnit
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors

class ApplicationCommandServiceTest : DatabaseTest() {
  @Autowired lateinit var sut: ApplicationCommandService

  @Autowired lateinit var recruitCommandService: RecruitCommandService

  @Autowired lateinit var registerProfileService: RegisterProfileService

  @Autowired lateinit var myApplications: MyApplicationsQueryService

  @Autowired lateinit var searchRecruitments: SearchRecruitmentsQueryService

  @Autowired lateinit var projector: CollabForSearchProjector

  @Autowired lateinit var dsl: DSLContext

  private fun newPlayerWithoutProfile(): UUID = UUID.randomUUID().also {
    dsl.execute("insert into musiqul_command.player (player_id) values (?)", it)
  }

  private fun registerProfile(player: UUID) = registerProfileService.save(
    RegisterProfileInput(
      playerId = player,
      name = "利用者",
      birthYear = Year.now().value - 25,
      birthYearPublic = true,
      instruments = listOf(Instrument.DRUM),
      introduction = "",
    ),
  )

  private fun newPlayer(): UUID = newPlayerWithoutProfile().also(::registerProfile)

  private fun recruit(owner: UUID): UUID = recruitCommandService
    .recruit(
      RecruitCommandInput(
        owner = owner,
        ownerInstruments = emptyList(),
        songTitle = "曲",
        artist = "アーティスト",
        name = "コラボ",
        genre = emptyList(),
        deadline = Instant.now().plus(7, ChronoUnit.DAYS),
        generations = emptySet(),
        requiredGenders = emptySet(),
        recruitedInstruments = mapOf(InstrumentType.DRUM to 2),
        memo = "",
      ),
    ).getOrNull()!!
    .id

  @Test
  fun 応募すると自分の応募の一覧に承認待ちで出て募集の一覧では応募済みになる() {
    val owner = newPlayer()
    val applicant = newPlayer()
    val recruitment = recruit(owner)

    val id = sut.apply(recruitment, applicant, Instrument.DRUM).getOrNull()!!

    val item = myApplications.list(applicant).single()
    assertEquals(id, item.id)
    assertEquals(MyApplicationStatus.PENDING, item.status)
    assertEquals("コラボ", item.name)
    assertEquals(Instrument.DRUM, item.instrument)
    assertEquals("利用者", item.ownerName)
    assertTrue(searchRecruitments.findOpenNow(recruitment, applicant)!!.applied)
    assertFalse(searchRecruitments.findOpenNow(recruitment, applicant)!!.mine)
    assertTrue(searchRecruitments.findOpenNow(recruitment, owner)!!.mine)
    assertEquals(owner, searchRecruitments.findOpenNow(recruitment, applicant)!!.ownerId)
  }

  @Test
  fun 同じ募集に2回は応募できず自分の募集や募集していない楽器にも応募できない() {
    val owner = newPlayer()
    val applicant = newPlayer()
    val recruitment = recruit(owner)
    sut.apply(recruitment, applicant, Instrument.DRUM)

    assertEquals(
      ApplyError.AlreadyApplied,
      sut.apply(recruitment, applicant, Instrument.DRUM).leftOrNull(),
    )
    assertEquals(
      ApplyError.OwnRecruitment,
      sut.apply(recruitment, owner, Instrument.DRUM).leftOrNull(),
    )
    assertEquals(
      ApplyError.InstrumentNotRecruited,
      sut.apply(recruitment, newPlayer(), Instrument.VIOLIN).leftOrNull(),
    )
    assertEquals(
      ApplyError.RecruitmentNotFound,
      sut.apply(UUID.randomUUID(), applicant, Instrument.DRUM).leftOrNull(),
    )
  }

  @Test
  fun プロフィールを登録するまでは応募できない() {
    val recruitment = recruit(newPlayer())
    val applicant = newPlayerWithoutProfile()

    assertEquals(
      ApplyError.ProfileRequired,
      sut.apply(recruitment, applicant, Instrument.DRUM).leftOrNull(),
    )
    assertTrue(myApplications.list(applicant).isEmpty())
    assertFalse(searchRecruitments.findOpenNow(recruitment, applicant)!!.applied)

    registerProfile(applicant)
    assertNull(sut.apply(recruitment, applicant, Instrument.DRUM).leftOrNull())
  }

  @Test
  fun 取り消すと一覧から消えてもう一度応募でき他人の応募は取り消せない() {
    val recruitment = recruit(newPlayer())
    val applicant = newPlayer()
    val id = sut.apply(recruitment, applicant, Instrument.DRUM).getOrNull()!!

    assertEquals(CancelApplicationError.NotFound, sut.cancel(id, newPlayer()).leftOrNull())
    assertNull(sut.cancel(id, applicant).leftOrNull())
    assertTrue(myApplications.list(applicant).isEmpty())
    assertFalse(searchRecruitments.findOpenNow(recruitment, applicant)!!.applied)
    assertNull(sut.apply(recruitment, applicant, Instrument.DRUM).leftOrNull())
  }

  @Test
  fun 締め切った募集の応募は終了になり応募できない() {
    val recruitment = recruit(newPlayer())
    val applicant = newPlayer()
    sut.apply(recruitment, applicant, Instrument.DRUM)
    projector.on(
      RecruitmentClosedEvent(DomainEventId(UUID.randomUUID()), RecruitmentId.from(recruitment)),
    )
    dsl.execute(
      "update musiqul_command.recruitment set status = 'CLOSE' where recruitment_id = ?",
      recruitment,
    )

    assertEquals(MyApplicationStatus.ENDED, myApplications.list(applicant).single().status)
    assertEquals(
      ApplyError.RecruitmentNotOpen,
      sut.apply(recruitment, newPlayer(), Instrument.DRUM).leftOrNull(),
    )
  }

  private fun statusOf(application: UUID): String = dsl.fetchValue(
    "select status::text from musiqul_command.application where application_id = ?",
    application,
  ) as String

  private fun recruitmentStatusOf(recruitment: UUID): String = dsl.fetchValue(
    "select status::text from musiqul_command.recruitment where recruitment_id = ?",
    recruitment,
  ) as String

  @Test
  fun 募集人数まで承認すると残りの承認待ちはお断りになり募集が締まる() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    val applicants = List(3) { newPlayer() }
    val ids = applicants.map { sut.apply(recruitment, it, Instrument.DRUM).getOrNull()!! }

    assertNull(sut.approve(ids[0], owner).leftOrNull())
    assertEquals("OPEN", recruitmentStatusOf(recruitment))
    assertNull(sut.approve(ids[1], owner).leftOrNull())

    assertEquals(listOf("APPROVED", "APPROVED", "REJECTED"), ids.map(::statusOf))
    assertEquals("CLOSE", recruitmentStatusOf(recruitment))
    assertEquals(MyApplicationStatus.APPROVED, myApplications.list(applicants[0]).single().status)
    assertEquals(MyApplicationStatus.REJECTED, myApplications.list(applicants[2]).single().status)
    assertNull(searchRecruitments.findOpenNow(recruitment, newPlayer()))
  }

  @Test
  fun 募集の一覧には楽器ごとの参加人数が出て承認待ちとお断りは数えない() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    assertEquals(
      listOf(RecruitedPart(Instrument.DRUM, approved = 0, capacity = 2)),
      searchRecruitments.findOpenNow(recruitment, owner)!!.parts,
    )
    val approved = sut.apply(recruitment, newPlayer(), Instrument.DRUM).getOrNull()!!
    val rejected = sut.apply(recruitment, newPlayer(), Instrument.DRUM).getOrNull()!!
    sut.apply(recruitment, newPlayer(), Instrument.DRUM)

    sut.approve(approved, owner)
    sut.reject(rejected, owner)

    assertEquals(
      listOf(RecruitedPart(Instrument.DRUM, approved = 1, capacity = 2)),
      searchRecruitments.findOpenNow(recruitment, owner)!!.parts,
    )
  }

  @Test
  fun 承認で埋まった楽器には応募できない() {
    val owner = newPlayer()
    val recruitment =
      recruitCommandService
        .recruit(
          RecruitCommandInput(
            owner = owner,
            ownerInstruments = emptyList(),
            songTitle = "曲",
            artist = "",
            name = "コラボ",
            genre = emptyList(),
            deadline = Instant.now().plus(7, ChronoUnit.DAYS),
            generations = emptySet(),
            requiredGenders = emptySet(),
            recruitedInstruments = mapOf(InstrumentType.DRUM to 1, InstrumentType.GUITAR to 1),
            memo = "",
          ),
        ).getOrNull()!!
        .id
    val id = sut.apply(recruitment, newPlayer(), Instrument.DRUM).getOrNull()!!
    sut.approve(id, owner)

    assertEquals(
      ApplyError.PartFilled,
      sut.apply(recruitment, newPlayer(), Instrument.DRUM).leftOrNull(),
    )
    assertNull(sut.apply(recruitment, newPlayer(), Instrument.GUITAR).leftOrNull())
    assertEquals("OPEN", recruitmentStatusOf(recruitment))
  }

  @Test
  fun 承認とお断りは募集した本人の承認待ちの応募にだけできる() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    val applicant = newPlayer()
    val id = sut.apply(recruitment, applicant, Instrument.DRUM).getOrNull()!!

    assertEquals(DecideApplicationError.NotOwner, sut.approve(id, applicant).leftOrNull())
    assertEquals(DecideApplicationError.NotFound, sut.reject(UUID.randomUUID(), owner).leftOrNull())
    assertNull(sut.reject(id, owner).leftOrNull())
    assertEquals(MyApplicationStatus.REJECTED, myApplications.list(applicant).single().status)
    assertEquals(DecideApplicationError.NotPending, sut.approve(id, owner).leftOrNull())
    assertEquals(CancelApplicationError.NotPending, sut.cancel(id, applicant).leftOrNull())
  }

  @Test
  fun 同時に承認しても募集人数を超えない() {
    val owner = newPlayer()
    val recruitment = recruit(owner)
    val ids = List(6) { sut.apply(recruitment, newPlayer(), Instrument.DRUM).getOrNull()!! }
    val start = CountDownLatch(1)
    val pool = Executors.newFixedThreadPool(ids.size)

    val results =
      ids
        .map { id ->
          pool.submit<Boolean> {
            start.await()
            sut.approve(id, owner).isRight()
          }
        }.also { start.countDown() }
        .map { it.get() }
    pool.shutdown()

    assertEquals(2, results.count { it })
    assertEquals(2, ids.map(::statusOf).count { it == "APPROVED" })
    assertEquals(4, ids.map(::statusOf).count { it == "REJECTED" })
    assertEquals("CLOSE", recruitmentStatusOf(recruitment))
  }
}
