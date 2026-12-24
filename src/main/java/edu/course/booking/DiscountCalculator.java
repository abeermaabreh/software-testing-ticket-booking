
package edu.course.booking;

public class DiscountCalculator {

    public int calculateDiscount(
            CustomerType customerType,
            int totalOrdersInLastYear,
            boolean subscribedToNewsletter) {

        if (customerType == null) {
            throw new IllegalArgumentException(
                    "Customer type must not be null");
        }

        if (totalOrdersInLastYear < 0) {
            throw new IllegalArgumentException(
                    "Order count must not be negative");
        }

        if (customerType == CustomerType.NEW
                && totalOrdersInLastYear >= 10) {
            throw new IllegalArgumentException(
                    "New customer cannot receive loyalty bonus");
        }

        int discount = 5;

        if (subscribedToNewsletter) {
            discount += 2;
        }

        switch (customerType) {
            case NEW:
                discount += 0;
                break;
            case REGULAR:
                discount += 3;
                break;
            case PREMIUM:
                discount += 5;
                break;
        }

        if (totalOrdersInLastYear >= 10) {
            discount += 5;
        }

        return Math.min(discount, 15);
    }
}
