@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.domain.model.collab.application

import msq.musiqulapi.domain.DomainEventId
import msq.musiqulapi.domain.model.collab.recruitment.Artist
import msq.musiqulapi.domain.model.collab.recruitment.DeadLine
import msq.musiqulapi.domain.model.collab.recruitment.Memo
import msq.musiqulapi.domain.model.collab.recruitment.Recruitment
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentId
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentName
import msq.musiqulapi.domain.model.collab.recruitment.RecruitmentStatus
import msq.musiqulapi.domain.model.collab.recruitment.RequiredInstrumentsAndCounts
import msq.musiqulapi.domain.model.collab.recruitment.SongTitle
import msq.musiqulapi.domain.model.player.PlayerId
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.lib.IdFactory
import msq.musiqulapi.lib.NonEmptyMap
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class ApplicationTest {
  private val now = Instant.parse("2026-12-05T00:00:00Z")
  private val owner = PlayerId.from(UUID.randomUUID())
  private val applicant = PlayerId.from(UUID.randomUUID())
  private val eventIds =
    object : IdFactory<DomainEventId> {
      override fun generate() = DomainEventId(UUID.randomUUID())
    }
  private val ids =
    object : IdFactory<ApplicationId> {
      override fun generate() = ApplicationId.from(UUID.randomUUID())
    }

  private val recruitmentId = RecruitmentId.from(UUID.randomUUID())

  private fun recruitment(
    status: RecruitmentStatus = RecruitmentStatus.OPEN,
    deadline: Instant = now.plus(7, ChronoUnit.DAYS),
  ) = Recruitment.reconstruct(
    id = recruitmentId,
    owner = owner,
    ownerInstruments = emptyList(),
    songTitle = SongTitle("曲"),
    artist = Artist(""),
    name = RecruitmentName.reconstruct("コラボ"),
    genres = emptyList(),
    deadline = DeadLine(deadline),
    requiredGenerations = emptySet(),
    requiredGenders = emptySet(),
    recruitedInstruments =
    RequiredInstrumentsAndCounts.reconstruct(
      NonEmptyMap(
        mapOf(Instrument.DRUM to 1),
      ),
    ),
    memo = Memo(""),
    recruitmentStatus = status,
    deleted = false,
  )

  private fun apply(
    recruitment: Recruitment = recruitment(),
    by: PlayerId = applicant,
    instrument: Instrument = Instrument.DRUM,
    approvedInPart: Int = 0,
  ) = Application.apply(eventIds, ids, recruitment, by, instrument, approvedInPart, now)

  @Test
  fun 募集中で締め切り前の募集に募集している楽器で応募すると承認待ちになる() {
    val application = apply().getOrNull()!!
    assertEquals(ApplicationStatus.PENDING, application.status)
    assertTrue(application.occurredEvents.single() is ApplicationSubmittedEvent)
  }

  @Test
  fun 締め切った募集や締め切りが過ぎた募集には応募できない() {
    assertEquals(
      ApplyError.RecruitmentNotOpen,
      apply(recruitment(status = RecruitmentStatus.CLOSE)).leftOrNull(),
    )
    assertEquals(ApplyError.RecruitmentNotOpen, apply(recruitment(deadline = now)).leftOrNull())
  }

  @Test
  fun 自分の募集と募集していない楽器には応募できない() {
    assertEquals(ApplyError.OwnRecruitment, apply(by = owner).leftOrNull())
    assertEquals(
      ApplyError.InstrumentNotRecruited,
      apply(instrument = Instrument.VIOLIN).leftOrNull(),
    )
  }

  @Test
  fun 取り消せるのは応募した本人の承認待ちの応募だけ() {
    val application = apply().getOrNull()!!
    assertEquals(CancelApplicationError.NotFound, application.cancel(eventIds, owner).leftOrNull())

    val approved =
      Application.reconstruct(
        application.id,
        application.recruitmentId,
        applicant,
        Instrument.DRUM,
        ApplicationStatus.APPROVED,
        now,
      )
    assertEquals(
      CancelApplicationError.NotPending,
      approved.cancel(eventIds, applicant).leftOrNull(),
    )

    val cancelled = application.cancel(eventIds, applicant).getOrNull()!!
    assertEquals(ApplicationStatus.CANCELLED, cancelled.status)
    assertTrue(cancelled.occurredEvents.single() is ApplicationCancelledEvent)
  }

  @Test
  fun 承認で埋まった楽器には応募できない() {
    assertEquals(ApplyError.PartFilled, apply(approvedInPart = 1).leftOrNull())
  }

  @Test
  fun 募集した本人が承認待ちの応募を承認すると参加中になる() {
    val application = apply().getOrNull()!!

    val approved = application.approve(eventIds, recruitment(), 0, owner).getOrNull()!!

    assertEquals(ApplicationStatus.APPROVED, approved.status)
    assertTrue(approved.occurredEvents.single() is ApplicationApprovedEvent)
  }

  @Test
  fun 埋まった楽器の応募は承認できずお断りはできる() {
    val application = apply().getOrNull()!!

    assertEquals(
      DecideApplicationError.PartFilled,
      application.approve(eventIds, recruitment(), 1, owner).leftOrNull(),
    )
    val rejected = application.reject(eventIds, recruitment(), owner).getOrNull()!!
    assertEquals(ApplicationStatus.REJECTED, rejected.status)
    assertTrue(rejected.occurredEvents.single() is ApplicationRejectedEvent)
  }

  @Test
  fun 承認とお断りは募集した本人が締められていない募集の承認待ちの応募にだけできる() {
    val application = apply().getOrNull()!!
    assertEquals(
      DecideApplicationError.NotOwner,
      application.approve(eventIds, recruitment(), 0, applicant).leftOrNull(),
    )
    assertEquals(
      DecideApplicationError.RecruitmentClosed,
      application
        .reject(
          eventIds,
          recruitment(status = RecruitmentStatus.CLOSE),
          owner,
        ).leftOrNull(),
    )
    val rejected = application.reject(eventIds, recruitment(), owner).getOrNull()!!
    assertEquals(
      DecideApplicationError.NotPending,
      rejected.approve(eventIds, recruitment(), 0, owner).leftOrNull(),
    )
  }

  @Test
  fun 締め切り日を過ぎても締められていなければ承認できる() {
    val application = apply().getOrNull()!!
    val pastDeadline = recruitment(deadline = now.minus(1, ChronoUnit.DAYS))

    assertEquals(
      ApplicationStatus.APPROVED,
      application.approve(eventIds, pastDeadline, 0, owner).getOrNull()!!.status,
    )
  }
}
