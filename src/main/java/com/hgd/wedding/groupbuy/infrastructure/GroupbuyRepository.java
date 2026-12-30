package com.hgd.wedding.groupbuy.infrastructure;

import com.hgd.wedding.groupbuy.domain.Groupbuy;
import com.hgd.wedding.groupbuy.domain.GroupbuyStatus;

import java.util.Collection;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface GroupbuyRepository extends JpaRepository<Groupbuy, Long> {

	boolean existsByProductIdAndStatusIn(Long productId, Collection<GroupbuyStatus> statuses);

	@Query("select distinct g.productId from Groupbuy g where g.status = :status and g.productId in :productIds")
	List<Long> findProductIdsByStatusAndProductIdIn(GroupbuyStatus status, Collection<Long> productIds);

	@Query("select distinct g.productId from Groupbuy g where g.status = :status")
	List<Long> findProductIdsByStatus(GroupbuyStatus status);

}
