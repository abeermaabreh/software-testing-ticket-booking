
package edu.course.booking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class DiscountCalculatorTest {

    private final DiscountCalculator calculator =
            new DiscountCalculator();

    // Pair-Wise Test Set
    static Stream<Arguments> discountTestCases() {
        return Stream.of(
                Arguments.of(CustomerType.NEW, 0, true, 7),
                Arguments.of(CustomerType.NEW, 0, false, 5),
                Arguments.of(CustomerType.REGULAR, 0, true, 10),
                Arguments.of(CustomerType.REGULAR, 0, false, 8),
                Arguments.of(CustomerType.REGULAR, 10, true, 15),
                Arguments.of(CustomerType.REGULAR, 10, false, 13),
                Arguments.of(CustomerType.PREMIUM, 0, true, 12),
                Arguments.of(CustomerType.PREMIUM, 0, false, 10),
                Arguments.of(CustomerType.PREMIUM, 10, true, 15),
                Arguments.of(CustomerType.PREMIUM, 10, false, 15)
        );
    }

    @ParameterizedTest
    @MethodSource("discountTestCases")
    void pairWiseDiscountTests(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter,
            int expectedDiscount) {

        int actualDiscount = calculator.calculateDiscount(
                customerType,
                totalOrdersInLastYear,
                subscribedToNewsletter
        );

        assertEquals(expectedDiscount, actualDiscount);
    }

    @Test
    void nullCustomerType() {

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        null, 0, false));
    }

    @Test
    void negativeOrderCount() {

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.REGULAR, -1, false));
    }

    @Test
    void newCustomerWithTenOrders() {

        assertThrows(IllegalArgumentException.class,
                () -> calculator.calculateDiscount(
                        CustomerType.NEW, 10, false));
    }

    @Test
    void maximumDiscountShouldNotExceedFifteenPercent() {

        int result = calculator.calculateDiscount(
                CustomerType.PREMIUM, 10, true);

        assertEquals(15, result);
    }
    @Test
void nineOrdersShouldNotReceiveLoyaltyBonus() {

    int result = calculator.calculateDiscount(
            CustomerType.REGULAR, 9, false);

    assertEquals(8, result);
}
}
