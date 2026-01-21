package com.company.order.service;

import com.company.order.exception.InvalidOrderException;
import com.company.order.exception.OrderNotFoundException;
import com.company.order.model.Order;
import com.company.order.model.OrderStatus;
import com.company.order.repository.OrderRepository;

public class OrderServiceImpl {

	private final OrderRepository orderRepository;
	private final PricingService pricingService;
	private final ComplianceService complianceService;

	public OrderServiceImpl(OrderRepository orderRepository, PricingService pricingService,
			ComplianceService complianceService) {
		this.orderRepository = orderRepository;
		this.pricingService = pricingService;
		this.complianceService = complianceService;
	}

	public Order createOrder(Order order, boolean festivalOfferEnabled) {

		if (order == null) {
			throw new InvalidOrderException("Order cannot be null");
		}

		complianceService.validateOrder(order);

		double finalAmount = pricingService.calculateFinalAmount(order.getTotalAmount(), order.getCustomer(),
				festivalOfferEnabled);

		order.setTotalAmount(finalAmount);
		order.setStatus(OrderStatus.CREATED);

		return orderRepository.save(order);
	}

	public Order cancelOrder(Long orderId, String reason) {

		if (reason == null || reason.isBlank()) {
			throw new InvalidOrderException("Cancellation reason is mandatory");
		}

		Order order = orderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));

		if (order.getStatus() == OrderStatus.CANCELLED) {
			throw new InvalidOrderException("Order already cancelled");
		}

		if (order.getStatus() != OrderStatus.CREATED) {
			throw new InvalidOrderException("Order cannot be cancelled");
		}

		order.setStatus(OrderStatus.CANCELLED);

		return orderRepository.save(order);
	}

	public Order getOrderById(Long orderId) {

		return orderRepository.findById(orderId)
				.orElseThrow(() -> new OrderNotFoundException("Order not found with id: " + orderId));
	}
}
