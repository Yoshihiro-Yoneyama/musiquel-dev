package msq.musiqulapi.presentation

import msq.musiqulapi.application.command.player.SignInService
import msq.musiqulapi.presentation.auth.LoginFailureHandler
import msq.musiqulapi.presentation.auth.LoginSuccessHandler
import msq.musiqulapi.presentation.auth.firebase.FirebaseAuthenticationConverter
import msq.musiqulapi.presentation.auth.firebase.FirebaseAuthenticationManager
import msq.musiqulapi.presentation.auth.firebase.FirebaseIdTokenVerifier
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.http.HttpStatus
import org.springframework.security.authentication.ReactiveAuthenticationManager
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity
import org.springframework.security.config.web.server.SecurityWebFiltersOrder
import org.springframework.security.config.web.server.ServerHttpSecurity
import org.springframework.security.web.server.SecurityWebFilterChain
import org.springframework.security.web.server.authentication.AuthenticationWebFilter
import org.springframework.security.web.server.authentication.HttpStatusServerEntryPoint
import org.springframework.security.web.server.authentication.logout.HttpStatusReturningServerLogoutSuccessHandler
import org.springframework.security.web.server.authentication.logout.WebSessionServerLogoutHandler
import org.springframework.security.web.server.context.ServerSecurityContextRepository
import org.springframework.security.web.server.context.WebSessionServerSecurityContextRepository
import org.springframework.security.web.server.csrf.CsrfWebFilter
import org.springframework.security.web.server.csrf.ServerCsrfTokenRepository
import org.springframework.security.web.server.csrf.WebSessionServerCsrfTokenRepository
import org.springframework.security.web.server.util.matcher.AndServerWebExchangeMatcher
import org.springframework.security.web.server.util.matcher.NegatedServerWebExchangeMatcher
import org.springframework.security.web.server.util.matcher.ServerWebExchangeMatchers
import tools.jackson.databind.json.JsonMapper

@Configuration
@EnableWebFluxSecurity
class SecurityConfig {

  @Bean
  fun csrfTokenRepository(): ServerCsrfTokenRepository = WebSessionServerCsrfTokenRepository()

  @Bean
  fun securityContextRepository(): ServerSecurityContextRepository =
    WebSessionServerSecurityContextRepository()

  @Bean
  fun securityWebFilterChain(
    http: ServerHttpSecurity,
    csrfTokenRepository: ServerCsrfTokenRepository,
    securityContextRepository: ServerSecurityContextRepository,
    loginSuccessHandler: LoginSuccessHandler,
    loginFailureHandler: LoginFailureHandler,
    authenticationManager: ReactiveAuthenticationManager,
    objectMapper: JsonMapper,
  ): SecurityWebFilterChain {
    val loginPath = ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, FIREBASE_LOGIN_PATH)
    val firebaseLoginFilter =
      AuthenticationWebFilter(authenticationManager).apply {
        setRequiresAuthenticationMatcher(loginPath)
        setServerAuthenticationConverter(FirebaseAuthenticationConverter(objectMapper))
        setAuthenticationSuccessHandler(loginSuccessHandler)
        setAuthenticationFailureHandler(loginFailureHandler)
      }

    return http
      .cors { }
      .csrf { csrf ->
        csrf.csrfTokenRepository(csrfTokenRepository)
        csrf.requireCsrfProtectionMatcher(
          AndServerWebExchangeMatcher(
            CsrfWebFilter.DEFAULT_CSRF_MATCHER,
            NegatedServerWebExchangeMatcher(loginPath),
          ),
        )
      }.securityContextRepository(securityContextRepository)
      .addFilterAt(firebaseLoginFilter, SecurityWebFiltersOrder.AUTHENTICATION)
      .authorizeExchange { auth ->
        auth.pathMatchers(HttpMethod.OPTIONS, "/**").permitAll()
        auth.matchers(loginPath).permitAll()
        auth.pathMatchers(HttpMethod.GET, *GET_PATHS_OPEN_WITHOUT_LOGIN).permitAll()
        auth.anyExchange().authenticated()
      }.httpBasic { it.disable() }
      .formLogin { it.disable() }
      .logout { logout ->
        logout.requiresLogout(
          ServerWebExchangeMatchers.pathMatchers(HttpMethod.POST, "/api/logout"),
        )
        logout.logoutHandler(WebSessionServerLogoutHandler())
        logout.logoutSuccessHandler(
          HttpStatusReturningServerLogoutSuccessHandler(HttpStatus.OK),
        )
      }.exceptionHandling { exceptions ->
        exceptions.authenticationEntryPoint(
          HttpStatusServerEntryPoint(HttpStatus.UNAUTHORIZED),
        )
      }.build()
  }

  // bean にしておくと、Spring Boot が使い道のない既定の利用者（user と自動で作ったパスワード）を作らない
  @Bean
  fun authenticationManager(
    firebaseIdTokenVerifier: FirebaseIdTokenVerifier,
    signInService: SignInService,
  ): ReactiveAuthenticationManager =
    FirebaseAuthenticationManager(firebaseIdTokenVerifier, signInService)

  companion object {
    const val FIREBASE_LOGIN_PATH = "/api/auth/firebase"

    /** ログインしていない人にも返す。足すときは、だれに見せてもよい項目だけを返すことを確かめる */
    private val GET_PATHS_OPEN_WITHOUT_LOGIN = arrayOf("/api/players/{playerId}")
  }
}
