package msq.musiqulapi.presentation.command.collab.recruit.create

import msq.musiqulapi.presentation.auth.playerId
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandInput
import msq.musiqulapi.application.command.collab.recruit.RecruitCommandService
import msq.musiqulapi.domain.model.collab.recruitment.RecruitError
import msq.musiqulapi.presentation.command.collab.application.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import tools.jackson.core.JsonParser
import tools.jackson.core.JsonToken
import tools.jackson.databind.DeserializationContext
import tools.jackson.databind.ValueDeserializer
import tools.jackson.databind.annotation.JsonDeserialize
import java.security.Principal
import java.time.Instant
import java.util.*

@RestController
class CreateRecruitmentController(val recruitmentCommandService: RecruitCommandService) {
  @PostMapping("/api/recruitments")
  fun create(
    @RequestBody request: CreateRecruitCommandRequest,
    principal: Principal,
  ): ResponseEntity<Any> {
    // 募集のオーナーはクライアントの申告ではなく、ログイン中のプレイヤーとする
    val input = RecruitCommandInput(
      principal.playerId(),
      request.ownerInstruments.map { r ->
        when (r) {
          CreateRecruitCommandRequest.InstrumentType.VOCAL ->
            RecruitCommandInput.InstrumentType.VOCAL
          CreateRecruitCommandRequest.InstrumentType.GUITAR ->
            RecruitCommandInput.InstrumentType.GUITAR
          CreateRecruitCommandRequest.InstrumentType.ELECTRIC_BASE ->
            RecruitCommandInput.InstrumentType.ELECTRIC_BASE
          CreateRecruitCommandRequest.InstrumentType.DRUM ->
            RecruitCommandInput.InstrumentType.DRUM
          CreateRecruitCommandRequest.InstrumentType.KEY_BOARD ->
            RecruitCommandInput.InstrumentType.KEY_BOARD
          CreateRecruitCommandRequest.InstrumentType.PIANO ->
            RecruitCommandInput.InstrumentType.PIANO
          CreateRecruitCommandRequest.InstrumentType.VIOLIN ->
            RecruitCommandInput.InstrumentType.VIOLIN
          CreateRecruitCommandRequest.InstrumentType.OTHER ->
            RecruitCommandInput.InstrumentType.OTHER
        }
      },
      request.songTitle,
      request.artist,
      request.name,
      request.genres.map { r ->
        when (r) {
          CreateRecruitCommandRequest.MusicGenreType.ROCK -> RecruitCommandInput.MusicGenreType.ROCK
          CreateRecruitCommandRequest.MusicGenreType.J_POP -> RecruitCommandInput.MusicGenreType.J_POP
          CreateRecruitCommandRequest.MusicGenreType.ANIME -> RecruitCommandInput.MusicGenreType.ANIME
          CreateRecruitCommandRequest.MusicGenreType.JAZZ -> RecruitCommandInput.MusicGenreType.JAZZ
          CreateRecruitCommandRequest.MusicGenreType.CLASSIC -> RecruitCommandInput.MusicGenreType.CLASSIC
          CreateRecruitCommandRequest.MusicGenreType.METAL -> RecruitCommandInput.MusicGenreType.METAL
          CreateRecruitCommandRequest.MusicGenreType.OTHER -> RecruitCommandInput.MusicGenreType.OTHER
        }
      },
      request.deadline,
      request.requiredGenerations.map { r ->
        when (r) {
          CreateRecruitCommandRequest.RequiredGenerationType.TEEN ->
            RecruitCommandInput.GenerationType.TEEN
          CreateRecruitCommandRequest.RequiredGenerationType.TWENTIES -> RecruitCommandInput.GenerationType.TWENTIES
          CreateRecruitCommandRequest.RequiredGenerationType.THIRTIES -> RecruitCommandInput.GenerationType.THIRTIES
          CreateRecruitCommandRequest.RequiredGenerationType.FORTIES -> RecruitCommandInput.GenerationType.FORTIES
          CreateRecruitCommandRequest.RequiredGenerationType.FIFTIES -> RecruitCommandInput.GenerationType.FIFTIES
          CreateRecruitCommandRequest.RequiredGenerationType.MORE_THAN_SIXTIES -> RecruitCommandInput.GenerationType.MORE_THAN_SIXTIES
        }
      }.toSet(),
      request.requiredGenders.map { r ->
        when (r) {
          CreateRecruitCommandRequest.RequiredGenderType.MALE_ONLY -> RecruitCommandInput.RequiredGenderType.MALE_ONLY
          CreateRecruitCommandRequest.RequiredGenderType.FEMALE_ONLY -> RecruitCommandInput.RequiredGenderType.FEMALE_ONLY
          CreateRecruitCommandRequest.RequiredGenderType.OTHER -> RecruitCommandInput.RequiredGenderType.OTHER
        }
      }.toSet(),
      request.recruitedInstruments.entries.associate { e ->
        val instrumentType = when (e.key) {
          CreateRecruitCommandRequest.InstrumentType.VOCAL -> RecruitCommandInput.InstrumentType.VOCAL
          CreateRecruitCommandRequest.InstrumentType.GUITAR -> RecruitCommandInput.InstrumentType.GUITAR
          CreateRecruitCommandRequest.InstrumentType.ELECTRIC_BASE ->
            RecruitCommandInput.InstrumentType.ELECTRIC_BASE
          CreateRecruitCommandRequest.InstrumentType.DRUM -> RecruitCommandInput.InstrumentType.DRUM
          CreateRecruitCommandRequest.InstrumentType.KEY_BOARD -> RecruitCommandInput.InstrumentType.KEY_BOARD
          CreateRecruitCommandRequest.InstrumentType.PIANO -> RecruitCommandInput.InstrumentType.PIANO
          CreateRecruitCommandRequest.InstrumentType.VIOLIN -> RecruitCommandInput.InstrumentType.VIOLIN
          CreateRecruitCommandRequest.InstrumentType.OTHER -> RecruitCommandInput.InstrumentType.OTHER
        }
        instrumentType to e.value
      },
      request.memo,
      )
    return recruitmentCommandService.recruit(input).fold(
      { error ->
        when (error) {
          RecruitError.ProfileRequired ->
            ResponseEntity.status(HttpStatus.FORBIDDEN).body(ErrorResponse("PROFILE_REQUIRED"))
          RecruitError.DeadlinePassed ->
            ResponseEntity.badRequest().body(ErrorResponse("DEADLINE_PASSED"))
          RecruitError.InvalidName, RecruitError.InvalidRecruitedInstruments ->
            ResponseEntity.badRequest().body(ErrorResponse("INVALID_RECRUITMENT"))
        }
      },
      { output -> ResponseEntity.ok(CreateRecruitmentResponse(output.id)) },
    )
  }
}

