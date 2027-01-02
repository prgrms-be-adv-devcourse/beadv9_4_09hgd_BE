package com.hgd.wedding.member.api;

import java.math.BigDecimal;

/**
 * 업체의 위약금 규정 구간 하나(D7, D8). 이용일까지 남은 날이 daysBefore 이상인 구간 중 가장 긴 구간의 비율을 쓴다.
 * 가장 짧은 구간보다 덜 남으면 위약금은 100%다(D10).
 *
 * @param daysBefore 이용일까지 남은 날
 * @param penaltyRate 위약금 비율(%). 0~100이며 50%는 0.5가 아니라 50이다
 */
public record SellerRefundPolicy(int daysBefore, BigDecimal penaltyRate) {
}
