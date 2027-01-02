package com.hgd.wedding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;
import com.hgd.wedding.member.presentation.MemberExceptionHandler;
import com.hgd.wedding.member.presentation.MemberPortExceptionHandler;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/** 회원이 아닌 도메인의 컨트롤러에서 난 회원 예외도 팀 공통 실패 응답으로 나가는지 확인한다. 회원 패키지 밖이어야 해서 여기에 둔다. */
class MemberPortExceptionHandlerTests {

	private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new FakeOtherDomainController())
		.setControllerAdvice(
			new FakeOtherDomainExceptionHandler(),
			new MemberExceptionHandler(),
			new MemberPortExceptionHandler()
		)
		.build();

	@Test
	void 테스트용_컨트롤러는_회원_패키지_밖에_있다() {
		assertThat(FakeOtherDomainController.class.getPackageName()).doesNotStartWith("com.hgd.wedding.member");
	}

	@Test
	void 없는_회원이면_404와_팀_실패_형식으로_응답한다() throws Exception {
		mockMvc.perform(get("/test/member-error/MEMBER_NOT_FOUND"))
			.andExpect(status().isNotFound())
			.andExpect(content().json("""
				{
					"success": false,
					"error": { "code": "MEMBER_NOT_FOUND", "message": "회원을 찾을 수 없습니다." }
				}
				"""))
			.andExpect(jsonPath("$.data").doesNotExist())
			.andExpect(jsonPath("$.error.details").doesNotExist());
	}

	@Test
	void 정지되거나_탈퇴한_회원이면_403으로_응답한다() throws Exception {
		mockMvc.perform(get("/test/member-error/MEMBER_NOT_ACTIVE"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error.code").value("MEMBER_NOT_ACTIVE"));
	}

	@Test
	void 회원_예외가_아니면_그_도메인의_처리에_맡긴다() throws Exception {
		mockMvc.perform(get("/test/other-error"))
			.andExpect(status().isInternalServerError())
			.andExpect(content().string("other-domain"));
	}

	/** 부르는 쪽이 알아야 할 동작이라 남겨 둔다. 자기 에러 코드로 응답하려면 회원 예외를 원인으로 넣지 않아야 한다. */
	@Test
	void 회원_예외를_원인으로_감싸도_회원_에러_코드로_응답한다() throws Exception {
		mockMvc.perform(get("/test/wrapped-error"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.error.code").value("MEMBER_NOT_ACTIVE"));
	}

	/** MemberPortExceptionHandler가 필요한 이유. 이것이 없으면 예외가 처리되지 않고 그대로 나온다. */
	@Test
	void 기존_회원_예외_처리만으로는_다른_도메인의_예외를_처리하지_못한다() {
		MockMvc withoutPortHandler = MockMvcBuilders.standaloneSetup(new FakeOtherDomainController())
			.setControllerAdvice(new MemberExceptionHandler())
			.build();

		assertThatThrownBy(() -> withoutPortHandler.perform(get("/test/member-error/MEMBER_NOT_FOUND")))
			.hasCauseInstanceOf(MemberException.class);
	}

	/** 회원 예외를 일부러 내는 다른 도메인의 컨트롤러 */
	@RestController
	static class FakeOtherDomainController {

		@GetMapping("/test/member-error/{errorCode}")
		void throwMemberError(@PathVariable("errorCode") MemberErrorCode errorCode) {
			throw new MemberException(errorCode);
		}

		@GetMapping("/test/other-error")
		void throwOtherError() {
			throw new IllegalStateException("다른 도메인의 오류");
		}

		@GetMapping("/test/wrapped-error")
		void throwWrappedError() {
			throw new IllegalStateException("감싼 오류", new MemberException(MemberErrorCode.MEMBER_NOT_ACTIVE));
		}

	}

	/** 나중에 다른 도메인에 생길 수 있는, 모든 예외를 잡는 처리 */
	@RestControllerAdvice
	static class FakeOtherDomainExceptionHandler {

		@ExceptionHandler(Exception.class)
		ResponseEntity<String> handleAll() {
			return ResponseEntity.internalServerError().body("other-domain");
		}

	}

}
