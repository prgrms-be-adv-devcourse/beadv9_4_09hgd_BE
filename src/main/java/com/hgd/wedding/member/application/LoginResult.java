package com.hgd.wedding.member.application;

import com.hgd.wedding.member.domain.SellerProfileStatus;

/**
 * 로그인 결과.
 *
 * @param tokens 발급한 토큰. 회원 번호와 역할도 들어 있다
 * @param email 이메일
 * @param name 이름
 * @param sellerProfileStatus 판매자 신청 상태. 신청한 적이 없으면 null
 */
public record LoginResult(
	IssuedTokens tokens,
	String email,
	String name,
	SellerProfileStatus sellerProfileStatus
) {

	/** 이메일과 이름이 로그에 남지 않게 뺀다. */
	@Override
	public String toString() {
		return "LoginResult[tokens=" + tokens + ", sellerProfileStatus=" + sellerProfileStatus + "]";
	}

}
