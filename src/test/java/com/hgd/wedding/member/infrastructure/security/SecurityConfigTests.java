package com.hgd.wedding.member.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.request;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.api.LoginMember;
import com.hgd.wedding.member.application.EmailLoginService;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.infrastructure.MemberRefreshTokenRepository;
import com.hgd.wedding.member.infrastructure.MemberRepository;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import tools.jackson.databind.json.JsonMapper;

/** 주소별 권한(기능정의서 No.54), 토큰 검사, CORS가 정한 대로 동작하는지 확인한다. */
@Import({TestcontainersConfiguration.class, SecurityConfigTests.FakeController.class})
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureMockMvc
class SecurityConfigTests {

	private static final String EMAIL = "security@example.com";
	private static final String PASSWORD = "Passw0rd!";
	private static final String ALLOWED_ORIGIN = "http://localhost:3000";

	@LocalServerPort
	private int port;

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccessTokenProvider accessTokenProvider;

	@Autowired
	private JwtEncoder jwtEncoder;

	@Autowired
	private EmailLoginService emailLoginService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private MemberRefreshTokenRepository memberRefreshTokenRepository;

	@AfterEach
	void deleteAll() {
		memberRefreshTokenRepository.deleteAll();
		memberRepository.deleteAll();
	}

	@Test
	void 판매자_상품_주소는_로그인하지_않으면_401이고_구매자면_403이다() throws Exception {
		assertThat(statusOf(HttpMethod.GET, "/api/v1/products/seller", null)).isEqualTo(401);
		assertThat(statusOf(HttpMethod.GET, "/api/v1/products/seller", MemberRole.MEMBER)).isEqualTo(403);
		assertThat(statusOf(HttpMethod.GET, "/api/v1/products/seller", MemberRole.SELLER)).isNotIn(401, 403);
	}

	@Test
	void 상품_상세_주소는_로그인하지_않아도_막히지_않는다() throws Exception {
		assertThat(statusOf(HttpMethod.GET, "/api/v1/products/1", null)).isNotIn(401, 403);
	}

	/** 톰캣이 오류를 /error로 다시 보내는 과정까지 확인해야 해서 실제 HTTP 요청을 보낸다. */
	@Test
	void 적어_두지_않은_주소는_로그인하지_않으면_401이고_로그인하면_404다() throws Exception {
		assertThat(realStatusOf("/api/v1/not-registered", null)).isEqualTo(401);
		assertThat(realStatusOf("/api/v1/not-registered", MemberRole.MEMBER)).isEqualTo(404);
	}

	@Test
	void 누구나_쓰는_주소에서_난_오류는_401로_바뀌지_않는다() throws Exception {
		assertThat(realStatusOf("/api/v1/products/1", null)).isNotIn(401, 403);
	}

	@ParameterizedTest
	@CsvSource({
		"GET, /actuator/health",
		"GET, /actuator/health/readiness",
		"GET, /api/v1/members/email-availability",
		"GET, /api/v1/members/phone-availability",
		"GET, /api/v1/members/nickname-availability",
		"GET, /api/v1/terms",
		"GET, /api/v1/sellers/22/refund-policy",
		"POST, /api/v1/members",
		"POST, /api/v1/auth/login",
		"POST, /api/v1/auth/token/reissue",
		"POST, /api/v1/auth/email-verifications",
		"POST, /api/v1/auth/email-verifications/31/confirm",
		"POST, /api/v1/auth/phone-verifications",
		"POST, /api/v1/auth/phone-verifications/31/confirm",
		"POST, /api/v1/auth/email-lookups",
		"POST, /api/v1/auth/password-resets",
		"POST, /api/v1/auth/password-resets/31/confirm",
		"GET, /api/v1/products",
		"GET, /api/v1/products/filters",
		"GET, /api/v1/products/regions",
		"GET, /api/v1/products/1",
		"GET, /api/v1/products/1/reviews",
		"GET, /api/v1/products/1/reviews/similar",
		"GET, /api/v1/products/1/slots",
		"GET, /api/v1/reviews",
		"GET, /api/v1/groupbuys",
		"GET, /api/v1/groupbuys/1",
		"POST, /api/v1/settlements/payout/webhook",
		"POST, /api/v1/settlements/seller/webhook"
	})
	void 누구나_쓰는_주소는_로그인하지_않아도_막히지_않는다(String method, String path) throws Exception {
		assertThat(statusOf(HttpMethod.valueOf(method), path, null)).isNotIn(401, 403);
	}

	@ParameterizedTest
	@CsvSource({
		"POST, /api/v1/auth/logout",
		"GET, /api/v1/members/me",
		"POST, /api/v1/members/me/seller-profile",
		"GET, /api/v1/members/me/seller-profile",
		"POST, /api/v1/products",
		"POST, /api/v1/orders",
		"GET, /api/v1/reservations"
	})
	void 로그인이_필요한_주소는_구매자도_쓸_수_있다(String method, String path) throws Exception {
		HttpMethod httpMethod = HttpMethod.valueOf(method);

		assertThat(statusOf(httpMethod, path, null)).isEqualTo(401);
		assertThat(statusOf(httpMethod, path, MemberRole.MEMBER)).isNotIn(401, 403);
	}

