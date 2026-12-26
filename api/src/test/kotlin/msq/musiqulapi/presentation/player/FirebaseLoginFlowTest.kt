@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.presentation.player

import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.PlainJWT
import msq.musiqulapi.DatabaseTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.time.Instant
import java.util.Date
import java.util.UUID

@AutoConfigureWebTestClient
class FirebaseLoginFlowTest : DatabaseTest() {
  @Autowired lateinit var client: WebTestClient

  @Value("\${musiqul.firebase.project-id}")
  lateinit var projectId: String

  private fun emulatorIdToken(uid: String = UUID.randomUUID().toString()): String = PlainJWT(
    JWTClaimsSet
      .Builder()
      .issuer("https://securetoken.google.com/$projectId")
      .audience(projectId)
      .subject(uid)
      .issueTime(Date.from(Instant.now()))
      .expirationTime(Date.from(Instant.now().plusSeconds(3600)))
      .build(),
  ).serialize()

  private data class Session(val cookie: String, val csrfHeader: String, val csrfToken: String)

  private fun login(idToken: String = emulatorIdToken()): Session {
    val result =
      client
        .post()
        .uri("/api/auth/firebase")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(mapOf("idToken" to idToken))
        .exchange()
        .expectStatus()
        .isOk
        .expectBody(Map::class.java)
        .returnResult()
    val cookie = result.responseCookies.getFirst("SESSION")!!.value
    val body = result.responseBody!!
    return Session(cookie, body["headerName"] as String, body["token"] as String)
  }

  @Test
  fun ログインしてプロフィールを登録すると自分の情報に出る() {
    val session = login()

    client
      .get()
      .uri("/api/me")
      .cookie("SESSION", session.cookie)
      .exchange()
      .expectStatus()
      .isOk
      .expectBody()
      .jsonPath("$.playerId")
      .exists()
      .jsonPath("$.profile")
      .doesNotExist()

    client
      .put()
      .uri("/api/me/profile")
      .cookie("SESSION", session.cookie)
      .header(session.csrfHeader, session.csrfToken)
      .contentType(MediaType.APPLICATION_JSON)
      .bodyValue(
        mapOf(
          "name" to "よしひろ",
          "birthYear" to 1995,
          "birthYearPublic" to true,
          "instruments" to listOf("DRUM", "GUITAR"),
          "introduction" to "よろしく",
        ),
      ).exchange()
      .expectStatus()
      .isNoContent

    client
      .get()
      .uri("/api/me")
      .cookie("SESSION", session.cookie)
      .exchange()
      .expectStatus()
      .isOk
      .expectBody()
      .jsonPath("$.profile.name")
      .isEqualTo("よしひろ")
      .jsonPath("$.profile.instruments[0]")
      .isEqualTo("GUITAR")
  }

  @Test
  fun 正しくないIDトークンやログインなしでは401になる() {
    client
      .post()
      .uri("/api/auth/firebase")
      .contentType(MediaType.APPLICATION_JSON)
      .bodyValue(mapOf("idToken" to "not-a-token"))
      .exchange()
      .expectStatus()
      .isUnauthorized
    client
      .get()
      .uri("/api/me")
      .exchange()
      .expectStatus()
      .isUnauthorized
  }

  @Test
  fun 公開プロフィールはログインなしでも見られ世代はログインした人にだけ返す() {
    val session = login()
    client
      .put()
      .uri("/api/me/profile")
      .cookie("SESSION", session.cookie)
      .header(session.csrfHeader, session.csrfToken)
      .contentType(MediaType.APPLICATION_JSON)
      .bodyValue(
        mapOf(
          "name" to "よしひろ",
          "birthYear" to 1995,
          "birthYearPublic" to true,
          "instruments" to listOf("DRUM"),
          "introduction" to "",
        ),
      ).exchange()
      .expectStatus()
      .isNoContent
    val me =
      client
        .get()
        .uri("/api/me")
        .cookie("SESSION", session.cookie)
        .exchange()
        .expectBody(Map::class.java)
        .returnResult()
        .responseBody!!
    val path = "/api/players/${me["playerId"]}"

    client
      .get()
      .uri(path)
      .exchange()
      .expectStatus()
      .isOk
      .expectBody()
      .jsonPath("$.name")
      .isEqualTo("よしひろ")
      .jsonPath("$.generation")
      .isEmpty
    client
      .get()
      .uri(path)
      .cookie("SESSION", session.cookie)
      .exchange()
      .expectStatus()
      .isOk
      .expectBody()
      .jsonPath("$.generation")
      .isNotEmpty
  }

  @Test
  fun 公開プロフィールのほかはログインなしでは401のまま() {
    val id = UUID.randomUUID()
    listOf(
      "/api/recruitments",
      "/api/recruitments/$id",
      "/api/recruitments/$id/applications",
      "/api/me/applications",
      "/api/me/recruitments",
      "/api/players",
      "/api/players/$id/anything",
    ).forEach { path ->
      client
        .get()
        .uri(path)
        .exchange()
        .expectStatus()
        .isUnauthorized
    }
  }

  @Test
  fun 楽器を選ばないプロフィールは400になる() {
    val session = login()
    client
      .put()
      .uri("/api/me/profile")
      .cookie("SESSION", session.cookie)
      .header(session.csrfHeader, session.csrfToken)
      .contentType(MediaType.APPLICATION_JSON)
      .bodyValue(
        mapOf(
          "name" to "よしひろ",
          "birthYear" to 1995,
          "birthYearPublic" to false,
          "instruments" to emptyList<String>(),
        ),
      ).exchange()
      .expectStatus()
      .isBadRequest
  }
}
