package com.company.order.model;

import java.util.List;

public class Order {

    private Long id;
    private Customer customer;
    private List<OrderItem> items;
    private double totalAmount;
    private OrderStatus status;

    public Order() {
        this.status = OrderStatus.CREATED;
    }

    public Order(Long id, Customer customer, List<OrderItem> items, double totalAmount) {
        this.id = id;
        this.customer = customer;
        this.items = items;
        this.totalAmount = totalAmount;
        this.status = OrderStatus.CREATED;
    }

    public Long getId() {
        return id;
    }

    public Customer getCustomer() {
        return customer;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public void cancel() {
        if (this.status != OrderStatus.CREATED) {
            throw new IllegalStateException("Order cannot be cancelled");
        }
        this.status = OrderStatus.CANCELLED;
    }
}
