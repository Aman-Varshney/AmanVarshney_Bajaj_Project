package com.mms.productionservice.controller;

import com.mms.productionservice.entity.WorkOrder;
import com.mms.productionservice.entity.WorkOrderStatus;
import com.mms.productionservice.service.WorkOrderService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderService workOrderService) {
        this.workOrderService = workOrderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WorkOrder createWorkOrder(@RequestBody WorkOrder workOrder) {
        return workOrderService.createWorkOrder(workOrder);
    }

    @GetMapping
    public List<WorkOrder> getAllWorkOrders() {
        return workOrderService.getAllWorkOrders();
    }

    @GetMapping("/{id}")
    public WorkOrder getWorkOrderById(@PathVariable Long id) {
        return workOrderService.getWorkOrderById(id);
    }

    @PutMapping("/{id}")
    public WorkOrder updateWorkOrder(
            @PathVariable Long id,
            @RequestBody WorkOrder workOrder) {

        return workOrderService.updateWorkOrder(id, workOrder);
    }

    @PatchMapping("/{id}/status")
    public WorkOrder updateStatus(
            @PathVariable Long id,
            @RequestParam WorkOrderStatus status) {

        return workOrderService.updateStatus(id, status);
    }

    @GetMapping("/search")
    public List<WorkOrder> searchWorkOrders(
            @RequestParam(required = false) WorkOrderStatus status,
            @RequestParam(required = false) Long productId) {

        if (status != null) {
            return workOrderService.getWorkOrdersByStatus(status);
        }

        if (productId != null) {
            return workOrderService.getWorkOrdersByProduct(productId);
        }

        return workOrderService.getAllWorkOrders();
    }
}

