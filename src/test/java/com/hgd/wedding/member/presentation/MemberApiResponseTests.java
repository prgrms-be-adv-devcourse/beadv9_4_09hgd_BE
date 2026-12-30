package com.hgd.wedding.member.presentation;

import static org.assertj.core.api.Assertions.assertThat;

import com.hgd.wedding.member.exception.MemberErrorCode;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

/** 회원 응답의 JSON이 팀 공통 형식(docs/ARCHITECTURE.md 5장)과 같은지 확인한다. */
class MemberApiResponseTests {

	private final JsonMapper jsonMapper = JsonMapper.builder().build();

	@Test
	void 성공_응답에는_success와_data만_있다() {
		MemberApiResponse<Map<String, Object>> response = MemberApiResponse.ok(
			Map.of("email", "test@example.com", "isAvailable", false)
		);

		assertJson(response, """
			{
			  "success": true,
			  "data": { "email": "test@example.com", "isAvailable": false }
			}
			""");
	}

	@Test
	void 결과가_0건이어도_data는_빈_배열로_나간다() {
		MemberApiResponse<List<String>> response = MemberApiResponse.ok(List.of());

		assertJson(response, """
			{ "success": true, "data": [] }
			""");
	}

	@Test
	void details가_없는_실패_응답에는_code와_message만_있다() {
		MemberApiResponse<Void> response = MemberApiResponse.fail(MemberErrorResponse.of(MemberErrorCode.FORBIDDEN));

		assertJson(response, """
			{
			  "success": false,
			  "error": { "code": "FORBIDDEN", "message": "접근 권한이 없습니다." }
			}
			""");
	}

	@Test
	void 입력값_오류는_details에_필드와_사유가_나간다() {
		MemberApiResponse<Void> response = MemberApiResponse.fail(MemberErrorResponse.of(
			MemberErrorCode.INVALID_INPUT,
			List.of(new MemberFieldError("email", "이메일 형식이 아닙니다."))
		));

		assertJson(response, """
			{
			  "success": false,
			  "error": {
			    "code": "INVALID_INPUT",
			    "message": "입력값이 올바르지 않습니다.",
			    "details": [{ "field": "email", "reason": "이메일 형식이 아닙니다." }]
			  }
			}
			""");
	}

	/** 필드가 더 나가는 것도 잡으려고 JSON 전체를 비교한다. */
	private void assertJson(MemberApiResponse<?> response, String expected) {
		String actual = jsonMapper.writeValueAsString(response);
		assertThat(jsonMapper.readTree(actual)).isEqualTo(jsonMapper.readTree(expected));
	}

}
