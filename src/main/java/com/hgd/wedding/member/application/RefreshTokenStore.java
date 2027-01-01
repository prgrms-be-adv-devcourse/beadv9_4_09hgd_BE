package com.hgd.wedding.member.application;

import com.hgd.wedding.member.domain.MemberRefreshToken;

import java.time.LocalDateTime;
import java.util.Optional;

/** Refresh Token 저장소(B1). 지금은 DB에 저장하고, 공용 Redis가 도입되면 구현체만 바꾼다. 토큰은 원문이 아니라 해시로만 주고받는다. */
public interface RefreshTokenStore {

	void save(MemberRefreshToken refreshToken);

	/** 토큰 주인의 회원 번호만 찾는다. 토큰 상태는 회원을 잠근 뒤 findByTokenHash로 확인해야 한다. */
	Optional<Long> findMemberIdByTokenHash(String tokenHash);

	/** 토큰을 찾는다. 폐기되거나 만료된 토큰도 돌려주므로, 쓸 수 있는지는 부른 쪽에서 확인한다. */
	Optional<MemberRefreshToken> findByTokenHash(String tokenHash);

	/** 토큰을 폐기한다. 다시 쓰이는지 알 수 있게 기록은 남긴다. */
	void revoke(MemberRefreshToken refreshToken, LocalDateTime now);

	/** 회원의 토큰을 모두 지운다. 폐기된 토큰도 함께 지운다. */
	void deleteAllByMemberId(Long memberId);

	/** 회원 본인의 토큰 하나를 지운다. 토큰이 없거나 다른 회원의 것이면 아무 일도 하지 않는다. */
	void deleteByTokenHashAndMemberId(String tokenHash, Long memberId);

}
