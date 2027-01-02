package com.hgd.wedding.member.api;

import java.util.Collection;
import java.util.Map;

/**
 * 다른 도메인이 회원 정보를 조회하는 창구(F6). 회원의 엔티티와 리포지토리 대신 이것만 쓴다.
 * 여러 명을 묻는 메서드는 줄 수 없는 회원을 결과에서 뺄 뿐 예외를 던지지 않으므로, 부르는 쪽은 값이 없는 경우를 처리해야 한다.
 */
public interface MemberPort {

	/**
	 * 회원 한 명의 요약. 탈퇴한 회원도 상태가 WITHDRAWN인 채로 돌려준다.
	 * 회원이 없으면 404 MEMBER_NOT_FOUND 예외를 던진다.
	 * 같은 트랜잭션에서 부르면 이 예외를 잡아도 트랜잭션 전체가 롤백된다. 없는 회원을 그냥 넘기려면 getMembers를 쓴다.
	 */
	MemberSummary getMember(Long memberId);

	/** 여러 회원의 요약을 회원 번호별로 한 번에 조회한다. 탈퇴한 회원도 들어 있고, 없는 회원은 결과에서 빠진다. */
	Map<Long, MemberSummary> getMembers(Collection<Long> memberIds);

	/**
	 * 정상 회원인지 지금 DB의 상태로 확인한다. 주문, 공구 참여, 충전 직전에 부른다.
	 * 정상이면 그냥 끝나고, 없으면 404 MEMBER_NOT_FOUND, 정지나 탈퇴면 403 MEMBER_NOT_ACTIVE 예외를 던진다.
	 * 같은 트랜잭션에서 부르면 이 예외를 잡아도 트랜잭션 전체가 롤백된다.
	 */
	void validateActive(Long memberId);

	/** 닉네임을 회원 번호별로 조회한다. 없거나 탈퇴한 회원은 결과에서 빠지며, 화면에는 '탈퇴한 회원'으로 표시한다. */
	Map<Long, String> getNicknames(Collection<Long> memberIds);

	/**
	 * 구매자의 이름과 휴대폰 번호를 회원 번호별로 조회한다(F8). 없거나 탈퇴했거나 제3자 제공에 동의하지 않은 회원은 결과에서 빠진다(A13).
	 * 부르는 쪽(예약)이 그 판매자의 확정된 예약인지 먼저 확인하고, 그 구매자의 번호만 물어야 한다.
	 */
	Map<Long, MemberContact> getContacts(Collection<Long> memberIds);

}