data class CreateRecruitCommandRequest(
  val ownerInstruments: List<InstrumentType>,
  val songTitle: String,
  val artist: String,
  val name: String,
  val genres: List<MusicGenreType>,
  val deadline: Instant,
  val requiredGenerations: Set<RequiredGenerationType>,
  val requiredGenders: Set<RequiredGenderType>,
  @JsonDeserialize(using = RecruitedInstrumentsDeserializer::class)
  val recruitedInstruments: Map<InstrumentType, Short>,
  val memo: String,
) {
  enum class MusicGenreType {
    ROCK,
    J_POP,
    ANIME,
    JAZZ,
    CLASSIC,
    METAL,
    OTHER,
  }

  enum class InstrumentType {
    VOCAL,
    GUITAR,
    ELECTRIC_BASE,
    DRUM,
    KEY_BOARD,
    PIANO,
    VIOLIN,
    OTHER,
  }

  enum class RequiredGenerationType {
    TEEN,
    TWENTIES,
    THIRTIES,
    FORTIES,
    FIFTIES,
    MORE_THAN_SIXTIES,
  }

  enum class RequiredGenderType {
    MALE_ONLY,
    FEMALE_ONLY,
    OTHER,
  }
}

/**
 * 画面は楽器ごとに整数の人数を 1 つ送る。Jackson の既定は小数を切り捨て、文字列を数として読み、
 * 重複した楽器を後の値で上書きするので、それらを断る
 */
class RecruitedInstrumentsDeserializer :
  ValueDeserializer<Map<CreateRecruitCommandRequest.InstrumentType, Short>>() {
  override fun deserialize(
    p: JsonParser,
    ctxt: DeserializationContext,
  ): Map<CreateRecruitCommandRequest.InstrumentType, Short> {
    if (!p.isExpectedStartObjectToken) {
      return ctxt.reportInputMismatch(this, "recruitedInstruments must be an object")
    }
    val counts = mutableMapOf<CreateRecruitCommandRequest.InstrumentType, Short>()
    while (p.nextToken() == JsonToken.PROPERTY_NAME) {
      val name = p.currentName()
      val instrument =
        CreateRecruitCommandRequest.InstrumentType.entries.find { it.name == name }
          ?: return ctxt.reportInputMismatch(this, "unknown instrument: %s", name)
      if (p.nextToken() != JsonToken.VALUE_NUMBER_INT) {
        return ctxt.reportInputMismatch(this, "count of %s must be an integer", name)
      }
      if (counts.put(instrument, p.shortValue) != null) {
        return ctxt.reportInputMismatch(this, "duplicate instrument: %s", name)
      }
    }
    return counts
  }
}

data class CreateRecruitmentResponse(val id: UUID)
