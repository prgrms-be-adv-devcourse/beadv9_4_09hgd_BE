package com.hgd.wedding.member.infrastructure.security;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/** local에서만 Swagger를 로그인 없이 열고, 화면에서 Access Token을 넣을 수 있게 하는 설정 */
@Profile("local")
@Configuration
public class LocalSwaggerConfig {

	private static final String ACCESS_TOKEN = "Access Token";

	/** Swagger 주소만 맡는다. 그 밖의 주소는 SecurityConfig가 검사한다. */
	@Bean
	@Order(1)
	public SecurityFilterChain swaggerSecurityFilterChain(HttpSecurity http) throws Exception {
		return http
			.securityMatcher("/swagger-ui.html", "/swagger-ui/**", "/v3/api-docs", "/v3/api-docs/**")
			.authorizeHttpRequests(requests -> requests.anyRequest().permitAll())
			.build();
	}

	@Bean
	public OpenAPI openApi() {
		return new OpenAPI()
			.components(new Components().addSecuritySchemes(ACCESS_TOKEN, new SecurityScheme()
				.type(SecurityScheme.Type.HTTP)
				.scheme("bearer")
				.bearerFormat("JWT")))
			.addSecurityItem(new SecurityRequirement().addList(ACCESS_TOKEN));
	}

}
