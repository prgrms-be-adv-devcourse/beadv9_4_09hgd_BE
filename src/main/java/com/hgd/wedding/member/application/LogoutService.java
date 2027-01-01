package com.hgd.wedding.member.application;

import com.hgd.wedding.member.infrastructure.MemberRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 로그아웃. Refresh Token만 지우며, Access Token은 만료될 때까지(최대 30분) 쓸 수 있다. */
@Service
@RequiredArgsConstructor
public class LogoutService {

	private final MemberRepository memberRepository;
	private final RefreshTokenGenerator refreshTokenGenerator;
	private final RefreshTokenStore refreshTokenStore;

	/** 로그인한 회원 본인의 토큰만 지운다. 토큰이 비었거나 없거나 다른 회원의 것이면 아무것도 지우지 않고 끝낸다. */
	@Transactional
	public void logout(Long memberId, String refreshToken) {
		if (refreshToken == null || refreshToken.isBlank()) {
			return;
		}
		// 재발급과 같은 순서로 회원을 먼저 잠근다. 잠그지 않으면 재발급이 폐기하려던 토큰이 먼저 지워져 재발급이 실패할 수 있다.
		memberRepository.findWithLockById(memberId);
		refreshTokenStore.deleteByTokenHashAndMemberId(refreshTokenGenerator.hash(refreshToken), memberId);
	}

}
