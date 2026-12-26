package msq.musiqulapi.presentation.query.player

import msq.musiqulapi.application.query.player.PublicProfile
import msq.musiqulapi.application.query.player.PublicProfileQueryService
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
class PublicProfileController(private val queryService: PublicProfileQueryService) {
  @GetMapping("/api/players/{playerId}")
  fun find(@PathVariable playerId: UUID, principal: Principal?): ResponseEntity<PublicProfile> {
    val profile = queryService.find(playerId) ?: return ResponseEntity.notFound().build()
    return ResponseEntity.ok(if (principal == null) profile.copy(generation = null) else profile)
  }
}
