package com.hgd.wedding.member.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.aMapWithSize;
import static org.hamcrest.Matchers.hasKey;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.member.application.EmailLoginService;
import com.hgd.wedding.member.application.IssuedTokens;
import com.hgd.wedding.member.application.LoginResult;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.domain.SellerProfile;
import com.hgd.wedding.member.domain.SellerProfileBusinessCategory;
import com.hgd.wedding.member.infrastructure.MemberRefreshTokenRepository;
import com.hgd.wedding.member.infrastructure.MemberRepository;
import com.hgd.wedding.member.infrastructure.SellerProfileRepository;

import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 로그인, 재발급, 로그아웃의 응답이 API 명세(API-10~12)와 같은지 확인한다. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
class AuthApiTests {

	private static final String EMAIL = "auth@example.com";
	private static final String PASSWORD = "Passw0rd!";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private EmailLoginService emailLoginService;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private MemberRepository memberRepository;

	@Autowired
	private MemberRefreshTokenRepository memberRefreshTokenRepository;

	@Autowired
	private SellerProfileRepository sellerProfileRepository;

	@AfterEach
	void deleteAll() {
		memberRefreshTokenRepository.deleteAll();
		sellerProfileRepository.deleteAll();
		memberRepository.deleteAll();
	}

	@Test
	void 로그인_응답은_명세와_같고_신청한_적이_없으면_판매자_정보가_null이다() throws Exception {
		Member member = saveMember(EMAIL);

		login(EMAIL, PASSWORD)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$", not(hasKey("error"))))
			.andExpect(jsonPath("$.data", aMapWithSize(5)))
			.andExpect(jsonPath("$.data.accessToken").isNotEmpty())
			.andExpect(jsonPath("$.data.refreshToken").isNotEmpty())
			.andExpect(jsonPath("$.data.accessTokenExpiresIn").value(1800))
			.andExpect(jsonPath("$.data.member", aMapWithSize(4)))
			.andExpect(jsonPath("$.data.member.memberId").value(member.getId()))
			.andExpect(jsonPath("$.data.member.email").value(EMAIL))
			.andExpect(jsonPath("$.data.member.name").value("회원"))
			.andExpect(jsonPath("$.data.member.role").value("MEMBER"))
			.andExpect(jsonPath("$.data", hasKey("sellerProfile")))
			.andExpect(jsonPath("$.data.sellerProfile").value(nullValue()));
	}

	@Test
	void 판매자_신청을_했으면_로그인_응답에_신청_상태가_있다() throws Exception {
		saveSellerProfile(saveMember(EMAIL));

		login(EMAIL, PASSWORD)
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.data.sellerProfile", aMapWithSize(1)))
			.andExpect(jsonPath("$.data.sellerProfile.status").value("PENDING"));
	}

	@Test
	void 로그인_입력값이_잘못되면_어느_항목인지_알려_준다() throws Exception {
		login("not-an-email", PASSWORD)
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details.length()").value(1))
			.andExpect(jsonPath("$.error.details[0].field").value("email"));

		login(EMAIL, "")
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.details[0].field").value("password"));
	}

	@Test
	void 비밀번호가_네_번_틀리면_401이고_다섯_번째는_429다() throws Exception {
		saveMember(EMAIL);

		for (int i = 0; i < 4; i++) {
			login(EMAIL, "Wrong0rd!")
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.error.code").value("AUTH_INVALID_CREDENTIALS"));
		}
		login(EMAIL, "Wrong0rd!")
			.andExpect(status().isTooManyRequests())
			.andExpect(jsonPath("$.error.code").value("AUTH_LOGIN_TEMPORARILY_LOCKED"));
	}

	@Test
	void 재발급_응답의_회원_정보에는_번호와_역할만_있다() throws Exception {
		Member member = saveMember(EMAIL);
		IssuedTokens tokens = loginTokens(EMAIL);

		postJson("/api/v1/auth/token/reissue", refreshTokenBody(tokens.refreshToken()))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.success").value(true))
			.andExpect(jsonPath("$.data", aMapWithSize(4)))
			.andExpect(jsonPath("$.data.accessToken").isNotEmpty())
			.andExpect(jsonPath("$.data.refreshToken").value(not(tokens.refreshToken())))
			.andExpect(jsonPath("$.data.accessTokenExpiresIn").value(1800))
			.andExpect(jsonPath("$.data.member", aMapWithSize(2)))
			.andExpect(jsonPath("$.data.member.memberId").value(member.getId()))
			.andExpect(jsonPath("$.data.member.role").value("MEMBER"));
	}

