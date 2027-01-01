package com.hgd.wedding.member.application;

import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberStatus;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.infrastructure.MemberRepository;
import com.hgd.wedding.member.infrastructure.SellerProfileRepository;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 이메일 로그인. 비밀번호로 본인을 확인하고, 토큰 발급은 TokenIssuer에 맡긴다. */
@Service
public class EmailLoginService {

	private final MemberRepository memberRepository;
	private final SellerProfileRepository sellerProfileRepository;
	private final PasswordEncoder passwordEncoder;
	private final TokenIssuer tokenIssuer;

	/** 회원이 없을 때 비교할 가짜 해시. 응답 시간으로 가입 여부를 알아내기 어렵게 한다(F5). */
	private final String dummyPasswordHash;

	public EmailLoginService(
		MemberRepository memberRepository,
		SellerProfileRepository sellerProfileRepository,
		PasswordEncoder passwordEncoder,
		TokenIssuer tokenIssuer
	) {
		this.memberRepository = memberRepository;
		this.sellerProfileRepository = sellerProfileRepository;
		this.passwordEncoder = passwordEncoder;
		this.tokenIssuer = tokenIssuer;
		this.dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());
	}

	/** 로그인에 실패해 예외가 나가도 실패 횟수와 잠금은 저장되어야 하므로, MemberException에는 롤백하지 않는다. */
	@Transactional(noRollbackFor = MemberException.class)
	public LoginResult login(String email, String password) {
		Member member = memberRepository.findWithLockByEmail(email).orElse(null);
		if (member == null || member.getStatus() == MemberStatus.WITHDRAWN) {
			passwordEncoder.matches(password, dummyPasswordHash);
			throw new MemberException(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
		}

		// 잠금을 기다린 시간까지 반영되도록, 현재 시각은 회원을 잠근 뒤에 읽는다.
		LocalDateTime now = LocalDateTime.now();
		validatePassword(member, password, now);
		validateNotSuspended(member);

		member.recordLoginSuccess(now);
		IssuedTokens tokens = tokenIssuer.issueTokens(member.getId());
		return new LoginResult(
			tokens,
			member.getEmail(),
			member.getName(),
			sellerProfileRepository.findStatusByMemberId(member.getId()).orElse(null)
		);
	}

	/** 잠긴 동안은 비밀번호를 비교하지 않고 거부한다. 5번째 실패에는 바로 잠겼다고 알린다(A6). */
	private void validatePassword(Member member, String password, LocalDateTime now) {
		if (member.isLoginLocked(now)) {
			throw new MemberException(MemberErrorCode.AUTH_LOGIN_TEMPORARILY_LOCKED);
		}
		if (passwordEncoder.matches(password, member.getPasswordHash())) {
			return;
		}
		member.recordLoginFailure(now);
		if (member.isLoginLocked(now)) {
			throw new MemberException(MemberErrorCode.AUTH_LOGIN_TEMPORARILY_LOCKED);
		}
		throw new MemberException(MemberErrorCode.AUTH_INVALID_CREDENTIALS);
	}

	/** 비밀번호를 확인한 뒤에 부른다. 먼저 확인하면 비밀번호를 모르는 사람도 정지된 회원인지 알 수 있다(F5). */
	private void validateNotSuspended(Member member) {
		if (member.getStatus() == MemberStatus.SUSPENDED) {
			throw new MemberException(MemberErrorCode.MEMBER_SUSPENDED);
		}
	}

}
