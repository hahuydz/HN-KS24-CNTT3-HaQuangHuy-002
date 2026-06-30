package refactoring.payment;

import refactoring.model.Invoice;

public class CashPaymentGateway implements PaymentGateway {
    @Override
    public void pay(Invoice invoice) {
        System.out.println("Print receipt for counter...");
    }

    @Override
    public String getName() {
        return "Cash";
    }
}
