package com.hgd.wedding.member.presentation;

/**
 * Refresh Token을 받는 요청. 토큰 재발급과 로그아웃이 함께 쓴다.
 * 빈 값일 때의 응답이 서로 달라(재발급은 401, 로그아웃은 204) 여기서 검사하지 않고 서비스가 처리한다.
 *
 * @param refreshToken Refresh Token 원문
 */
public record RefreshTokenRequest(String refreshToken) {

	/** 토큰 원문이 로그에 남지 않게 가린다. */
	@Override
	public String toString() {
		return "RefreshTokenRequest[refreshToken=***]";
	}

}
