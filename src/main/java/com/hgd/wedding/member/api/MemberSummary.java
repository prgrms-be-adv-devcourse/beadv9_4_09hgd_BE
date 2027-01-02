package com.hgd.wedding.member.api;

/**
 * 다른 도메인에 주는 회원 요약. 이메일과 휴대폰 번호는 넣지 않는다. 구매자 연락처는 {@link MemberContact}로만 준다(F8).
 *
 * @param memberId 회원 번호. 다른 도메인의 member_id, seller_id와 같은 값
 * @param name 이름. 탈퇴한 회원은 비식별 처리된 이름이 들어 있다(G2)
 * @param role 조회한 시점의 역할
 * @param status 조회한 시점의 상태
 */
public record MemberSummary(
	Long memberId,
	String name,
	LoginMemberRole role,
	MemberSummaryStatus status
) {

	/** 이름이 로그에 남지 않게 뺀다. */
	@Override
	public String toString() {
		return "MemberSummary[memberId=" + memberId + ", role=" + role + ", status=" + status + "]";
	}

}
