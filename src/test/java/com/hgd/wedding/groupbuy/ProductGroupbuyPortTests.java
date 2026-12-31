package com.hgd.wedding.groupbuy;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hgd.wedding.TestcontainersConfiguration;
import com.hgd.wedding.groupbuy.domain.Groupbuy;
import com.hgd.wedding.groupbuy.domain.GroupbuyStatus;
import com.hgd.wedding.product.api.ProductGroupbuyPort;

import jakarta.persistence.EntityManager;

import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class ProductGroupbuyPortTests {

	private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 1, 10, 0);

	@Autowired
	private ProductGroupbuyPort productGroupbuyPort;

	@Autowired
	private EntityManager em;

	@ParameterizedTest
	@EnumSource(value = GroupbuyStatus.class, names = {"SCHEDULED", "RECRUITING", "CLOSING"})
	void 끝나지_않은_공구가_있으면_알려_준다(GroupbuyStatus status) {
		saveGroupbuy(10L, status);

		assertThat(productGroupbuyPort.existsActiveGroupbuy(10L)).isTrue();
		assertThat(productGroupbuyPort.existsActiveGroupbuy(11L)).isFalse();
	}

	@ParameterizedTest
	@EnumSource(value = GroupbuyStatus.class, names = {"SUCCEEDED", "FAILED", "CANCELED"})
	void 끝난_공구만_있으면_없다고_알리고_다시_열_수_있다(GroupbuyStatus status) {
		saveGroupbuy(10L, status);

		assertThat(productGroupbuyPort.existsActiveGroupbuy(10L)).isFalse();
		assertThatCode(() -> saveGroupbuy(10L, GroupbuyStatus.SCHEDULED)).doesNotThrowAnyException();
	}

	@ParameterizedTest
	@EnumSource(value = GroupbuyStatus.class, names = {"SCHEDULED", "RECRUITING", "CLOSING"})
	void 끝나지_않은_공구는_상품마다_하나만_저장된다(GroupbuyStatus status) {
		saveGroupbuy(10L, status);

		assertThatThrownBy(() -> saveGroupbuy(10L, GroupbuyStatus.SCHEDULED))
			.isInstanceOf(ConstraintViolationException.class);
	}

	@Test
	void 모집_중인_공구가_있는_상품_ID만_돌려준다() {
		saveGroupbuy(10L, GroupbuyStatus.RECRUITING);
		saveGroupbuy(11L, GroupbuyStatus.SCHEDULED);
		saveGroupbuy(12L, GroupbuyStatus.FAILED);
		saveGroupbuy(13L, GroupbuyStatus.RECRUITING);

		assertThat(productGroupbuyPort.getRecruitingProductIds(List.of(10L, 11L, 12L))).containsExactly(10L);
		assertThat(productGroupbuyPort.getRecruitingProductIds(List.of())).isEmpty();
		assertThat(productGroupbuyPort.getAllRecruitingProductIds()).containsExactlyInAnyOrder(10L, 13L);
	}

	private void saveGroupbuy(Long productId, GroupbuyStatus status) {
		em.persist(Groupbuy.builder()
			.productId(productId)
			.sellerId(1L)
			.groupbuyPriceAmount(990_000)
			.openAt(NOW)
			.closeAt(NOW.plusDays(7))
			.useStartDate(NOW.toLocalDate().plusMonths(2))
			.useEndDate(NOW.toLocalDate().plusMonths(5))
			.status(status)
			.build());
		em.flush();
	}

}
