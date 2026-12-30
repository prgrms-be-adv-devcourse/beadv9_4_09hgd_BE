package com.hgd.wedding;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.hgd.wedding.groupbuy.domain.Groupbuy;
import com.hgd.wedding.groupbuy.domain.GroupbuyParticipation;
import com.hgd.wedding.groupbuy.domain.GroupbuyParticipationStatus;
import com.hgd.wedding.groupbuy.domain.GroupbuyStatus;
import com.hgd.wedding.member.domain.Member;
import com.hgd.wedding.member.domain.MemberRole;
import com.hgd.wedding.order.domain.OrderItemType;
import com.hgd.wedding.order.domain.Order;
import com.hgd.wedding.order.domain.OrderItem;
import com.hgd.wedding.order.domain.OrderStatus;
import com.hgd.wedding.order.domain.SubOrder;
import com.hgd.wedding.order.domain.SubOrderStatus;
import com.hgd.wedding.payment.domain.PaymentHold;
import com.hgd.wedding.payment.domain.PaymentHoldStatus;
import com.hgd.wedding.payment.domain.PaymentRequest;
import com.hgd.wedding.payment.domain.PaymentRequestStatus;
import com.hgd.wedding.payment.domain.PaymentRequestType;
import com.hgd.wedding.payment.domain.Wallet;
import com.hgd.wedding.reservation.domain.Reservation;
import com.hgd.wedding.reservation.domain.ReservationStatus;
import com.hgd.wedding.reservation.domain.Slot;
import com.hgd.wedding.reservation.domain.SlotHold;
import com.hgd.wedding.reservation.domain.SlotHoldStatus;
import com.hgd.wedding.reservation.domain.SlotStatus;

