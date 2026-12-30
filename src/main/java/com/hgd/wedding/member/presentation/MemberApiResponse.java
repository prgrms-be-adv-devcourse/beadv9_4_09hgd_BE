package com.hgd.wedding.member.presentation;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * 회원 API의 공통 응답. 성공이면 data, 실패면 error만 응답에 넣는다.
 * 돌려줄 데이터가 없는 API는 이 클래스를 쓰지 않고 본문 없이 204로 응답한다.
 *
 * @param success 성공 여부
 * @param data 성공했을 때 돌려줄 값. 실패면 null
 * @param error 실패했을 때의 에러 정보. 성공이면 null
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record MemberApiResponse<T>(boolean success, T data, MemberErrorResponse error) {

	public static <T> MemberApiResponse<T> ok(T data) {
		return new MemberApiResponse<>(true, data, null);
	}

	public static MemberApiResponse<Void> fail(MemberErrorResponse error) {
		return new MemberApiResponse<>(false, null, error);
	}

}
