package com.company.order.service;

import com.company.order.exception.ComplianceViolationException;
import com.company.order.model.Order;
import com.company.order.model.OrderItem;

public class ComplianceService {

	private static final double MAX_ORDER_LIMIT = 500000;

	public void validateOrder(Order order) {

		if (order == null) {
			throw new ComplianceViolationException("Order cannot be null");
		}

		if (order.getCustomer() == null || !order.getCustomer().isActive()) {
			throw new ComplianceViolationException("Customer is inactive");
		}

		if (order.getItems() == null || order.getItems().isEmpty()) {
			throw new ComplianceViolationException("Order must contain items");
		}

		for (OrderItem item : order.getItems()) {
			if (item.getQuantity() <= 0) {
				throw new ComplianceViolationException("Invalid item quantity");
			}
		}

		if (order.getTotalAmount() > MAX_ORDER_LIMIT) {
			throw new ComplianceViolationException("Order amount exceeds limit");
		}
	}
}