import jakarta.persistence.EntityManager;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class EntityMappingTests {

	private static final LocalDateTime NOW = LocalDateTime.of(2027, 1, 1, 10, 0);

	@Autowired
	private EntityManager em;

	@Test
	void 저장하면_생성_시각과_기본값이_채워진다() {
		Member member = Member.builder().email("a@example.com").name("회원").build();

		em.persist(member);
		em.flush();
		em.clear();

		Member found = em.find(Member.class, member.getId());
		assertThat(found.getCreatedAt()).isNotNull();
		assertThat(found.getUpdatedAt()).isNotNull();
		assertThat(found.getRole()).isEqualTo(MemberRole.MEMBER);
	}

	@Test
	void 같은_슬롯에_유효한_예약은_하나만_저장된다() {
		Slot slot = saveSlot();
		saveReservation(slot, 1L, ReservationStatus.CONFIRMED);

		assertThatThrownBy(() -> saveReservation(slot, 2L, ReservationStatus.CONFIRMED))
			.isInstanceOf(ConstraintViolationException.class);
	}

	@Test
	void 취소된_예약의_슬롯은_다시_예약할_수_있다() {
		Slot slot = saveSlot();
		saveReservation(slot, 1L, ReservationStatus.CANCELED);

		Reservation reservation = saveReservation(slot, 2L, ReservationStatus.CONFIRMED);

		assertThat(reservation.getId()).isNotNull();
	}

	@Test
	void 같은_공구에_유효한_참여는_회원마다_하나만_저장된다() {
		Groupbuy groupbuy = saveGroupbuy();
		saveParticipation(groupbuy, 1L, GroupbuyParticipationStatus.JOINED);

		assertThatThrownBy(() -> saveParticipation(groupbuy, 2L, GroupbuyParticipationStatus.JOINED))
			.isInstanceOf(ConstraintViolationException.class);
	}

	@Test
	void 취소한_공구에_다시_참여할_수_있다() {
		Groupbuy groupbuy = saveGroupbuy();
		saveParticipation(groupbuy, 1L, GroupbuyParticipationStatus.CANCELED);

		GroupbuyParticipation participation = saveParticipation(groupbuy, 2L, GroupbuyParticipationStatus.JOINED);

		assertThat(participation.getId()).isNotNull();
	}

	@Test
	void 결제_전에_주문서와_하위_주문을_저장하고_그_ID로_선점하고_홀딩한다() {
		Order order = Order.builder()
			.memberId(1L)
			.status(OrderStatus.HELD)
			.totalAmount(1_000_000)
			.expiresAt(NOW.plusMinutes(15))
			.build();
		em.persist(order);
		Slot slot = saveSlot();
		OrderItem item = OrderItem.builder()
			.order(order)
			.cartItemId(1L)
			.itemType(OrderItemType.NORMAL)
			.productId(1L)
			.sellerId(1L)
			.sellerNameSnapshot("하객단 스튜디오")
			.productNameSnapshot("스튜디오 촬영")
			.priceAmountSnapshot(1_000_000)
			.feeRateSnapshot(new BigDecimal("5.00"))
			.slotId(slot.getId())
			.slotStartAtSnapshot(NOW)
			.build();
		em.persist(item);

		SubOrder subOrder = SubOrder.builder()
			.orderItem(item)
			.order(order)
			.itemType(OrderItemType.NORMAL)
			.memberId(1L)
			.sellerId(1L)
			.sellerNameSnapshot("하객단 스튜디오")
			.productId(1L)
			.productNameSnapshot("스튜디오 촬영")
			.amount(1_000_000)
			.feeRateSnapshot(new BigDecimal("5.00"))
			.slotStartAtSnapshot(NOW)
			.status(SubOrderStatus.PENDING_PAYMENT)
			.build();
		em.persist(subOrder);

		SlotHold slotHold = saveSlotHold(slot, item.getId());
		Wallet wallet = Wallet.builder().memberId(1L).build();
		em.persist(wallet);
		PaymentHold hold = PaymentHold.builder()
			.wallet(wallet)
			.orderId(order.getId())
			.subOrderId(subOrder.getId())
			.sellerId(1L)
			.amount(1_000_000)
			.status(PaymentHoldStatus.HELD)
			.build();
		em.persist(hold);
		em.flush();

		assertThat(item.getSlotHoldId()).isNull();
		assertThat(slotHold.getOrderItemId()).isEqualTo(item.getId());
		assertThat(subOrder.getReservationId()).isNull();
		assertThat(hold.getSubOrderId()).isEqualTo(subOrder.getId());
		assertThat(em.createQuery("select s from SubOrder s join s.order o where o.memberId = 1", SubOrder.class)
			.getResultList()).hasSize(1);
		assertThat(em.createQuery("select o from Order o where o.status = :status", Order.class)
			.setParameter("status", OrderStatus.HELD)
			.getResultList()).containsExactly(order);
	}

	@Test
	void 결제_요청의_응답은_JSON으로_저장된다() {
		PaymentRequest request = PaymentRequest.builder()
			.idempotencyKey("hold:100")
			.type(PaymentRequestType.HOLD)
			.requestHash("hash")
			.status(PaymentRequestStatus.SUCCEEDED)
			.response("{\"holdId\":1}")
			.build();

		em.persist(request);
		em.flush();

		Object holdId = em.createNativeQuery("select response ->> 'holdId' from payment.payment_request where id = :id")
			.setParameter("id", request.getId())
			.getSingleResult();
		assertThat(holdId).isEqualTo("1");
	}

	@Test
	void 모든_테이블은_도메인_패키지에_맞는_스키마에_있다() {
		String basePackage = WeddingApplication.class.getPackageName() + ".";

		assertThat(em.getMetamodel().getEntities()).isNotEmpty().allSatisfy(entity -> {
			String domain = entity.getJavaType().getPackageName().substring(basePackage.length()).split("\\.")[0];
			// order는 SQL 예약어라 스키마 이름만 orders로 쓴다.
			String schema = domain.equals("order") ? "orders" : domain;
			assertThat(entity.getJavaType().getAnnotation(Table.class).schema()).isEqualTo(schema);
		});
	}

	private Groupbuy saveGroupbuy() {
		Groupbuy groupbuy = Groupbuy.builder()
			.productId(1L)
			.sellerId(1L)
			.groupbuyPriceAmount(900_000)
			.openAt(NOW)
			.closeAt(NOW.plusDays(7))
			.useStartDate(LocalDate.of(2027, 5, 1))
			.useEndDate(LocalDate.of(2027, 6, 30))
			.status(GroupbuyStatus.RECRUITING)
			.build();
		em.persist(groupbuy);
		return groupbuy;
	}

	private GroupbuyParticipation saveParticipation(Groupbuy groupbuy, Long orderItemId, GroupbuyParticipationStatus status) {
		GroupbuyParticipation participation = GroupbuyParticipation.builder()
			.groupbuy(groupbuy)
			.memberId(1L)
			.orderItemId(orderItemId)
			.reservationId(orderItemId)
			.status(status)
			.joinedAt(NOW)
			.build();
		em.persist(participation);
		em.flush();
		return participation;
	}

	private Slot saveSlot() {
		Slot slot = Slot.builder()
			.productId(1L)
			.sellerId(1L)
			.slotDate(LocalDate.of(2027, 5, 1))
			.startTime(LocalTime.of(10, 0))
			.endTime(LocalTime.of(12, 0))
			.status(SlotStatus.OPEN)
			.build();
		em.persist(slot);
		return slot;
	}

	private SlotHold saveSlotHold(Slot slot, Long orderItemId) {
		SlotHold hold = SlotHold.builder()
			.slot(slot)
			.memberId(1L)
			.orderId(1L)
			.orderItemId(orderItemId)
			.status(SlotHoldStatus.CONVERTED)
			.expiresAt(NOW.plusMinutes(15))
			.build();
		em.persist(hold);
		return hold;
	}

	private Reservation saveReservation(Slot slot, Long orderItemId, ReservationStatus status) {
		SlotHold hold = saveSlotHold(slot, orderItemId);
		Reservation reservation = Reservation.builder()
			.slot(slot)
			.slotHold(hold)
			.memberId(1L)
			.sellerId(1L)
			.productId(1L)
			.orderItemId(orderItemId)
			.status(status)
			.confirmedAt(NOW)
			.build();
		em.persist(reservation);
		em.flush();
		return reservation;
	}

}
