package msq.musiqulapi.presentation.query.collab.my_recruitment

import msq.musiqulapi.application.query.colab.my_recruitment.MyRecruitment
import msq.musiqulapi.application.query.colab.my_recruitment.MyRecruitmentsQueryService
import msq.musiqulapi.application.query.colab.my_recruitment.RecruitmentApplicants
import msq.musiqulapi.presentation.auth.playerId
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import java.security.Principal
import java.util.UUID

@RestController
class MyRecruitmentsController(private val queryService: MyRecruitmentsQueryService) {
  @GetMapping("/api/me/recruitments")
  fun list(principal: Principal): MyRecruitmentsResponse =
    MyRecruitmentsResponse(queryService.list(principal.playerId()))

  @GetMapping("/api/recruitments/{recruitmentId}/applications")
  fun applicants(
    @PathVariable recruitmentId: UUID,
    principal: Principal,
  ): ResponseEntity<RecruitmentApplicants> =
    queryService.findApplicants(recruitmentId, principal.playerId())?.let {
      ResponseEntity.ok(it)
    } ?: ResponseEntity.notFound().build()
}

data class MyRecruitmentsResponse(val items: List<MyRecruitment>)
