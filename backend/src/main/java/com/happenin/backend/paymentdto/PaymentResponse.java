
package com.happenin.backend.paymentdto;

public class PaymentResponse {

    private Long bookingId;
    private String razorpayOrderId;
    private String razorpayKeyId;
    private Long amount;
    private String currency;

    public PaymentResponse(
            Long bookingId,
            String razorpayOrderId,
            String razorpayKeyId,
            Long amount,
            String currency) {

        this.bookingId = bookingId;
        this.razorpayOrderId = razorpayOrderId;
        this.razorpayKeyId = razorpayKeyId;
        this.amount = amount;
        this.currency = currency;
    }

    public Long getBookingId() {
        return bookingId;
    }

    public String getRazorpayOrderId() {
        return razorpayOrderId;
    }

    public String getRazorpayKeyId() {
        return razorpayKeyId;
    }

    public Long getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }
}
