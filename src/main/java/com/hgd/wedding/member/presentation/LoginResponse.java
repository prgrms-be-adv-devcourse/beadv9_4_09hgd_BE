package com.hgd.wedding.member.presentation;

import com.hgd.wedding.member.application.IssuedTokens;
import com.hgd.wedding.member.application.LoginResult;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.member.domain.SellerProfileStatus;

/**
 * 이메일 로그인 응답.
 *
 * @param accessToken Access Token 원문
 * @param refreshToken Refresh Token 원문
 * @param accessTokenExpiresIn Access Token 유효 시간(초)
 * @param member 로그인한 회원
 * @param sellerProfile 판매자 신청 정보. 신청한 적이 없으면 null
 */
public record LoginResponse(
	String accessToken,
	String refreshToken,
	long accessTokenExpiresIn,
	MemberInfo member,
	SellerProfileInfo sellerProfile
) {

	public static LoginResponse from(LoginResult result) {
		IssuedTokens tokens = result.tokens();
		return new LoginResponse(
			tokens.accessToken(),
			tokens.refreshToken(),
			tokens.accessTokenExpiresIn(),
			new MemberInfo(tokens.memberId(), result.email(), result.name(), tokens.role()),
			SellerProfileInfo.from(result.sellerProfileStatus())
		);
	}

	/** 토큰 원문이 로그에 남지 않게 뺀다. */
	@Override
	public String toString() {
		return "LoginResponse[member=" + member + ", sellerProfile=" + sellerProfile + "]";
	}

	/**
	 * 로그인한 회원.
	 *
	 * @param memberId 회원 번호
	 * @param email 이메일
	 * @param name 이름
	 * @param role 역할
	 */
	public record MemberInfo(Long memberId, String email, String name, MemberRole role) {

		/** 이메일과 이름이 로그에 남지 않게 뺀다. */
		@Override
		public String toString() {
			return "MemberInfo[memberId=" + memberId + ", role=" + role + "]";
		}

	}

	/**
	 * 판매자 신청 정보. 화면 표시용이며 권한은 role로만 판단한다.
	 *
	 * @param status 심사 상태
	 */
	public record SellerProfileInfo(SellerProfileStatus status) {

		/** 신청한 적이 없으면 null을 돌려준다. 프론트는 null이면 신청 버튼을 보여 준다. */
		private static SellerProfileInfo from(SellerProfileStatus status) {
			return status == null ? null : new SellerProfileInfo(status);
		}

	}

}
