package refactoring.payment;

import refactoring.model.Invoice;

public interface PaymentGateway {
    void pay(Invoice invoice);

    String getName();
}
