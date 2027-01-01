package com.hgd.wedding.member.application;

import com.hgd.wedding.member.domain.MemberRole;

/**
 * 새로 발급한 토큰과, 발급할 때 쓴 회원 정보. 원문 토큰이 들어 있어 응답으로만 보내고 저장하거나 로그에 남기지 않는다.
 *
 * @param memberId 토큰 주인의 회원 번호
 * @param role Access Token에 담은 역할
 * @param accessToken Access Token 원문
 * @param refreshToken Refresh Token 원문
 * @param accessTokenExpiresIn Access Token 유효 시간(초)
 */
public record IssuedTokens(
	Long memberId,
	MemberRole role,
	String accessToken,
	String refreshToken,
	long accessTokenExpiresIn
) {

	/** 토큰 원문이 로그에 남지 않게 뺀다. */
	@Override
	public String toString() {
		return "IssuedTokens[memberId=" + memberId + ", role=" + role + "]";
	}

}
