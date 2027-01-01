package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.Member;

import jakarta.persistence.LockModeType;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

/** 회원 조회와 저장. 이름에 WithLock이 있는 메서드는 회원 행을 잠그므로 트랜잭션 안에서 불러야 한다. */
public interface MemberRepository extends JpaRepository<Member, Long> {

	boolean existsByEmail(String email);

	/** 이메일로 찾고 잠근다. 동시에 로그인에 실패해도 실패 횟수가 빠지지 않게 한다. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Member> findWithLockByEmail(String email);

	/** 회원 번호로 찾고 잠근다. 같은 Refresh Token으로 동시에 재발급해도 한 번만 성공하게 한다. */
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	Optional<Member> findWithLockById(Long id);

}
