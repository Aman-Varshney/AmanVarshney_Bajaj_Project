package com.mms.productionservice.repository;

import com.mms.productionservice.entity.WorkOrder;
import com.mms.productionservice.entity.WorkOrderStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {

    boolean existsByWorkOrderNumber(String workOrderNumber);

    List<WorkOrder> findByStatus(WorkOrderStatus status);

    List<WorkOrder> findByProductId(Long productId);
}

