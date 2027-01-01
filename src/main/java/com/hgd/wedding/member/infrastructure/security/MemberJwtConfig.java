package com.hgd.wedding.member.infrastructure.security;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.core.env.Profiles;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

/** Access Token(JWT)의 서명 키와, 토큰을 만들고 검사하는 도구를 등록한다. */
@Slf4j
@Configuration
public class MemberJwtConfig {

	/** HS256 서명 키의 최소 길이. 이보다 짧으면 키를 추측하기 쉬워진다. */
	private static final int MIN_KEY_BYTES = 32;

	/** 키가 없으면 local에서만 임시 키를 만들고, 그 밖의 환경에서는 서버를 띄우지 않는다. */
	@Bean
	public SecretKey accessTokenKey(@Value("${member.jwt.secret}") String secret, Environment environment) {
		if (!secret.isBlank()) {
			return toKey(decode(secret));
		}
		if (!environment.acceptsProfiles(Profiles.of("local"))) {
			throw new IllegalStateException("JWT_SECRET 환경 변수가 필요합니다. local 프로필에서만 비워 둘 수 있습니다.");
		}
		log.warn("JWT_SECRET이 없어 임시 서명 키를 만들었습니다. 서버를 다시 켜면 이전 Access Token은 쓸 수 없습니다.");
		return toKey(randomBytes());
	}

	@Bean
	public JwtEncoder accessTokenEncoder(SecretKey accessTokenKey) {
		return NimbusJwtEncoder.withSecretKey(accessTokenKey)
			.algorithm(MacAlgorithm.HS256)
			.build();
	}

	/** 만료 시각을 1초도 봐주지 않는다. Spring의 기본값 60초는 서버가 여러 대일 때의 시계 차이를 위한 것이다. */
	@Bean
	public JwtDecoder accessTokenDecoder(SecretKey accessTokenKey) {
		JwtTimestampValidator expiryValidator = new JwtTimestampValidator(Duration.ZERO);
		expiryValidator.setAllowEmptyExpiryClaim(false);

		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(accessTokenKey)
			.macAlgorithm(MacAlgorithm.HS256)
			.build();
		decoder.setJwtValidator(expiryValidator);
		return decoder;
	}

	/** 원래 예외의 메시지에는 키의 일부가 들어갈 수 있어 원인으로 넘기지 않는다. */
	private byte[] decode(String secret) {
		byte[] keyBytes;
		try {
			keyBytes = Base64.getDecoder().decode(secret.strip());
		} catch (IllegalArgumentException exception) {
			throw new IllegalStateException("JWT_SECRET은 Base64 형식이어야 합니다. 예: openssl rand -base64 32");
		}
		if (keyBytes.length < MIN_KEY_BYTES) {
			throw new IllegalStateException("JWT_SECRET은 Base64로 바꾸기 전 길이가 32바이트 이상이어야 합니다.");
		}
		return keyBytes;
	}

	private byte[] randomBytes() {
		byte[] keyBytes = new byte[MIN_KEY_BYTES];
		new SecureRandom().nextBytes(keyBytes);
		return keyBytes;
	}

	private SecretKey toKey(byte[] keyBytes) {
		return new SecretKeySpec(keyBytes, "HmacSHA256");
	}

}
