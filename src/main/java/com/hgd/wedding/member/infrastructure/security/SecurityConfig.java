package com.hgd.wedding.member.infrastructure.security;

import com.hgd.wedding.member.api.LoginMemberRole;

import jakarta.servlet.DispatcherType;

import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.servlet.util.matcher.PathPatternRequestMatcher;
import org.springframework.security.web.util.matcher.OrRequestMatcher;
import org.springframework.security.web.util.matcher.RequestMatcher;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

/**
 * 모든 요청의 로그인과 권한을 검사하는 설정. 주소별 권한은 기능정의서 No.54의 표를 따른다.
 * 여기에 적지 않은 주소는 모두 로그인이 필요하다. 로그인 없이 열거나 역할을 제한할 주소만 도메인별 메서드에 적는다.
 */
@Configuration
public class SecurityConfig {

	private static final String SELLER = LoginMemberRole.SELLER.name();
	private static final String ADMIN = LoginMemberRole.ADMIN.name();

	private static final String LOGIN_PATH = "/api/v1/auth/login";
	private static final String TOKEN_REISSUE_PATH = "/api/v1/auth/token/reissue";

	@Bean
	public SecurityFilterChain securityFilterChain(
		HttpSecurity http,
		LoginMemberConverter loginMemberConverter,
		SecurityErrorHandler securityErrorHandler,
		@Value("${member.cors.allowed-origins}") List<String> allowedOrigins
	) throws Exception {
		return http
			.csrf(AbstractHttpConfigurer::disable)
			.logout(AbstractHttpConfigurer::disable)
			.cors(cors -> cors.configurationSource(corsConfigurationSource(allowedOrigins)))
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.authorizeHttpRequests(this::configureAccessRules)
			.exceptionHandling(exceptions -> exceptions
				.authenticationEntryPoint(securityErrorHandler)
				.accessDeniedHandler(securityErrorHandler))
			.oauth2ResourceServer(resourceServer -> resourceServer
				.bearerTokenResolver(bearerTokenResolver())
				.authenticationEntryPoint(securityErrorHandler)
				.accessDeniedHandler(securityErrorHandler)
				.jwt(jwt -> jwt.jwtAuthenticationConverter(loginMemberConverter)))
			.build();
	}

