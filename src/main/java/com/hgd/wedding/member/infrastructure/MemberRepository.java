package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberStatus;

import jakarta.persistence.LockModeType;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** 회원 조회와 저장. 이름에 WithLock이 있는 메서드는 회원 행을 잠그므로 트랜잭션 안에서 불러야 한다. */
public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmail(String email);

	/** 이메일로 찾고 잠근다. 동시에 로그인에 실패해도 실패 횟수가 빠지지 않게 한다. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Member> findWithLockByEmail(String email);

	/** 회원 번호로 찾고 잠근다. 같은 Refresh Token으로 동시에 재발급해도 한 번만 성공하게 한다. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Member> findWithLockById(Long id);

	/** 상태만 DB에서 새로 읽는다. 엔티티로 읽으면 같은 트랜잭션에서 먼저 읽어 둔 옛 상태가 나올 수 있다. */
	@Query("select m.status from Member m where m.id = :memberId")
	Optional<MemberStatus> findStatusById(@Param("memberId") Long memberId);

	/**
	 * 연락처를 줄 수 있는 회원만 찾는다(F8, A13). 탈퇴한 회원과, 제3자 제공 동의의 마지막 기록이 동의가 아닌 회원은 뺀다.
	 * 마지막 기록은 agreedAt이 가장 늦은 줄이고, 시각이 같으면 id가 큰 줄이다.
	 */
	@Query("""
		select m from Member m
		where m.id in :memberIds
			and m.status <> com.hgd.wedding.member.domain.MemberStatus.WITHDRAWN
			and exists (
				select agreement.id from MemberTermsAgreement agreement
				where agreement.member = m
					and agreement.termsType = com.hgd.wedding.member.domain.MemberTermsType.THIRD_PARTY_PROVISION
					and agreement.isAgreed = true
					and not exists (
						select newer.id from MemberTermsAgreement newer
						where newer.member = m
							and newer.termsType = agreement.termsType
							and (newer.agreedAt > agreement.agreedAt
								or (newer.agreedAt = agreement.agreedAt and newer.id > agreement.id))
					)
			)
		""")
	List<Member> findAllContactableByIdIn(@Param("memberIds") Collection<Long> memberIds);

}
