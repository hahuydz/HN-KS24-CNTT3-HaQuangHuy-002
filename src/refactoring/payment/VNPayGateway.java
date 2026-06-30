package refactoring.payment;

import refactoring.model.Invoice;

public class VNPayGateway implements PaymentGateway {
    @Override
    public void pay(Invoice invoice) {
        System.out.println("Routing to VNPay Health portal...");
    }

    @Override
    public String getName() {
        return "VNPay";
    }
}
