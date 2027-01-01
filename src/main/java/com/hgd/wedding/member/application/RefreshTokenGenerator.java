package com.hgd.wedding.member.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HexFormat;

import org.springframework.stereotype.Component;

/** Refresh Token 원문을 만들고 해시를 계산한다. 원문은 응답으로 한 번만 보내고, DB에는 해시만 저장한다(B1). */
@Component
public class RefreshTokenGenerator {

	/** 토큰 원문의 길이. 256비트라 추측하거나 겹칠 수 없다고 본다. */
	private static final int TOKEN_BYTES = 32;

	private final SecureRandom secureRandom = new SecureRandom();

	public String generate() {
		byte[] tokenBytes = new byte[TOKEN_BYTES];
		secureRandom.nextBytes(tokenBytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
	}

	/** SHA-256 해시를 16진수 64글자로 돌려준다. member_refresh_token.token_hash에 저장하고 찾을 때 쓴다. */
	public String hash(String refreshToken) {
		byte[] hashBytes = sha256().digest(refreshToken.getBytes(StandardCharsets.UTF_8));
		return HexFormat.of().formatHex(hashBytes);
	}

	/** 모든 자바에는 SHA-256이 있어 실제로 예외가 나지 않는다. */
	private MessageDigest sha256() {
		try {
			return MessageDigest.getInstance("SHA-256");
		} catch (NoSuchAlgorithmException exception) {
			throw new IllegalStateException("SHA-256을 사용할 수 없습니다.", exception);
		}
	}

}
