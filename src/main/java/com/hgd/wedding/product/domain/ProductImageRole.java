package com.hgd.wedding.product.domain;

public enum ProductImageRole {

	/** 대표 이미지. 상품당 1장, 필수 */
	THUMBNAIL,
	/** 상세 설명 이미지. 1장 이상, 필수 */
	DETAIL,
	/** 상품 화보. 선택 */
	GALLERY

}
