package com.hgd.wedding.member.infrastructure.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hgd.wedding.member.domain.MemberRole;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.mock.env.MockEnvironment;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidationException;

/** 서명 키 설정과, 만료되거나 위조된 Access Token을 거부하는지 확인한다. */
class MemberJwtConfigTests {

	private final MemberJwtConfig config = new MemberJwtConfig();
	private final SecretKey key = createKey();
	private final JwtEncoder encoder = config.accessTokenEncoder(key);
	private final JwtDecoder decoder = config.accessTokenDecoder(key);

	@Test
	void 배포_환경에서_서명_키가_없으면_서버가_뜨지_않는다() {
		assertThatThrownBy(() -> config.accessTokenKey("", environment("prod")))
			.isInstanceOf(IllegalStateException.class)
			.hasMessageContaining("JWT_SECRET");
	}

	@Test
	void 로컬에서는_서명_키가_없으면_매번_다른_임시_키를_만든다() {
		SecretKey first = config.accessTokenKey("", environment("local"));
		SecretKey second = config.accessTokenKey("", environment("local"));

		assertThat(first.getEncoded()).hasSize(32).isNotEqualTo(second.getEncoded());
	}

	@Test
	void 서명_키가_32바이트보다_짧으면_로컬에서도_거부한다() {
		assertThatThrownBy(() -> config.accessTokenKey(randomSecret(31), environment("local")))
			.isInstanceOf(IllegalStateException.class);
		assertThat(config.accessTokenKey(randomSecret(32), environment("prod")).getEncoded()).hasSize(32);
	}

	@Test
	void 서명_키가_Base64가_아니면_거부하고_오류에_키를_남기지_않는다() {
		String invalidSecret = "not-base64-" + randomSecret(32);

		assertThatThrownBy(() -> config.accessTokenKey(invalidSecret, environment("prod")))
			.isInstanceOf(IllegalStateException.class)
			.hasNoCause()
			.hasMessageNotContaining(invalidSecret);
	}

	@Test
	void 발급한_토큰에는_회원_번호와_역할이_있고_30분_동안_쓸_수_있다() {
		Jwt jwt = decoder.decode(new AccessTokenProvider(encoder).create(15L, MemberRole.SELLER));

		assertThat(jwt.getSubject()).isEqualTo("15");
		assertThat(jwt.getClaimAsString("role")).isEqualTo("SELLER");
		assertThat(Duration.between(jwt.getIssuedAt(), jwt.getExpiresAt())).isEqualTo(Duration.ofMinutes(30));
	}

	@Test
	void 만료된_토큰은_바로_거부한다() {
		Instant now = Instant.now();
		String token = encode(encoder, claims()
			.issuedAt(now.minus(Duration.ofMinutes(30)))
			.expiresAt(now.minusSeconds(1)));

		assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtValidationException.class);
	}

	@Test
	void 만료_시각이_없는_토큰은_거부한다() {
		String token = encode(encoder, claims());

		assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtValidationException.class);
	}

	@Test
	void 다른_키로_서명한_토큰은_거부한다() {
		JwtEncoder otherEncoder = config.accessTokenEncoder(createKey());
		String token = new AccessTokenProvider(otherEncoder).create(15L, MemberRole.ADMIN);

		assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(JwtException.class);
	}

	@Test
	void 역할을_바꾼_토큰은_거부한다() {
		String[] parts = new AccessTokenProvider(encoder).create(15L, MemberRole.MEMBER).split("\\.");
		String forgedPayload = encodePart(decodePart(parts[1]).replace("MEMBER", "ADMIN"));

		assertThat(decodePart(forgedPayload)).contains("ADMIN");
		assertThatThrownBy(() -> decoder.decode(parts[0] + "." + forgedPayload + "." + parts[2]))
			.isInstanceOf(JwtException.class);
	}

	@Test
	void 서명이_없는_토큰은_거부한다() {
		String[] parts = new AccessTokenProvider(encoder).create(15L, MemberRole.ADMIN).split("\\.");
		String unsignedToken = encodePart("{\"alg\":\"none\"}") + "." + parts[1] + ".";

		assertThatThrownBy(() -> decoder.decode(unsignedToken)).isInstanceOf(JwtException.class);
	}

	private MockEnvironment environment(String profile) {
		MockEnvironment environment = new MockEnvironment();
		environment.setActiveProfiles(profile);
		return environment;
	}

	private SecretKey createKey() {
		return config.accessTokenKey(randomSecret(32), environment("prod"));
	}

	private String randomSecret(int length) {
		byte[] bytes = new byte[length];
		new SecureRandom().nextBytes(bytes);
		return Base64.getEncoder().encodeToString(bytes);
	}

	private JwtClaimsSet.Builder claims() {
		return JwtClaimsSet.builder().subject("15").claim("role", "MEMBER");
	}

	private String encode(JwtEncoder jwtEncoder, JwtClaimsSet.Builder claims) {
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims.build())).getTokenValue();
	}

	private String encodePart(String value) {
		return Base64.getUrlEncoder().withoutPadding().encodeToString(value.getBytes(StandardCharsets.UTF_8));
	}

	private String decodePart(String value) {
		return new String(Base64.getUrlDecoder().decode(value), StandardCharsets.UTF_8);
	}

}