	@Test
	void 재발급할_토큰을_보내지_않으면_400이_아니라_401이다() throws Exception {
		postJson("/api/v1/auth/token/reissue", "{}")
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("AUTH_INVALID_REFRESH_TOKEN"));
	}

	@Test
	void 로그아웃하면_204이고_보낸_토큰만_지운다() throws Exception {
		saveMember(EMAIL);
		IssuedTokens phone = loginTokens(EMAIL);
		IssuedTokens laptop = loginTokens(EMAIL);

		logout(phone.accessToken(), refreshTokenBody(phone.refreshToken()))
			.andExpect(status().isNoContent())
			.andExpect(content().string(""));

		assertThat(memberRefreshTokenRepository.count()).isEqualTo(1);
		postJson("/api/v1/auth/token/reissue", refreshTokenBody(laptop.refreshToken()))
			.andExpect(status().isOk());
	}

	@Test
	void 다른_회원의_토큰이나_빈_값으로_로그아웃하면_204이지만_아무것도_지우지_않는다() throws Exception {
		saveMember(EMAIL);
		saveMember("other@example.com");
		IssuedTokens mine = loginTokens(EMAIL);
		IssuedTokens others = loginTokens("other@example.com");

		logout(mine.accessToken(), refreshTokenBody(others.refreshToken())).andExpect(status().isNoContent());
		logout(mine.accessToken(), "{}").andExpect(status().isNoContent());

		assertThat(memberRefreshTokenRepository.count()).isEqualTo(2);
	}

	@Test
	void 로그인하지_않고_로그아웃하면_401이다() throws Exception {
		postJson("/api/v1/auth/logout", "{}")
			.andExpect(status().isUnauthorized())
			.andExpect(jsonPath("$.error.code").value("UNAUTHORIZED"));
	}

	@Test
	void 요청과_응답의_toString에는_비밀번호와_토큰과_개인정보가_없다() {
		IssuedTokens tokens = new IssuedTokens(15L, MemberRole.MEMBER, "access-secret", "refresh-secret", 1800);
		LoginResult result = new LoginResult(tokens, "private@example.com", "비공개이름", null);

		List<Object> records = List.of(
			tokens,
			result,
			new LoginRequest("private@example.com", "password-secret"),
			LoginResponse.from(result),
			new RefreshTokenRequest("refresh-secret"),
			ReissueResponse.from(tokens)
		);

		assertThat(records).allSatisfy(value -> assertThat(value.toString())
			.doesNotContain("access-secret", "refresh-secret", "password-secret", "private@example.com", "비공개이름"));
	}

	private ResultActions login(String email, String password) throws Exception {
		return postJson("/api/v1/auth/login", """
			{"email": "%s", "password": "%s"}
			""".formatted(email, password));
	}

	private ResultActions logout(String accessToken, String body) throws Exception {
		return mockMvc.perform(post("/api/v1/auth/logout")
			.header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
			.contentType(MediaType.APPLICATION_JSON)
			.content(body));
	}

	private ResultActions postJson(String path, String body) throws Exception {
		return mockMvc.perform(post(path).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	private String refreshTokenBody(String refreshToken) {
		return """
			{"refreshToken": "%s"}
			""".formatted(refreshToken);
	}

	private IssuedTokens loginTokens(String email) {
		return emailLoginService.login(email, PASSWORD).tokens();
	}

	private Member saveMember(String email) {
		return memberRepository.save(Member.builder()
			.email(email)
			.passwordHash(passwordEncoder.encode(PASSWORD))
			.name("회원")
			.build());
	}

	private void saveSellerProfile(Member member) {
		sellerProfileRepository.save(SellerProfile.builder()
			.member(member)
			.sellerName("테스트 스튜디오")
			.representativeName("대표")
			.businessRegistrationNumber("0000000000")
			.businessCategory(SellerProfileBusinessCategory.STUDIO)
			.contactPhoneNumber("test-contact")
			.address("테스트 주소")
			.appliedAt(LocalDateTime.now())
			.build());
	}

}
