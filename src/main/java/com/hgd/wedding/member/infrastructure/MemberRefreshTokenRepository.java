package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.MemberRefreshToken;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Refresh Token 테이블의 쿼리. 서비스에서는 직접 쓰지 않고 RefreshTokenStore를 거친다. */
public interface MemberRefreshTokenRepository extends JpaRepository<MemberRefreshToken, Long> {

	@Query("select refreshToken.member.id from MemberRefreshToken refreshToken where refreshToken.tokenHash = :tokenHash")
	Optional<Long> findMemberIdByTokenHash(@Param("tokenHash") String tokenHash);

	Optional<MemberRefreshToken> findByTokenHash(String tokenHash);

	/** 회원의 토큰을 삭제 쿼리 한 번으로 모두 지운다. */
	@Modifying
	@Query("delete from MemberRefreshToken refreshToken where refreshToken.member.id = :memberId")
	void deleteAllByMemberId(@Param("memberId") Long memberId);

	/** 토큰과 주인이 모두 맞을 때만 지운다. */
	@Modifying
	@Query("""
		delete from MemberRefreshToken refreshToken
		where refreshToken.tokenHash = :tokenHash and refreshToken.member.id = :memberId
		""")
	void deleteByTokenHashAndMemberId(@Param("tokenHash") String tokenHash, @Param("memberId") Long memberId);

}
