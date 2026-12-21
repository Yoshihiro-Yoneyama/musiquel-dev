@file:Suppress("ktlint:standard:function-naming")

package msq.musiqulapi.presentation.collab

import com.nimbusds.jwt.JWTClaimsSet
import com.nimbusds.jwt.PlainJWT
import msq.musiqulapi.DatabaseTest
import org.jooq.DSLContext
import org.jooq.impl.DSL.field
import org.jooq.impl.DSL.table
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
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
class CreateRecruitmentRequestTest : DatabaseTest() {
  @Autowired lateinit var client: WebTestClient

  @Autowired lateinit var dsl: DSLContext

  @Value("\${musiqul.firebase.project-id}")
  lateinit var projectId: String

  private lateinit var session: Session
  private lateinit var playerId: UUID

  private data class Session(val cookie: String, val csrfHeader: String, val csrfToken: String)

  @BeforeEach
  fun loginWithProfile() {
    val idToken =
      PlainJWT(
        JWTClaimsSet
          .Builder()
          .issuer("https://securetoken.google.com/$projectId")
          .audience(projectId)
          .subject(UUID.randomUUID().toString())
          .issueTime(Date.from(Instant.now()))
          .expirationTime(Date.from(Instant.now().plusSeconds(3600)))
          .build(),
      ).serialize()
    val login =
      client
        .post()
        .uri("/api/auth/firebase")
        .contentType(MediaType.APPLICATION_JSON)
        .bodyValue(mapOf("idToken" to idToken))
        .exchange()
        .expectBody(Map::class.java)
        .returnResult()
    val body = login.responseBody!!
    session =
      Session(
        login.responseCookies.getFirst("SESSION")!!.value,
        body["headerName"] as String,
        body["token"] as String,
      )
    client
      .put()
      .uri("/api/me/profile")
      .cookie("SESSION", session.cookie)
      .header(session.csrfHeader, session.csrfToken)
      .contentType(MediaType.APPLICATION_JSON)
      .bodyValue(
        mapOf(
          "name" to "募集者",
          "birthYear" to 1995,
          "birthYearPublic" to true,
          "instruments" to listOf("DRUM"),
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
    playerId = UUID.fromString(me["playerId"] as String)
  }

  private fun post(
    recruitedInstruments: String = """{"DRUM":1}""",
    name: String = "\"コラボ\"",
    songTitle: String = "\"曲\"",
  ): WebTestClient.ResponseSpec = client
    .post()
    .uri("/api/recruitments")
    .cookie("SESSION", session.cookie)
    .header(session.csrfHeader, session.csrfToken)
    .contentType(MediaType.APPLICATION_JSON)
    .bodyValue(
      """
      {"ownerInstruments":[],"songTitle":$songTitle,"artist":"","name":$name,"genres":[],
       "deadline":"${Instant.now().plusSeconds(
        3600,
      )}","requiredGenerations":[],"requiredGenders":[],
       "recruitedInstruments":$recruitedInstruments,"memo":""}
      """.trimIndent(),
    ).exchange()

  private fun savedRecruitments() = dsl
    .select(field("name"), field("song_title"))
    .from(table("musiqul_command.recruitment"))
    .where(field("owner_id").eq(playerId))
    .fetch()
    .map { it.get(0, String::class.java) to it.get(1, String::class.java) }

  @Test
  fun 人数が整数でないか同じ楽器が重なると400で何も保存されない() {
    for (counts in listOf(
      """{"DRUM":1.9}""",
      """{"DRUM":1.0}""",
      """{"DRUM":"5"}""",
      """{"DRUM":1,"DRUM":2}""",
    )) {
      post(recruitedInstruments = counts).expectStatus().isBadRequest
    }
    post(recruitedInstruments = """{"DRUM":70000}""").expectStatus().isBadRequest

    assertEquals(emptyList<Pair<String, String>>(), savedRecruitments())
  }

  @Test
  fun 整数の人数なら作れる() {
    post(recruitedInstruments = """{"DRUM":2,"VOCAL":99}""").expectStatus().isOk

    assertEquals(1, savedRecruitments().size)
  }

  @Test
  fun 前後の空白を除いて保存し文字数も除いたあとで数える() {
    val songTitle = "a".repeat(500)
    post(name = "\" \\ufeffコラボ\\u3000\"", songTitle = "\" $songTitle\\n\"").expectStatus().isOk

    assertEquals(listOf("コラボ" to songTitle), savedRecruitments())
  }
}