	@ParameterizedTest
	@CsvSource({
		"GET, /api/v1/sellers/me/reservations",
		"GET, /api/v1/sellers/me/refund-policy",
		"GET, /api/v1/seller/sub-orders",
		"PATCH, /api/v1/members/me/seller-profile",
		"GET, /api/v1/products/seller",
		"GET, /api/v1/products/seller/1",
		"GET, /api/v1/reviews/seller",
		"POST, /api/v1/groupbuys",
		"POST, /api/v1/groupbuys/1/cancellations",
		"POST, /api/v1/products/1/slots",
		"PATCH, /api/v1/slots/1",
		"POST, /api/v1/reservations/1/schedule-changes",
		"POST, /api/v1/reservations/1/schedule-change-requests/2/rejections",
		"GET, /api/v1/settlements",
		"GET, /api/v1/settlements/expected",
		"GET, /api/v1/settlements/71",
		"GET, /api/v1/settlements/seller",
		"POST, /api/v1/settlements/seller"
	})
	void 판매자_주소는_판매자만_쓸_수_있다(String method, String path) throws Exception {
		HttpMethod httpMethod = HttpMethod.valueOf(method);

		assertThat(statusOf(httpMethod, path, null)).isEqualTo(401);
		assertThat(statusOf(httpMethod, path, MemberRole.MEMBER)).isEqualTo(403);
		assertThat(statusOf(httpMethod, path, MemberRole.ADMIN)).isEqualTo(403);
		assertThat(statusOf(httpMethod, path, MemberRole.SELLER)).isNotIn(401, 403);
	}

	@ParameterizedTest
	@CsvSource({
		"GET, /api/v1/admin/seller-profiles",
		"POST, /api/v1/admin/seller-profiles/1/approve",
		"GET, /admin/payments/pending",
		"POST, /api/v1/settlements/generate",
		"POST, /api/v1/settlements/71/payout"
	})
	void 관리자_주소는_관리자만_쓸_수_있다(String method, String path) throws Exception {
		HttpMethod httpMethod = HttpMethod.valueOf(method);

		assertThat(statusOf(httpMethod, path, null)).isEqualTo(401);
		assertThat(statusOf(httpMethod, path, MemberRole.MEMBER)).isEqualTo(403);
		assertThat(statusOf(httpMethod, path, MemberRole.SELLER)).isEqualTo(403);
		assertThat(statusOf(httpMethod, path, MemberRole.ADMIN)).isNotIn(401, 403);
	}

