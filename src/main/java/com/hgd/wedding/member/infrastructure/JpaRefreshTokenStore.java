package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.application.RefreshTokenStore;
import com.hgd.wedding.member.domain.MemberRefreshToken;

import java.time.LocalDateTime;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

/** Refresh Token을 member_refresh_token 테이블에 저장한다. 트랜잭션은 부르는 서비스가 연다. */
@Component
@RequiredArgsConstructor
public class JpaRefreshTokenStore implements RefreshTokenStore {

	private final MemberRefreshTokenRepository memberRefreshTokenRepository;

	@Override
	public void save(MemberRefreshToken refreshToken) {
		memberRefreshTokenRepository.save(refreshToken);
	}

	@Override
	public Optional<Long> findMemberIdByTokenHash(String tokenHash) {
		return memberRefreshTokenRepository.findMemberIdByTokenHash(tokenHash);
	}

	@Override
	public Optional<MemberRefreshToken> findByTokenHash(String tokenHash) {
		return memberRefreshTokenRepository.findByTokenHash(tokenHash);
	}

	/** 조회한 토큰의 값만 바꾼다. 트랜잭션이 끝날 때 JPA가 저장한다. */
	@Override
	public void revoke(MemberRefreshToken refreshToken, LocalDateTime now) {
		refreshToken.revoke(now);
	}

	@Override
	public void deleteAllByMemberId(Long memberId) {
		memberRefreshTokenRepository.deleteAllByMemberId(memberId);
	}

	@Override
	public void deleteByTokenHashAndMemberId(String tokenHash, Long memberId) {
		memberRefreshTokenRepository.deleteByTokenHashAndMemberId(tokenHash, memberId);
	}

}
