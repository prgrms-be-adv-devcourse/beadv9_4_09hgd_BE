-- 같은 슬롯에 취소되지 않은 예약은 1개
CREATE UNIQUE INDEX IF NOT EXISTS uk_reservation_slot_id_active
    ON reservation.reservation (slot_id) WHERE status <> 'CANCELED';

-- 대기 중인 일정 변경 요청은 예약마다 1개
CREATE UNIQUE INDEX IF NOT EXISTS uk_reservation_schedule_change_requested
    ON reservation.reservation_schedule_change (reservation_id) WHERE status = 'REQUESTED';

-- 실패하지 않은 지급은 정산서마다 1개
CREATE UNIQUE INDEX IF NOT EXISTS uk_settlement_payout_active
    ON settlement.settlement_payout (settlement_id) WHERE status <> 'FAILED';

-- 같은 공구에 취소되지 않은 참여는 회원마다 1개 (취소하면 다시 참여할 수 있음)
-- ddl-auto는 옛 제약을 지우지 않으므로 이미 만든 로컬 DB에서는 여기서 지운다.
ALTER TABLE groupbuy.groupbuy_participation
    DROP CONSTRAINT IF EXISTS uk_groupbuy_participation_groupbuy_id_member_id;
CREATE UNIQUE INDEX IF NOT EXISTS uk_groupbuy_participation_groupbuy_id_member_id_active
    ON groupbuy.groupbuy_participation (groupbuy_id, member_id) WHERE status <> 'CANCELED';

-- 끝나지 않은 공구(오픈 전, 모집 중, 마감 처리 중)는 상품마다 1개. 끝나면 다시 열 수 있음
CREATE UNIQUE INDEX IF NOT EXISTS uk_groupbuy_product_id_active
    ON groupbuy.groupbuy (product_id) WHERE status IN ('SCHEDULED', 'RECRUITING', 'CLOSING');
