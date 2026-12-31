package com.hgd.wedding.member.domain;

import com.hgd.wedding.common.domain.BaseEntity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.LocalDateTime;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import org.hibernate.annotations.ColumnDefault;

/** 판매자 프로필(입점 신청·업체 정보). */
@Entity
@Table(
	name = "seller_profile",
	schema = "member",
	uniqueConstraints = {
		@UniqueConstraint(name = "uk_seller_profile_member_id", columnNames = "member_id"),
		@UniqueConstraint(name = "uk_seller_profile_business_registration_number", columnNames = "business_registration_number")
	},
	indexes = @Index(name = "idx_seller_profile_status_applied_at", columnList = "status, applied_at")
)
@Getter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor(access = AccessLevel.PRIVATE)
public class SellerProfile extends BaseEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@OneToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "member_id", nullable = false)
	private Member member;

	@Column(nullable = false, length = 100)
	private String sellerName;

	@Column(nullable = false, length = 100)
	private String representativeName;

	@Column(nullable = false, length = 20)
	private String businessRegistrationNumber;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 30)
	private SellerProfileBusinessCategory businessCategory;

	/** 업체 연락처. AES-256 암호문을 담을 수 있는 길이로 둔다. */
	@Column(nullable = false, length = 255)
	private String contactPhoneNumber;

	@Column(nullable = false)
	private String address;

	@Column(columnDefinition = "text")
	private String description;

	private String businessRegistrationFileUrl;

	@Builder.Default
	@Enumerated(EnumType.STRING)
	@ColumnDefault("'PENDING'")
	@Column(nullable = false, length = 30)
	private SellerProfileStatus status = SellerProfileStatus.PENDING;

	@Column(columnDefinition = "text")
	private String rejectionReason;

	@Column(nullable = false)
	private LocalDateTime appliedAt;

	private LocalDateTime reviewedAt;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "reviewer_member_id")
	private Member reviewerMember;

}