	@Test
	void 막힌_요청은_팀_실패_형식으로_응답한다() throws Exception {
		mockMvc.perform(get("/api/v1/members/me"))
			.andExpect(status().isUnauthorized())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"))
			.andExpect(jsonPath("$.error.message").value("로그인이 필요합니다."));

		mockMvc.perform(get("/api/v1/admin/members").header(HttpHeaders.AUTHORIZATION, bearer(MemberRole.MEMBER)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error.code").value("FORBIDDEN"))
			.andExpect(jsonPath("$.error.message").value("접근 권한이 없습니다."));
	}

	@Test
	void 만료된_Access_Token을_붙여도_로그인할_수_있다() throws Exception {
		saveMember();

		mockMvc.perform(post("/api/v1/auth/login")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"email": "%s", "password": "%s"}
					""".formatted(EMAIL, PASSWORD)))
			.andExpect(status().isOk());
	}

	@Test
	void 만료된_Access_Token을_붙여도_재발급할_수_있다() throws Exception {
		saveMember();
		String refreshToken = emailLoginService.login(EMAIL, PASSWORD).tokens().refreshToken();

		mockMvc.perform(post("/api/v1/auth/token/reissue")
				.header(HttpHeaders.AUTHORIZATION, "Bearer " + expiredToken())
				.contentType(MediaType.APPLICATION_JSON)
				.content("""
					{"refreshToken": "%s"}
					""".formatted(refreshToken)))
			.andExpect(status().isOk());
	}

	@Test
	void 그_밖의_주소는_만료된_토큰이_붙어_있으면_401이다() throws Exception {
		assertUnauthorized("/api/v1/members/me", expiredToken());
		assertUnauthorized("/api/v1/products/1", expiredToken());
	}

	@Test
	void 역할이나_회원_번호를_읽을_수_없는_토큰은_500이_아니라_401이다() throws Exception {
		assertUnauthorized("/api/v1/members/me", token(claims().subject("15").claim("role", "UNKNOWN")));
		assertUnauthorized("/api/v1/members/me", token(claims().subject("15")));
		assertUnauthorized("/api/v1/members/me", token(claims().subject("not-a-number").claim("role", "MEMBER")));
		assertUnauthorized("/api/v1/members/me", token(claims().claim("role", "MEMBER")));
	}

	@Test
	void 컨트롤러에서_로그인한_회원의_번호와_역할을_받는다() throws Exception {
		mockMvc.perform(get("/test/login-member").header(HttpHeaders.AUTHORIZATION, bearer(MemberRole.SELLER)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.memberId").value(15))
			.andExpect(jsonPath("$.role").value("SELLER"));
	}

	@Test
	void 컨트롤러_안쪽에서_난_권한_예외는_500이_아니라_403이다() throws Exception {
		mockMvc.perform(get("/test/access-denied").header(HttpHeaders.AUTHORIZATION, bearer(MemberRole.MEMBER)))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.error.code").value("FORBIDDEN"));
	}

	@Test
	void 허용한_화면_주소에서만_API를_부를_수_있다() throws Exception {
		mockMvc.perform(options("/api/v1/orders")
				.header(HttpHeaders.ORIGIN, ALLOWED_ORIGIN)
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS, "authorization, content-type, idempotency-key"))
			.andExpect(status().isOk())
			.andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, ALLOWED_ORIGIN));

		mockMvc.perform(options("/api/v1/orders")
				.header(HttpHeaders.ORIGIN, "http://not-allowed.example.com")
				.header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
			.andExpect(status().isForbidden())
			.andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
	}

	@Test
	void 모든_화면_주소를_허용하는_별표를_넣으면_서버가_뜨지_않는다() {
		WebApplicationContextRunner runner = new WebApplicationContextRunner()
			.withUserConfiguration(
				WebSecurityConfiguration.class,
				MemberJwtConfig.class,
				LoginMemberConverter.class,
				SecurityErrorHandler.class,
				SecurityConfig.class
			)
			.withBean(JsonMapper.class, () -> JsonMapper.builder().build())
			.withPropertyValues("spring.profiles.active=local", "member.jwt.secret=");

		runner.withPropertyValues("member.cors.allowed-origins=" + ALLOWED_ORIGIN)
			.run(context -> assertThat(context).hasNotFailed());
		runner.withPropertyValues("member.cors.allowed-origins=*")
			.run(context -> assertThat(context).getFailure().hasStackTraceContaining("member.cors.allowed-origins"));
	}

	private int statusOf(HttpMethod method, String path, MemberRole role) throws Exception {
		var request = request(method, path);
		if (role != null) {
			request.header(HttpHeaders.AUTHORIZATION, bearer(role));
		}
		return mockMvc.perform(request).andReturn().getResponse().getStatus();
	}

	private int realStatusOf(String path, MemberRole role) throws Exception {
		HttpRequest.Builder request = HttpRequest.newBuilder(URI.create("http://localhost:" + port + path));
		if (role != null) {
			request.header(HttpHeaders.AUTHORIZATION, bearer(role));
		}
		try (HttpClient client = HttpClient.newHttpClient()) {
			return client.send(request.build(), HttpResponse.BodyHandlers.discarding()).statusCode();
		}
	}

	private void assertUnauthorized(String path, String token) throws Exception {
		mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
	}

	private String bearer(MemberRole role) {
		return "Bearer " + accessTokenProvider.create(15L, role);
	}

	private String expiredToken() {
		Instant now = Instant.now();
		return token(JwtClaimsSet.builder()
			.subject("15")
			.claim("role", "MEMBER")
			.issuedAt(now.minus(Duration.ofMinutes(31)))
			.expiresAt(now.minus(Duration.ofMinutes(1))));
	}

	/** 만료되지 않은 토큰의 내용. 회원 번호와 역할은 부르는 쪽에서 채운다. */
	private JwtClaimsSet.Builder claims() {
		Instant now = Instant.now();
		return JwtClaimsSet.builder().issuedAt(now).expiresAt(now.plus(Duration.ofMinutes(30)));
	}

	private String token(JwtClaimsSet.Builder claims) {
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
	}

	private void saveMember() {
		memberRepository.save(Member.builder()
			.email(EMAIL)
			.passwordHash(passwordEncoder.encode(PASSWORD))
			.name("회원")
			.build());
	}

	/** 앱에서는 Spring Boot가 켜 주는 설정. 작은 앱을 띄우는 테스트에서만 직접 켠다. */
	@EnableWebSecurity
	static class WebSecurityConfiguration {
	}

	/** 로그인한 회원을 받는 방법과 컨트롤러 안쪽의 권한 예외를 확인하는 테스트용 컨트롤러 */
	@RestController
	static class FakeController {

		@GetMapping("/test/login-member")
		LoginMember loginMember(@AuthenticationPrincipal LoginMember loginMember) {
			return loginMember;
		}

		@GetMapping("/test/access-denied")
		void accessDenied() {
			throw new AccessDeniedException("테스트용 권한 예외");
		}

	}

}
