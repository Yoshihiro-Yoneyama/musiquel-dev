package msq.musiqulapi.presentation.command.collab.application

import arrow.core.Either
import msq.musiqulapi.application.command.collab.application.ApplicationCommandService
import msq.musiqulapi.domain.model.collab.application.ApplyError
import msq.musiqulapi.domain.model.collab.application.CancelApplicationError
import msq.musiqulapi.domain.model.collab.application.DecideApplicationError
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.presentation.auth.playerId
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
class ApplicationController(private val service: ApplicationCommandService) {
  @PostMapping("/api/recruitments/{recruitmentId}/applications")
  fun apply(
    @PathVariable recruitmentId: UUID,
    @RequestBody request: ApplyRequest,
    principal: Principal,
  ): ResponseEntity<Any> = service
    .apply(recruitmentId, principal.playerId(), request.instrument)
    .fold(
      { error ->
        val (status, code) =
          when (error) {
            ApplyError.ProfileRequired -> HttpStatus.FORBIDDEN to "PROFILE_REQUIRED"

            ApplyError.RecruitmentNotFound -> HttpStatus.NOT_FOUND to "RECRUITMENT_NOT_FOUND"

            ApplyError.RecruitmentNotOpen -> HttpStatus.CONFLICT to "RECRUITMENT_NOT_OPEN"

            ApplyError.OwnRecruitment -> HttpStatus.FORBIDDEN to "OWN_RECRUITMENT"

            ApplyError.InstrumentNotRecruited ->
              HttpStatus.BAD_REQUEST to
                "INSTRUMENT_NOT_RECRUITED"

            ApplyError.PartFilled -> HttpStatus.CONFLICT to "PART_FILLED"

            ApplyError.AlreadyApplied -> HttpStatus.CONFLICT to "ALREADY_APPLIED"
          }
        ResponseEntity.status(status).body(ErrorResponse(code))
      },
      { id -> ResponseEntity.status(HttpStatus.CREATED).body(ApplyResponse(id)) },
    )

  @DeleteMapping("/api/applications/{applicationId}")
  fun cancel(@PathVariable applicationId: UUID, principal: Principal): ResponseEntity<Any> = service
    .cancel(applicationId, principal.playerId())
    .fold(
      { error ->
        when (error) {
          CancelApplicationError.NotFound -> ResponseEntity.notFound().build()

          CancelApplicationError.NotPending ->
            ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse("NOT_PENDING"))
        }
      },
      { ResponseEntity.noContent().build() },
    )

  @PostMapping("/api/applications/{applicationId}/approval")
  fun approve(@PathVariable applicationId: UUID, principal: Principal): ResponseEntity<Any> =
    service.approve(applicationId, principal.playerId()).toResponse()

  @PostMapping("/api/applications/{applicationId}/rejection")
  fun reject(@PathVariable applicationId: UUID, principal: Principal): ResponseEntity<Any> =
    service.reject(applicationId, principal.playerId()).toResponse()

  private fun Either<DecideApplicationError, Unit>.toResponse(): ResponseEntity<Any> = fold(
    { error ->
      val code =
        when (error) {
          DecideApplicationError.NotFound,
          DecideApplicationError.NotOwner,
          -> return@fold ResponseEntity.notFound().build()

          DecideApplicationError.NotPending -> "NOT_PENDING"

          DecideApplicationError.RecruitmentClosed -> "RECRUITMENT_CLOSED"

          DecideApplicationError.PartFilled -> "PART_FILLED"
        }
      ResponseEntity.status(HttpStatus.CONFLICT).body(ErrorResponse(code))
    },
    { ResponseEntity.noContent().build() },
  )
}

data class ApplyRequest(val instrument: Instrument)

data class ApplyResponse(val id: UUID)

data class ErrorResponse(val error: String)
