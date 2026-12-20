package msq.musiqulapi.presentation.query.collab.recruitment

import msq.musiqulapi.application.query.colab.RecruitedPart
import msq.musiqulapi.application.query.colab.collab_for_search.RecruitmentSummary
import msq.musiqulapi.application.query.colab.collab_for_search.SearchCursor
import msq.musiqulapi.application.query.colab.collab_for_search.SearchRecruitmentsInput
import msq.musiqulapi.application.query.colab.collab_for_search.SearchRecruitmentsQueryService
import msq.musiqulapi.domain.model.util.Gender
import msq.musiqulapi.domain.model.util.Generation
import msq.musiqulapi.domain.model.util.Instrument
import msq.musiqulapi.domain.model.util.MusicGenre
import msq.musiqulapi.presentation.auth.playerId
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.time.Instant
import java.util.UUID

@RestController
class SearchRecruitmentsController(val queryService: SearchRecruitmentsQueryService) {
  @GetMapping("/api/recruitments")
  fun search(
    @RequestParam keyword: String?,
    @RequestParam(defaultValue = "") genres: List<String>,
    @RequestParam(defaultValue = "") instruments: List<String>,
    @RequestParam(defaultValue = "") generations: List<String>,
    @RequestParam(defaultValue = "") genders: List<String>,
    @RequestParam cursor: String?,
    principal: Principal,
  ): SearchRecruitmentsResponse {
    val output =
      queryService.search(
        SearchRecruitmentsInput(
          keyword = keyword,
          genres = genres.filter(String::isNotEmpty).map(MusicGenre::valueOf).toSet(),
          instruments = instruments.filter(String::isNotEmpty).map(Instrument::valueOf).toSet(),
          generations = generations.filter(String::isNotEmpty).map(Generation::valueOf).toSet(),
          genders = genders.filter(String::isNotEmpty).map(Gender::valueOf).toSet(),
          after = cursor?.let(SearchCursor::decode),
          viewer = principal.playerId(),
        ),
      )
    return SearchRecruitmentsResponse(
      output.items.map(SearchRecruitmentsResponse.Item::from),
      output.next?.encode(),
    )
  }

  @GetMapping("/api/recruitments/{id}")
  fun find(
    @PathVariable id: UUID,
    principal: Principal,
  ): ResponseEntity<SearchRecruitmentsResponse.Item> =
    queryService.findOpenNow(id, principal.playerId())?.let {
      ResponseEntity.ok(SearchRecruitmentsResponse.Item.from(it))
    }
      ?: ResponseEntity.notFound().build()
}

data class SearchRecruitmentsResponse(val items: List<Item>, val nextCursor: String?) {
  data class Item(
    val id: UUID,
    val ownerId: UUID,
    val ownerName: String?,
    val name: String,
    val songTitle: String,
    val artist: String,
    val genres: List<MusicGenre>,
    val ownerInstruments: List<Instrument>,
    val parts: List<RecruitedPart>,
    val requiredGenerations: List<Generation>,
    val requiredGenders: List<Gender>,
    val deadline: Instant,
    val memo: String,
    val mine: Boolean,
    val applied: Boolean,
  ) {
    companion object {
      fun from(summary: RecruitmentSummary) = Item(
        id = summary.id,
        ownerId = summary.ownerId,
        ownerName = summary.ownerName,
        name = summary.name,
        songTitle = summary.songTitle,
        artist = summary.artist,
        genres = summary.genres,
        ownerInstruments = summary.ownerInstruments,
        parts = summary.parts,
        requiredGenerations = summary.requiredGenerations,
        requiredGenders = summary.requiredGenders,
        deadline = summary.deadline,
        memo = summary.memo,
        mine = summary.mine,
        applied = summary.applied,
      )
    }
  }
}
