package com.hgd.wedding.member.presentation;

import com.hgd.wedding.member.application.IssuedTokens;
import com.hgd.wedding.member.domain.MemberRole;

/**
 * 토큰 재발급 응답.
 *
 * @param accessToken 새 Access Token 원문
 * @param refreshToken 새 Refresh Token 원문. 이전 것은 더 쓸 수 없다
 * @param accessTokenExpiresIn Access Token 유효 시간(초)
 * @param member 토큰 주인
 */
public record ReissueResponse(
	String accessToken,
	String refreshToken,
	long accessTokenExpiresIn,
	MemberInfo member
) {

	public static ReissueResponse from(IssuedTokens tokens) {
		return new ReissueResponse(
			tokens.accessToken(),
			tokens.refreshToken(),
			tokens.accessTokenExpiresIn(),
			new MemberInfo(tokens.memberId(), tokens.role())
		);
	}

	/** 토큰 원문이 로그에 남지 않게 뺀다. */
	@Override
	public String toString() {
		return "ReissueResponse[member=" + member + "]";
	}

	/**
	 * 토큰 주인. 판매자로 승인된 직후라면 role이 SELLER로 바뀌어 있다.
	 *
	 * @param memberId 회원 번호
	 * @param role 역할
	 */
	public record MemberInfo(Long memberId, MemberRole role) {
	}

}
