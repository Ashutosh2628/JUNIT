package com.company.order.service;

import com.company.order.exception.InvalidOrderException;
import com.company.order.exception.OrderNotFoundException;
import com.company.order.model.Customer;
import com.company.order.model.Order;
import com.company.order.model.OrderItem;
import com.company.order.model.OrderStatus;
import com.company.order.repository.OrderRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("OrderService – Creation, Cancellation, Retrieval & Model Coverage")
class OrderServiceTest {

	@Mock
	private OrderRepository orderRepository;

	@Mock
	private PricingService pricingService;

	@Mock
	private ComplianceService complianceService;

	@InjectMocks
	private OrderServiceImpl orderService;

	@Test
	@org.junit.jupiter.api.Order(1)
	@DisplayName("Should create order when all validations pass")
	void shouldCreateOrderSuccessfully() {
		Order order = validOrder();

		when(pricingService.calculateFinalAmount(anyDouble(), any(), anyBoolean())).thenReturn(118.0);
		when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

		Order createdOrder = orderService.createOrder(order, false);

		assertNotNull(createdOrder);
		assertEquals(OrderStatus.CREATED, createdOrder.getStatus());

		verify(complianceService).validateOrder(order);
		verify(pricingService).calculateFinalAmount(anyDouble(), any(), eq(false));
		verify(orderRepository).save(any(Order.class));
	}

	@Test
	@org.junit.jupiter.api.Order(2)
	@DisplayName("Should throw exception when order is null")
	void shouldThrowExceptionWhenOrderIsNull() {
		assertThrows(InvalidOrderException.class, () -> orderService.createOrder(null, false));
	}

	@Test
	@org.junit.jupiter.api.Order(3)
	@DisplayName("Should cancel order when order exists and is in CREATED state")
	void shouldCancelOrderSuccessfully() {
		Order order = validOrder();

		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));
		when(orderRepository.save(order)).thenReturn(order);

		Order cancelledOrder = orderService.cancelOrder(1L, "Customer request");

		assertEquals(OrderStatus.CANCELLED, cancelledOrder.getStatus());

		verify(orderRepository).findById(1L);
		verify(orderRepository).save(order);
	}

	@Test
	@org.junit.jupiter.api.Order(4)
	@DisplayName("Should throw exception when cancelling already cancelled order")
	void shouldThrowExceptionWhenOrderAlreadyCancelled() {
		Order order = validOrder();
		order.setStatus(OrderStatus.CANCELLED);

		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

		assertThrows(InvalidOrderException.class, () -> orderService.cancelOrder(1L, "Duplicate cancel"));
	}

	@Test
	@org.junit.jupiter.api.Order(5)
	@DisplayName("Should throw exception when order does not exist during cancellation")
	void shouldThrowExceptionWhenOrderNotFoundForCancellation() {
		when(orderRepository.findById(99L)).thenReturn(Optional.empty());

		assertThrows(OrderNotFoundException.class, () -> orderService.cancelOrder(99L, "Not found"));
	}

	@Test
	@org.junit.jupiter.api.Order(6)
	@DisplayName("Should retrieve order by ID")
	void shouldFetchOrderById() {
		Order order = validOrder();

		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

		Order fetchedOrder = orderService.getOrderById(1L);

		assertNotNull(fetchedOrder);
		verify(orderRepository).findById(1L);
	}

	@Test
	@org.junit.jupiter.api.Order(7)
	@DisplayName("Should throw exception when order not found by ID")
	void shouldThrowExceptionWhenOrderNotFoundById() {
		when(orderRepository.findById(1L)).thenReturn(Optional.empty());

		assertThrows(OrderNotFoundException.class, () -> orderService.getOrderById(1L));
	}

	@Test
	@org.junit.jupiter.api.Order(8)
	@DisplayName("Default Order constructor should initialize status as CREATED")
	void defaultConstructorShouldSetStatusCreated() {
		Order order = new Order();
		assertEquals(OrderStatus.CREATED, order.getStatus());
	}

	@Test
	@org.junit.jupiter.api.Order(9)
	@DisplayName("Parameterized Order constructor should initialize all fields")
	void parameterizedConstructorShouldSetAllFields() {
		Customer customer = new Customer();

		OrderItem item = new OrderItem();
		item.setPrice(100);
		item.setQuantity(2);

		Order order = new Order(1L, customer, List.of(item), 200);

		assertEquals(1L, order.getId());
		assertEquals(customer, order.getCustomer());
		assertEquals(1, order.getItems().size());
		assertEquals(200, order.getTotalAmount());
		assertEquals(OrderStatus.CREATED, order.getStatus());
	}

	@Test
	@org.junit.jupiter.api.Order(10)
	@DisplayName("Order.cancel should change status to CANCELLED when CREATED")
	void cancelShouldSucceedWhenOrderIsCreated() {
		Order order = new Order();
		order.cancel();
		assertEquals(OrderStatus.CANCELLED, order.getStatus());
	}

	@Test
	@org.junit.jupiter.api.Order(11)
	@DisplayName("Order.cancel should throw exception when status is not CREATED")
	void cancelShouldFailWhenOrderIsNotCreated() {
		Order order = new Order();
		order.setStatus(OrderStatus.CANCELLED);

		assertThrows(IllegalStateException.class, order::cancel);
	}

	@Test
	@org.junit.jupiter.api.Order(12)
	@DisplayName("Should throw exception when cancellation reason is blank")
	void shouldThrowExceptionWhenCancellationReasonIsBlank() {

		// Act & Assert
		assertThrows(InvalidOrderException.class, () -> orderService.cancelOrder(1L, "   "),
				"Blank cancellation reason must be rejected");
	}

	@Test
	@org.junit.jupiter.api.Order(13)
	@DisplayName("Should throw exception when order status is not CREATED")
	void shouldThrowExceptionWhenOrderStatusIsNotCreated() {
		Order order = validOrder();
		order.setStatus(OrderStatus.COMPLETED);

		when(orderRepository.findById(1L)).thenReturn(Optional.of(order));

		assertThrows(InvalidOrderException.class, () -> orderService.cancelOrder(1L, "Invalid state"),
				"Only CREATED orders can be cancelled");
	}

	private Order validOrder() {
		Customer customer = new Customer();
		customer.setActive(true);

		OrderItem item = new OrderItem();
		item.setPrice(100);
		item.setQuantity(1);

		Order order = new Order();
		order.setId(1L);
		order.setCustomer(customer);
		order.setItems(List.of(item));
		order.setTotalAmount(100);
		order.setStatus(OrderStatus.CREATED);

		return order;
	}
}
