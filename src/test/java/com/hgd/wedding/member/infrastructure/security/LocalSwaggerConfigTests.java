package com.hgd.wedding.member.infrastructure.security;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hgd.wedding.TestcontainersConfiguration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

/** local에서 Swagger 주소만 로그인 없이 열리는지, 문서가 의도한 모양인지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class LocalSwaggerConfigTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void 화면과_문서는_로그인하지_않아도_열린다() throws Exception {
		mockMvc.perform(get("/swagger-ui.html"))
			.andExpect(status().isFound())
			.andExpect(redirectedUrl("/swagger-ui/index.html"));
		mockMvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
		mockMvc.perform(get("/v3/api-docs/swagger-config")).andExpect(status().isOk());
		mockMvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
	}

	@Test
	void Swagger가_아닌_주소는_그대로_로그인이_필요하다() throws Exception {
		mockMvc.perform(get("/api/v1/members/me")).andExpect(status().isUnauthorized());
		mockMvc.perform(get("/v3/not-swagger")).andExpect(status().isUnauthorized());
	}

	@Test
	void 화면에서_Access_Token을_넣을_수_있다() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.components.securitySchemes['Access Token'].type").value("http"))
			.andExpect(jsonPath("$.components.securitySchemes['Access Token'].scheme").value("bearer"))
			.andExpect(jsonPath("$.security[0]", hasKey("Access Token")));
	}

	@Test
	void 로그인한_회원은_입력_칸으로_보이지_않는다() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.paths['/api/v1/auth/logout'].post.requestBody").exists())
			.andExpect(jsonPath("$.paths['/api/v1/auth/logout'].post.parameters").doesNotExist())
			.andExpect(content().string(not(containsString("LoginMember"))));
	}

}
