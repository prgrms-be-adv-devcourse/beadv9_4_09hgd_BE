package com.hgd.wedding.member.infrastructure;

import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRole;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 로컬에서 로그인을 확인할 테스트 계정을 역할마다 하나씩 만든다. local이 아닌 환경에서는 실행되지 않는다.
 * 비밀번호는 환경 변수 LOCAL_TEST_ACCOUNT_PASSWORD로만 받으며, 값이 없으면 만들지 않는다.
 */
@Slf4j
@Component
@Profile("local")
public class LocalTestAccountInitializer implements ApplicationRunner {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;
	private final String password;

	public LocalTestAccountInitializer(
		MemberRepository memberRepository,
		PasswordEncoder passwordEncoder,
		@Value("${LOCAL_TEST_ACCOUNT_PASSWORD:}") String password
	) {
		this.memberRepository = memberRepository;
		this.passwordEncoder = passwordEncoder;
		this.password = password;
	}

	@Override
	public void run(ApplicationArguments arguments) {
		if (password.isBlank()) {
			log.info("LOCAL_TEST_ACCOUNT_PASSWORD가 없어 로컬 테스트 계정을 만들지 않습니다.");
			return;
		}
		createIfAbsent("member@local.test", "테스트구매자", MemberRole.MEMBER);
		createIfAbsent("seller@local.test", "테스트판매자", MemberRole.SELLER);
		createIfAbsent("admin@local.test", "테스트관리자", MemberRole.ADMIN);
	}

	/** 이미 있는 계정은 비밀번호도 바꾸지 않는다. */
	private void createIfAbsent(String email, String name, MemberRole role) {
		if (memberRepository.existsByEmail(email)) {
			return;
		}
		memberRepository.save(Member.builder()
			.email(email)
			.passwordHash(passwordEncoder.encode(password))
			.name(name)
			.nickname(name)
			.role(role)
			.build());
		log.info("로컬 테스트 계정을 만들었습니다. email={}, role={}", email, role);
	}

}
