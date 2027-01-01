package com.hgd.wedding.member.infrastructure.security;

import com.hgd.wedding.member.domain.MemberRole;

import java.time.Duration;
import java.time.Instant;

import lombok.RequiredArgsConstructor;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Component;

/** Access Token을 만든다. 토큰 내용은 누구나 읽을 수 있으므로 회원 번호와 역할만 담고 개인정보는 넣지 않는다. */
@Component
@RequiredArgsConstructor
public class AccessTokenProvider {

	/** Access Token 유효 시간(B1). 권한 변경이 늦어도 이 시간 안에 반영된다. */
	public static final Duration VALIDITY = Duration.ofMinutes(30);

	/** 역할을 담는 항목 이름. 토큰을 읽는 LoginMemberConverter와 같은 이름을 써야 한다. */
	static final String ROLE_CLAIM = "role";

	private final JwtEncoder jwtEncoder;

	public String create(Long memberId, MemberRole role) {
		Instant issuedAt = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
			.subject(memberId.toString())
			.claim(ROLE_CLAIM, role.name())
			.issuedAt(issuedAt)
			.expiresAt(issuedAt.plus(VALIDITY))
			.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

}