	/** 위에서부터 처음 맞는 규칙 하나만 적용되므로 순서를 바꾸면 안 된다. */
	private void configureAccessRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll();
		requests.requestMatchers("/actuator/health/**").permitAll();
		configureCommonRules(requests);
		configureMemberRules(requests);
		configureProductRules(requests);
		configureGroupbuyRules(requests);
		configureReservationRules(requests);
		configureSettlementRules(requests);
		configurePaymentRules(requests);
		requests.anyRequest().authenticated();
	}

	/** 여러 도메인이 함께 쓰는 관리자·판매자 주소. /sellers/{sellerId} 규칙보다 먼저 와야 한다. */
	private void configureCommonRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers("/api/v1/admin/**").hasRole(ADMIN);
		requests.requestMatchers("/api/v1/sellers/me/**", "/api/v1/seller/**").hasRole(SELLER);
	}

	/** 회원(담당 김도유) */
	private void configureMemberRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers(HttpMethod.PATCH, "/api/v1/members/me/seller-profile").hasRole(SELLER);
		requests.requestMatchers(
			HttpMethod.GET,
			"/api/v1/members/email-availability",
			"/api/v1/members/phone-availability",
			"/api/v1/members/nickname-availability",
			"/api/v1/terms",
			"/api/v1/sellers/{sellerId}/refund-policy"
		).permitAll();
		requests.requestMatchers(
			HttpMethod.POST,
			"/api/v1/members",
			LOGIN_PATH,
			TOKEN_REISSUE_PATH,
			"/api/v1/auth/email-verifications",
			"/api/v1/auth/email-verifications/{verificationId}/confirm",
			"/api/v1/auth/phone-verifications",
			"/api/v1/auth/phone-verifications/{verificationId}/confirm",
			"/api/v1/auth/email-lookups",
			"/api/v1/auth/password-resets",
			"/api/v1/auth/password-resets/{resetId}/confirm"
		).permitAll();
	}

	/** 상품·리뷰(담당 김다슬) */
	private void configureProductRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers("/api/v1/products/seller/**", "/api/v1/reviews/seller").hasRole(SELLER);
		requests.requestMatchers(
			HttpMethod.GET,
			"/api/v1/products",
			"/api/v1/products/filters",
			"/api/v1/products/regions",
			"/api/v1/products/{productId}",
			"/api/v1/products/{productId}/reviews",
			"/api/v1/products/{productId}/reviews/similar",
			"/api/v1/reviews"
		).permitAll();
	}

	/** 공구(담당 백선진) */
	private void configureGroupbuyRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers(
			HttpMethod.POST,
			"/api/v1/groupbuys",
			"/api/v1/groupbuys/{groupbuyId}/cancellations"
		).hasRole(SELLER);
		requests.requestMatchers(
			HttpMethod.GET,
			"/api/v1/groupbuys",
			"/api/v1/groupbuys/{groupbuyId}"
		).permitAll();
	}

	/** 예약·슬롯(담당 백선진) */
	private void configureReservationRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers(
			HttpMethod.POST,
			"/api/v1/products/{productId}/slots",
			"/api/v1/reservations/{reservationId}/schedule-changes",
			"/api/v1/reservations/{reservationId}/schedule-change-requests/{scheduleChangeRequestId}/rejections"
		).hasRole(SELLER);
		requests.requestMatchers(HttpMethod.PATCH, "/api/v1/slots/{slotId}").hasRole(SELLER);
		requests.requestMatchers(HttpMethod.GET, "/api/v1/products/{productId}/slots").permitAll();
	}

	/** 정산(담당 이성혁). webhook은 PG사가 부르므로 로그인 없이 열고, 정산이 PG사에 다시 조회해 확인한다. */
	private void configureSettlementRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers(
			HttpMethod.POST,
			"/api/v1/settlements/generate",
			"/api/v1/settlements/{id}/payout"
		).hasRole(ADMIN);
		requests.requestMatchers(HttpMethod.POST, "/api/v1/settlements/seller").hasRole(SELLER);
		requests.requestMatchers(
			HttpMethod.GET,
			"/api/v1/settlements",
			"/api/v1/settlements/seller",
			"/api/v1/settlements/expected",
			"/api/v1/settlements/{id}"
		).hasRole(SELLER);
		requests.requestMatchers(
			HttpMethod.POST,
			"/api/v1/settlements/payout/webhook",
			"/api/v1/settlements/seller/webhook"
		).permitAll();
	}

	/** 결제(담당 권범준). 결제 명세의 주소에 /api/v1이 없어 공통 관리자 규칙에 걸리지 않는다. */
	private void configurePaymentRules(
		AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry requests
	) {
		requests.requestMatchers("/admin/payments/pending").hasRole(ADMIN);
	}

	/** 로그인과 재발급에서는 Access Token을 읽지 않는다. 만료된 토큰이 함께 와도 401로 막히지 않아야 한다. */
	private BearerTokenResolver bearerTokenResolver() {
		BearerTokenResolver defaultResolver = new DefaultBearerTokenResolver();
		RequestMatcher tokenIgnoredRequests = new OrRequestMatcher(
			PathPatternRequestMatcher.pathPattern(HttpMethod.POST, LOGIN_PATH),
			PathPatternRequestMatcher.pathPattern(HttpMethod.POST, TOKEN_REISSUE_PATH)
		);
		return request -> tokenIgnoredRequests.matches(request) ? null : defaultResolver.resolve(request);
	}

	/** 설정값에 적은 화면 주소에서만 브라우저가 이 서버를 부를 수 있다. 비어 있으면 아무 주소도 허용하지 않는다. */
	private CorsConfigurationSource corsConfigurationSource(List<String> allowedOrigins) {
		if (allowedOrigins.contains(CorsConfiguration.ALL)) {
			throw new IllegalStateException("member.cors.allowed-origins에는 *를 쓸 수 없습니다. 화면 주소를 하나씩 적어 주세요.");
		}
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(allowedOrigins);
		configuration.setAllowedMethods(List.of(
			HttpMethod.GET.name(),
			HttpMethod.POST.name(),
			HttpMethod.PUT.name(),
			HttpMethod.PATCH.name(),
			HttpMethod.DELETE.name()
		));
		configuration.setAllowedHeaders(List.of(
			HttpHeaders.AUTHORIZATION,
			HttpHeaders.CONTENT_TYPE,
			"Idempotency-Key"
		));
		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}

}
