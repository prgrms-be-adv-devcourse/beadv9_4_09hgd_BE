package com.hgd.wedding.member.presentation;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * 이메일 로그인 요청. 비밀번호 길이와 형식은 가입할 때의 규칙이라 여기서는 검사하지 않는다.
 *
 * @param email 이메일
 * @param password 비밀번호 원문
 */
public record LoginRequest(
	@NotBlank(message = "이메일을 입력해 주세요.")
	@Email(message = "이메일 형식이 올바르지 않습니다.")
	String email,

	@NotBlank(message = "비밀번호를 입력해 주세요.")
	String password
) {

	/** 이메일과 비밀번호가 로그에 남지 않게 가린다. */
	@Override
	public String toString() {
		return "LoginRequest[email=***, password=***]";
	}

}
