package com.hgd.wedding.member.presentation;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.hgd.wedding.WeddingApplication;
import com.hgd.wedding.member.exception.MemberErrorCode;
import com.hgd.wedding.member.exception.MemberException;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;

import java.time.LocalDate;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.http.MediaType;
import org.springframework.test.json.JsonCompareMode;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.ControllerAdviceBean;

/** 회원 컨트롤러에서 난 예외가 팀 공통 실패 응답으로 나가는지 확인한다. */
class MemberExceptionHandlerTests {

	private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new FakeMemberController())
		.setControllerAdvice(new MemberExceptionHandler())
		.build();

	private final Logger logger = (Logger) LoggerFactory.getLogger(MemberExceptionHandler.class);
	private final ListAppender<ILoggingEvent> logs = new ListAppender<>();

	@BeforeEach
	void startCapturingLogs() {
		logs.start();
		logger.addAppender(logs);
	}

	@AfterEach
	void stopCapturingLogs() {
		logger.detachAppender(logs);
	}

	@Test
	void 회원_예외는_담긴_에러_코드대로_응답한다() throws Exception {
		mockMvc.perform(get("/test/forbidden"))
			.andExpect(status().isForbidden())
			.andExpect(jsonPath("$.success").value(false))
			.andExpect(jsonPath("$.error.code").value("FORBIDDEN"))
			.andExpect(jsonPath("$.error.details").doesNotExist());
	}

	@Test
	void JSON_본문의_값이_틀리면_details에_필드와_사유를_담는다() throws Exception {
		mockMvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{\"email\": \"abc\"}"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details[0].field").value("email"))
			.andExpect(jsonPath("$.error.details[0].reason").value("이메일 형식이 아닙니다."));
	}

	@Test
	void 파라미터의_값이_틀리면_details에_이름과_사유를_담는다() throws Exception {
		mockMvc.perform(get("/test/parameter").param("email", "abc"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details[0].field").value("email"))
			.andExpect(jsonPath("$.error.details[0].reason").value("이메일 형식이 아닙니다."));
	}

	@Test
	void 필수_파라미터가_없으면_details에_이름을_담는다() throws Exception {
		mockMvc.perform(get("/test/parameter"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details[0].field").value("email"))
			.andExpect(jsonPath("$.error.details[0].reason").value("필수 값입니다."));
	}

	@Test
	void 숫자_자리에_글자를_넣으면_details에_이름을_담는다() throws Exception {
		mockMvc.perform(get("/test/members/abc"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details[0].field").value("id"))
			.andExpect(jsonPath("$.error.details[0].reason").value("형식이 올바르지 않습니다."));
	}

	/** Spring 기본 문구를 그대로 내보내면 입력한 값과 자바 클래스 이름이 응답에 드러난다. */
	@Test
	void 객체로_받는_쿼리_값의_형식이_틀려도_입력값과_클래스_이름은_나가지_않는다() throws Exception {
		mockMvc.perform(get("/test/search").param("from", "01012345678"))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details[0].field").value("from"))
			.andExpect(jsonPath("$.error.details[0].reason").value("형식이 올바르지 않습니다."))
			.andExpect(content().string(not(containsString("01012345678"))))
			.andExpect(content().string(not(containsString("java"))));
	}

	@Test
	void JSON을_읽지_못하면_details_없이_400으로_응답한다() throws Exception {
		mockMvc.perform(post("/test/body").contentType(MediaType.APPLICATION_JSON).content("{\"email\": "))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.error.code").value("INVALID_INPUT"))
			.andExpect(jsonPath("$.error.details").doesNotExist());
	}

	@Test
	void 예상하지_못한_오류는_정해진_문구만_담아_500으로_응답한다() throws Exception {
		mockMvc.perform(get("/test/unexpected"))
			.andExpect(status().isInternalServerError())
			.andExpect(content().json("""
				{
				  "success": false,
				  "error": { "code": "INTERNAL_SERVER_ERROR", "message": "서버 오류가 발생했습니다." }
				}
				""", JsonCompareMode.STRICT));
	}

	/** 원인을 찾을 수 있을 만큼은 남기되, 예외 메시지에 섞인 개인정보와 토큰은 남기지 않아야 한다. */
	@Test
	void 예상하지_못한_오류의_로그에는_종류와_위치만_남고_메시지는_남지_않는다() throws Exception {
		mockMvc.perform(get("/test/unexpected"));

		assertThat(logs.list).hasSize(1);
		ILoggingEvent log = logs.list.getFirst();
		assertThat(log.getFormattedMessage())
			.contains(IllegalStateException.class.getName(), IllegalArgumentException.class.getName())
			.contains("FakeMemberController.unexpected")
			.doesNotContain("test@example.com", "secret-token");
		assertThat(log.getThrowableProxy()).isNull();
	}

	@Test
	void Spring이_상태를_정해_둔_예외는_500으로_바꾸지_않는다() throws Exception {
		mockMvc.perform(post("/test/body").contentType(MediaType.TEXT_PLAIN).content("abc"))
			.andExpect(status().isUnsupportedMediaType());

		assertThat(logs.list).isEmpty();
	}

	@Test
	void 회원_패키지의_컨트롤러에만_적용된다() {
		try (var context = new AnnotationConfigApplicationContext(MemberExceptionHandler.class)) {
			ControllerAdviceBean advice = ControllerAdviceBean.findAnnotatedBeans(context).getFirst();

			assertThat(advice.isApplicableToBeanType(FakeMemberController.class)).isTrue();
			assertThat(advice.isApplicableToBeanType(WeddingApplication.class)).isFalse();
		}
	}

	/** 예외를 일부러 내는 테스트용 컨트롤러 */
	@RestController
	static class FakeMemberController {

		@GetMapping("/test/forbidden")
		void forbidden() {
			throw new MemberException(MemberErrorCode.FORBIDDEN);
		}

		@PostMapping("/test/body")
		void body(@Valid @RequestBody EmailRequest request) {
		}

		@GetMapping("/test/parameter")
		void parameter(@RequestParam @Email(message = "이메일 형식이 아닙니다.") String email) {
		}

		@GetMapping("/test/members/{id}")
		void member(@PathVariable Long id) {
		}

		@GetMapping("/test/search")
		void search(SearchRequest request) {
		}

		@GetMapping("/test/unexpected")
		void unexpected() {
			throw new IllegalStateException(
				"token=secret-token",
				new IllegalArgumentException("Key (email)=(test@example.com) already exists")
			);
		}

	}

	record EmailRequest(@Email(message = "이메일 형식이 아닙니다.") String email) {
	}

	record SearchRequest(LocalDate from) {
	}

}
