package com.company.order.service;

import com.company.order.model.Customer;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvFileSource;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;

@ExtendWith(MockitoExtension.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
@DisplayName("PricingService – Discount, Tax & Rounding Rules")
class PricingServiceTest {

    @InjectMocks
    private PricingService pricingService;

    @ParameterizedTest(name = "Base={0}, Premium={1}, Festival={2}, Discount%={3}")
    @CsvFileSource(resources = "/pricing-discount-cases.csv", numLinesToSkip = 1)
    @DisplayName("Should apply correct discount, GST and rounding")
    void shouldCalculateFinalAmountCorrectly(
            double baseTotal,
            boolean premiumCustomer,
            boolean festivalOffer,
            double expectedDiscountPercent,
            double expectedFinalAmount
    ) {
        // Arrange
        Customer customer = new Customer();
        customer.setPremium(premiumCustomer);

        // Act
        double actualFinalAmount =
                pricingService.calculateFinalAmount(baseTotal, customer, festivalOffer);

        // Assert
        assertEquals(
                expectedFinalAmount,
                actualFinalAmount,
                0.01,
                "Final amount after discount and GST must match expected value"
        );
    }
}
