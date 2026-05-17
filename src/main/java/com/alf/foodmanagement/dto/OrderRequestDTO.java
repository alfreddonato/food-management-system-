package com.alf.foodmanagement.dto;

import com.alf.foodmanagement.entity.PaymentMethod;
import java.util.List;

public class OrderRequestDTO {

    private Integer customerId;
    private PaymentMethod paymentMethod;
    private List<OrderItemRequestDTO> orderItems;

    public Integer getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Integer customerId) {
        this.customerId = customerId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public List<OrderItemRequestDTO> getOrderItems() {
        return orderItems;
    }

    public void setOrderItems(List<OrderItemRequestDTO> orderItems) {
        this.orderItems = orderItems;
    }
}