package com.mms.productionservice.service;

import com.mms.productionservice.entity.WorkOrder;
import com.mms.productionservice.entity.WorkOrderStatus;
import com.mms.productionservice.repository.WorkOrderRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class WorkOrderService {

    private final WorkOrderRepository workOrderRepository;
    private final ProductValidationService productValidationService;

    public WorkOrderService(WorkOrderRepository workOrderRepository,
    		ProductValidationService productValidationService) {
        this.workOrderRepository = workOrderRepository;
        this.productValidationService = productValidationService;
    }

    public WorkOrder createWorkOrder(WorkOrder workOrder) {

        if (workOrder.getWorkOrderNumber() == null ||
                workOrder.getWorkOrderNumber().isBlank()) {
            throw new RuntimeException("Work order number is required");
        }

        if (workOrderRepository.existsByWorkOrderNumber(
                workOrder.getWorkOrderNumber())) {
            throw new RuntimeException("Work order number already exists");
        }

        if (workOrder.getProductId() == null ||
                workOrder.getProductId() <= 0) {
            throw new RuntimeException("Valid product ID is required");
        }
        
        productValidationService.validateProduct(
                workOrder.getProductId()
        );

        if (workOrder.getQuantityPlanned() == null ||
                workOrder.getQuantityPlanned() <= 0) {
            throw new RuntimeException("Planned quantity must be greater than zero");
        }

        workOrder.setQuantityCompleted(0);
        workOrder.setStatus(WorkOrderStatus.PLANNED);

        return workOrderRepository.save(workOrder);
    }

    public List<WorkOrder> getAllWorkOrders() {
        return workOrderRepository.findAll();
    }

    public WorkOrder getWorkOrderById(Long id) {
        return workOrderRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Work order not found"));
    }

    public WorkOrder updateWorkOrder(Long id, WorkOrder updatedWorkOrder) {

        WorkOrder existing = getWorkOrderById(id);

        if (updatedWorkOrder.getQuantityPlanned() == null ||
                updatedWorkOrder.getQuantityPlanned() <= 0) {
            throw new RuntimeException("Planned quantity must be greater than zero");
        }

        if (updatedWorkOrder.getQuantityCompleted() == null ||
                updatedWorkOrder.getQuantityCompleted() < 0 ||
                updatedWorkOrder.getQuantityCompleted() >
                        updatedWorkOrder.getQuantityPlanned()) {
            throw new RuntimeException("Invalid completed quantity");
        }

        existing.setQuantityPlanned(updatedWorkOrder.getQuantityPlanned());
        existing.setQuantityCompleted(updatedWorkOrder.getQuantityCompleted());

        if (existing.getQuantityCompleted().equals(
                existing.getQuantityPlanned())) {
            existing.setStatus(WorkOrderStatus.COMPLETED);
        } else if (existing.getQuantityCompleted() > 0) {
            existing.setStatus(WorkOrderStatus.IN_PROGRESS);
        }

        return workOrderRepository.save(existing);
    }

    public WorkOrder updateStatus(Long id, WorkOrderStatus status) {

        WorkOrder existing = getWorkOrderById(id);

        if (status == null) {
            throw new RuntimeException("Work order status is required");
        }

        if (existing.getStatus() == WorkOrderStatus.COMPLETED ||
                existing.getStatus() == WorkOrderStatus.CANCELLED) {
            throw new RuntimeException(
                    "Completed or cancelled work orders cannot be changed");
        }

        if (status == WorkOrderStatus.COMPLETED &&
                !existing.getQuantityCompleted().equals(
                        existing.getQuantityPlanned())) {
            throw new RuntimeException(
                    "Complete the planned quantity before completing the work order");
        }

        existing.setStatus(status);

        return workOrderRepository.save(existing);
    }

    public List<WorkOrder> getWorkOrdersByStatus(WorkOrderStatus status) {
        return workOrderRepository.findByStatus(status);
    }

    public List<WorkOrder> getWorkOrdersByProduct(Long productId) {
        return workOrderRepository.findByProductId(productId);
    }
}
