package com.hgd.wedding.member.application;

import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRefreshToken;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.infrastructure.MemberRepository;
import com.hgd.wedding.member.infrastructure.security.AccessTokenProvider;

import java.time.Duration;
import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Component;

/**
 * 회원 번호로 Access Token과 Refresh Token을 발급한다. 본인 확인 방법과 상관없이 모든 로그인과 재발급이 함께 쓴다.
 * 트랜잭션은 부르는 서비스가 연다. 여기에 @Transactional을 붙이면 예외가 났을 때 서비스가 저장하려던 값까지 취소될 수 있다.
 */
@Component
@RequiredArgsConstructor
public class TokenIssuer {

	/** Refresh Token 유효 기간(B1) */
	private static final Duration REFRESH_TOKEN_VALIDITY = Duration.ofDays(14);

	private final MemberRepository memberRepository;
	private final AccessTokenProvider accessTokenProvider;
	private final RefreshTokenGenerator refreshTokenGenerator;
	private final RefreshTokenStore refreshTokenStore;

	/** 역할은 항상 DB에서 읽는다. 그래서 판매자 승인처럼 바뀐 권한이 재발급할 때 바로 반영된다. */
	public IssuedTokens issueTokens(Long memberId) {
		Member member = getActiveMember(memberId);
		String accessToken = accessTokenProvider.create(member.getId(), member.getRole());
		String refreshToken = refreshTokenGenerator.generate();
		saveRefreshToken(member, refreshToken);
		return new IssuedTokens(
			member.getId(),
			member.getRole(),
			accessToken,
			refreshToken,
			AccessTokenProvider.VALIDITY.toSeconds()
		);
	}

	/** 정지나 탈퇴에 맞는 응답은 부르는 쪽이 먼저 정한다. 여기서 걸리면 확인을 빠뜨린 코드 오류다. */
	private Member getActiveMember(Long memberId) {
		Member member = memberRepository.findById(memberId)
			.orElseThrow(() -> new IllegalStateException("토큰을 발급할 회원이 없습니다. memberId=" + memberId));
		if (member.getStatus() != MemberStatus.ACTIVE) {
			throw new IllegalStateException("ACTIVE가 아닌 회원에게 토큰을 발급할 수 없습니다. memberId=" + memberId);
		}
		return member;
	}

	private void saveRefreshToken(Member member, String refreshToken) {
		refreshTokenStore.save(MemberRefreshToken.builder()
			.member(member)
			.tokenHash(refreshTokenGenerator.hash(refreshToken))
			.expiresAt(LocalDateTime.now().plus(REFRESH_TOKEN_VALIDITY))
			.build());
	}

}
