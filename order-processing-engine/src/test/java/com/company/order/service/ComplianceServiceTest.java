package com.company.order.service;

import com.company.order.exception.ComplianceViolationException;
import com.company.order.model.Customer;
import com.company.order.model.Order;
import com.company.order.model.OrderItem;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("ComplianceService – Order Validation Rules")
class ComplianceServiceTest {

    @InjectMocks
    private ComplianceService complianceService;

    @Test
    @DisplayName("Should throw exception when customer is inactive")
    void shouldThrowExceptionForInactiveCustomer() {
        // Arrange
        Customer customer = new Customer();
        customer.setActive(false);

        Order order = validOrder(customer);

        // Act & Assert
        assertThrows(
                ComplianceViolationException.class,
                () -> complianceService.validateOrder(order),
                "Inactive customers must not be allowed to place orders"
        );
    }

    @Test
    @DisplayName("Should throw exception when order exceeds maximum allowed amount")
    void shouldThrowExceptionWhenOrderExceedsMaximumLimit() {
        // Arrange
        Customer customer = activeCustomer();
        Order order = validOrder(customer);
        order.setTotalAmount(500001);

        // Act & Assert
        assertThrows(
                ComplianceViolationException.class,
                () -> complianceService.validateOrder(order),
                "Orders exceeding ₹5,00,000 must be rejected"
        );
    }

    @Test
    @DisplayName("Should throw exception when order has no items")
    void shouldThrowExceptionForEmptyOrderItems() {
        // Arrange
        Customer customer = activeCustomer();
        Order order = new Order();
        order.setCustomer(customer);
        order.setItems(Collections.emptyList());
        order.setTotalAmount(1000);

        // Act & Assert
        assertThrows(
                ComplianceViolationException.class,
                () -> complianceService.validateOrder(order),
                "Orders must contain at least one item"
        );
    }

    @Test
    @DisplayName("Should throw exception when order is null")
    void shouldThrowExceptionForNullOrder() {
        // Act & Assert
        assertThrows(
                ComplianceViolationException.class,
                () -> complianceService.validateOrder(null),
                "Null order must be rejected"
        );
    }

    @Test
    @DisplayName("Should throw exception when order item quantity is zero")
    void shouldThrowExceptionForZeroQuantityItem() {
        // Arrange
        Customer customer = activeCustomer();

        OrderItem item = new OrderItem();
        item.setPrice(100);
        item.setQuantity(0);

        Order order = new Order();
        order.setCustomer(customer);
        order.setItems(List.of(item));
        order.setTotalAmount(100);

        // Act & Assert
        assertThrows(
                ComplianceViolationException.class,
                () -> complianceService.validateOrder(order),
                "Order items must have quantity greater than zero"
        );
    }

    @Test
    @DisplayName("Should pass validation for compliant order")
    void shouldPassValidationForValidOrder() {
        // Arrange
        Customer customer = activeCustomer();
        Order order = validOrder(customer);

        // Act & Assert
        assertDoesNotThrow(
                () -> complianceService.validateOrder(order),
                "Valid orders must pass compliance validation"
        );
    }

    private Customer activeCustomer() {
        Customer customer = new Customer();
        customer.setActive(true);
        return customer;
    }

    private Order validOrder(Customer customer) {
        OrderItem item = new OrderItem();
        item.setPrice(100);
        item.setQuantity(1);

        Order order = new Order();
        order.setCustomer(customer);
        order.setItems(List.of(item));
        order.setTotalAmount(100);

        return order;
    }
}
