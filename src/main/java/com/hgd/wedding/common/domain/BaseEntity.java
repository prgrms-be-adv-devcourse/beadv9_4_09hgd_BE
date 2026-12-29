package com.hgd.wedding.common.domain;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;

import java.time.LocalDateTime;

import lombok.Getter;

import org.springframework.data.annotation.LastModifiedDate;

/** 생성 시각과 수정 시각이 있는 테이블의 공통 컬럼. */
@Getter
@MappedSuperclass
public abstract class BaseEntity extends BaseCreatedEntity {

	@LastModifiedDate
	@Column(nullable = false)
	private LocalDateTime updatedAt;

}
