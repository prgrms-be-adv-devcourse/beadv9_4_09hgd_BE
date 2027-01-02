package com.hgd.wedding.member.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.domain.MemberRole;

import java.security.SecureRandom;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** 배포 환경(prod)에서 Swagger 화면과 문서가 모두 꺼져 있는지 확인한다. */
@Import(TestcontainersConfiguration.class)
@ActiveProfiles("prod")
@SpringBootTest(properties = {
	"DB_HOST=unused",
	"DB_NAME=unused",
	"DB_USERNAME=unused",
	"DB_PASSWORD=unused",
	"spring.jpa.hibernate.ddl-auto=create",
	"spring.jpa.properties.jakarta.persistence.create-database-schemas=true"
})
@AutoConfigureMockMvc
class SwaggerDisabledTests {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private AccessTokenProvider accessTokenProvider;

	@Autowired
	private ApplicationContext applicationContext;

	/** prod는 서명 키가 없으면 뜨지 않는다. 코드에 적지 않고 실행할 때마다 만든다. */
	@DynamicPropertySource
	static void jwtSecret(DynamicPropertyRegistry registry) {
		byte[] key = new byte[32];
		new SecureRandom().nextBytes(key);
		String secret = Base64.getEncoder().encodeToString(key);
		registry.add("JWT_SECRET", () -> secret);
	}

	@ParameterizedTest
	@ValueSource(strings = {
		"/swagger-ui.html",
		"/swagger-ui/index.html",
		"/v3/api-docs",
		"/v3/api-docs/swagger-config"
	})
	void 로그인하지_않으면_401이고_로그인해도_404다(String path) throws Exception {
		String accessToken = accessTokenProvider.create(15L, MemberRole.ADMIN);

		mockMvc.perform(get(path)).andExpect(status().isUnauthorized());
		mockMvc.perform(get(path).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken))
			.andExpect(status().isNotFound());
	}

	@Test
	void Swagger_주소를_여는_설정이_등록되지_않는다() {
		assertThat(applicationContext.getBeansOfType(LocalSwaggerConfig.class)).isEmpty();
	}

}
