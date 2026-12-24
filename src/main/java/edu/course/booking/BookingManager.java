
package edu.course.booking;

public class BookingManager {

    private final IPaymentGateway paymentGateway;
    private final IEventRepository eventRepository;
    private final INotificationService notificationService;
    private final DiscountCalculator discountCalculator;

    // Keep the original constructor for compatibility
    public BookingManager(
            IPaymentGateway paymentGateway,
            IEventRepository eventRepository,
            INotificationService notificationService) {

        this(paymentGateway, eventRepository,
                notificationService, new DiscountCalculator());
    }

    // New constructor with DiscountCalculator
    public BookingManager(
            IPaymentGateway paymentGateway,
            IEventRepository eventRepository,
            INotificationService notificationService,
            DiscountCalculator discountCalculator) {

        if (paymentGateway == null) {
            throw new IllegalArgumentException(
                    "Payment gateway must not be null");
        }

        if (eventRepository == null) {
            throw new IllegalArgumentException(
                    "Event repository must not be null");
        }

        if (notificationService == null) {
            throw new IllegalArgumentException(
                    "Notification service must not be null");
        }

        if (discountCalculator == null) {
            throw new IllegalArgumentException(
                    "Discount calculator must not be null");
        }

        this.paymentGateway = paymentGateway;
        this.eventRepository = eventRepository;
        this.notificationService = notificationService;
        this.discountCalculator = discountCalculator;
    }

    public String book(BookingRequest request) {

        if (request == null) {
            throw new IllegalArgumentException(
                    "Booking request must not be null");
        }

        validateTicketQuantity(request);
        validateTicketPrice(request);

        if (request.getCustomerId() == null ||
                request.getCustomerId().isBlank()) {
            throw new IllegalArgumentException("Invalid customer ID");
        }

        if (request.getEventId() == null ||
                request.getEventId().isBlank()) {
            throw new IllegalArgumentException("Invalid event ID");
        }

        if (eventRepository.isSoldOut(request.getEventId())) {
            throw new IllegalArgumentException("Event is sold out");
        }

        int subtotalInCents = calculateTotalAmount(request);

        int discountPercentage =
                discountCalculator.calculateDiscount(
                        request.getCustomerType(),
                        request.getTotalOrdersInLastYear(),
                        request.isSubscribedToNewsletter()
                );

        int discountInCents =
                subtotalInCents * discountPercentage / 100;

        int finalAmountInCents =
                subtotalInCents - discountInCents;
                System.out.println("FINAL PAYMENT AMOUNT: " + finalAmountInCents);

        String transactionId =
                paymentGateway.processPayment(finalAmountInCents);

        eventRepository.saveBooking(request);

        notificationService.sendConfirmation(
                request, transactionId);

        return transactionId;
    }

    private int calculateTotalAmount(BookingRequest request) {
        return request.getTicketQuantity() *
                request.getPricePerTicketInCents();
    }

    private void validateTicketQuantity(BookingRequest request) {
        if (request.getTicketQuantity() < 1 ||
                request.getTicketQuantity() > 5) {
            throw new IllegalArgumentException(
                    "Invalid ticket quantity");
        }
    }

    private void validateTicketPrice(BookingRequest request) {
        if (request.getPricePerTicketInCents() <= 0) {
            throw new IllegalArgumentException(
                    "Invalid ticket price");
        }
    }
}
