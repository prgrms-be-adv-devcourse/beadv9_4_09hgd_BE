package com.hgd.wedding.member.presentation;

import com.hgd.wedding.member.exception.MemberErrorCode;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

/**
 * 실패 응답의 error 부분.
 *
 * @param code 에러 코드. MemberErrorCode의 이름과 같다
 * @param message 사용자에게 보여 줄 메시지
 * @param details 항목별 사유. 없으면 빈 목록이고 응답에서 빠진다
 */
public record MemberErrorResponse(
	String code,
	String message,
	@JsonInclude(JsonInclude.Include.NON_EMPTY) List<MemberFieldError> details
) {

	public static MemberErrorResponse of(MemberErrorCode errorCode) {
		return of(errorCode, List.of());
	}

	public static MemberErrorResponse of(MemberErrorCode errorCode, List<MemberFieldError> details) {
		return new MemberErrorResponse(errorCode.name(), errorCode.getMessage(), details);
	}

}
