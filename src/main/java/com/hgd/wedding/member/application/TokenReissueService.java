package com.hgd.wedding.member.application;

import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRefreshToken;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.infrastructure.MemberRepository;

import java.time.LocalDateTime;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 토큰 재발급. Refresh Token을 새것으로 바꾸고, 이미 바꾼 토큰이 다시 오면 탈취로 의심한다. */
@Service
@RequiredArgsConstructor
public class TokenReissueService {

	private final MemberRepository memberRepository;
	private final RefreshTokenGenerator refreshTokenGenerator;
	private final RefreshTokenStore refreshTokenStore;
	private final TokenIssuer tokenIssuer;

	/** 탈취가 의심되어 토큰을 모두 지운 뒤 예외가 나가도 삭제는 저장되어야 하므로, MemberException에는 롤백하지 않는다. */
	@Transactional(noRollbackFor = MemberException.class)
	public IssuedTokens reissue(String refreshToken) {
		if (refreshToken == null || refreshToken.isBlank()) {
			throw invalidRefreshToken();
		}
		String tokenHash = refreshTokenGenerator.hash(refreshToken);

		// 토큰 상태는 회원을 잠근 뒤에 읽는다. 먼저 읽으면 기다리는 사이 다른 요청이 폐기한 것을 모른다.
		Member member = lockTokenOwner(tokenHash);
		MemberRefreshToken storedToken = refreshTokenStore.findByTokenHash(tokenHash)
			.orElseThrow(this::invalidRefreshToken);

		LocalDateTime now = LocalDateTime.now();
		validateToken(storedToken, member.getId(), now);
		validateMemberStatus(member);

		refreshTokenStore.revoke(storedToken, now);
		return tokenIssuer.issueTokens(member.getId());
	}

	private Member lockTokenOwner(String tokenHash) {
		Long memberId = refreshTokenStore.findMemberIdByTokenHash(tokenHash)
			.orElseThrow(this::invalidRefreshToken);
		return memberRepository.findWithLockById(memberId)
			.orElseThrow(this::invalidRefreshToken);
	}

	/** 폐기를 만료보다 먼저 확인한다. 만료된 옛 토큰이 다시 와도 탈취로 의심하고 회원의 토큰을 모두 지운다. */
	private void validateToken(MemberRefreshToken storedToken, Long memberId, LocalDateTime now) {
		if (storedToken.isRevoked()) {
			refreshTokenStore.deleteAllByMemberId(memberId);
			throw invalidRefreshToken();
		}
		if (storedToken.isExpired(now)) {
			throw invalidRefreshToken();
		}
	}

	/** 탈퇴 회원은 토큰이 잘못된 것과 같은 응답을 보내 탈퇴 여부를 알리지 않는다. */
	private void validateMemberStatus(Member member) {
		if (member.getStatus() == MemberStatus.WITHDRAWN) {
			throw invalidRefreshToken();
		}
		if (member.getStatus() == MemberStatus.SUSPENDED) {
			throw new MemberException(MemberErrorCode.MEMBER_SUSPENDED);
		}
	}

	private MemberException invalidRefreshToken() {
		return new MemberException(MemberErrorCode.AUTH_INVALID_REFRESH_TOKEN);
	}

}
