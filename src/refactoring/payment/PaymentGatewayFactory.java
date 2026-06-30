package refactoring.payment;

public class PaymentGatewayFactory {
    public PaymentGateway create(String paymentGateway) {
        if (paymentGateway == null || paymentGateway.isBlank()) {
            throw new IllegalArgumentException("Payment gateway is required");
        }

        return switch (paymentGateway.trim().toLowerCase()) {
            case "vnpay" -> new VNPayGateway();
            case "cash" -> new CashPaymentGateway();
            default -> throw new IllegalArgumentException("Payment not supported: " + paymentGateway);
        };
    }
}
