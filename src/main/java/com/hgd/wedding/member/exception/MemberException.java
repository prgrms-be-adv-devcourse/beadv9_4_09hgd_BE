package com.hgd.wedding.member.exception;

import lombok.Getter;

/** 회원 규칙을 어겼을 때 던지는 예외. 개인정보가 섞이지 않게 메시지는 따로 받지 않는다. */
@Getter
public class MemberException extends RuntimeException {

	/** 응답의 상태 코드, code, message를 정하는 에러 코드 */
	private final MemberErrorCode errorCode;

	public MemberException(MemberErrorCode errorCode) {
		super(errorCode.getMessage());
		this.errorCode = errorCode;
	}

}
