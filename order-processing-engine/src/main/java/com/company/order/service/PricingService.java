package com.company.order.service;

import com.company.order.model.Customer;

public class PricingService {

	private static final double GST_RATE = 0.18;
	private static final double MAX_DISCOUNT = 25.0;

	public double calculateFinalAmount(double baseTotal, Customer customer, boolean festivalOfferEnabled) {

		double discountPercent = 0.0;

		if (baseTotal >= 25000) {
			discountPercent = 10;
		} else if (baseTotal >= 10000) {
			discountPercent = 5;
		}

		if (customer != null && customer.isPremium()) {
			discountPercent += 5;
		}

		if (festivalOfferEnabled) {
			discountPercent += 5;
		}

		discountPercent = Math.min(discountPercent, 25);

		double discountedAmount = baseTotal * (1 - discountPercent / 100);
		double totalWithGst = discountedAmount * 1.18;

		return Math.round(totalWithGst * 100.0) / 100.0;
	}

}
