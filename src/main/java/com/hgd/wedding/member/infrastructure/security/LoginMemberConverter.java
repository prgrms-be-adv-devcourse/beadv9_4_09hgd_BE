package com.hgd.wedding.member.infrastructure.security;

import com.hgd.wedding.member.api.LoginMember;
import com.hgd.wedding.member.api.LoginMemberRole;

import java.util.List;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

/** 검사를 통과한 Access Token을 로그인한 회원 정보로 바꾼다. */
@Component
public class LoginMemberConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	/** Spring Security의 hasRole("SELLER")은 이 글자가 앞에 붙은 "ROLE_SELLER"를 찾는다. */
	private static final String ROLE_PREFIX = "ROLE_";

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		LoginMember loginMember = toLoginMember(jwt);
		SimpleGrantedAuthority authority = new SimpleGrantedAuthority(ROLE_PREFIX + loginMember.role().name());
		return UsernamePasswordAuthenticationToken.authenticated(loginMember, null, List.of(authority));
	}

	/**
	 * 회원 번호나 역할을 읽을 수 없으면 401로 응답하게 한다. 역할 이름을 바꿔 배포한 직후 예전 토큰이 오면 생길 수 있다.
	 * 예외 메시지에는 토큰에서 읽은 값을 넣지 않는다.
	 */
	private LoginMember toLoginMember(Jwt jwt) {
		String role = jwt.getClaimAsString(AccessTokenProvider.ROLE_CLAIM);
		if (role == null) {
			throw unreadableToken();
		}
		try {
			return new LoginMember(Long.valueOf(jwt.getSubject()), LoginMemberRole.valueOf(role));
		} catch (IllegalArgumentException exception) {
			throw unreadableToken();
		}
	}

	/** 이 메시지는 응답에 나가지 않는다. Spring이 영문만 받는 자리라 영어로 적는다. */
	private InvalidBearerTokenException unreadableToken() {
		return new InvalidBearerTokenException("Access token has an unreadable member id or role");
	}

}
