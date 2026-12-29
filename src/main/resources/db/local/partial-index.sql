-- 같은 슬롯에 취소되지 않은 예약은 1개
CREATE UNIQUE INDEX IF NOT EXISTS uk_reservation_slot_id_active
    ON reservation.reservation (slot_id) WHERE status <> 'CANCELED';

-- 대기 중인 일정 변경 요청은 예약마다 1개
CREATE UNIQUE INDEX IF NOT EXISTS uk_reservation_schedule_change_requested
    ON reservation.reservation_schedule_change (reservation_id) WHERE status = 'REQUESTED';

-- 실패하지 않은 지급은 정산서마다 1개
CREATE UNIQUE INDEX IF NOT EXISTS uk_settlement_payout_active
    ON settlement.settlement_payout (settlement_id) WHERE status <> 'FAILED';
