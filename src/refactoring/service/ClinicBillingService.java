package refactoring.service;

import refactoring.insurance.InsurancePolicy;
import refactoring.model.Invoice;
import refactoring.model.Patient;
import refactoring.model.ServiceItem;
import refactoring.model.VisitRecord;
import refactoring.notification.NotificationSender;
import refactoring.payment.PaymentGateway;

public class ClinicBillingService {
    private final NotificationSender notificationSender;

    public ClinicBillingService(NotificationSender notificationSender) {
        this.notificationSender = notificationSender;
    }

    public Invoice calculateAndPay(
            Patient patient,
            VisitRecord visit,
            InsurancePolicy insurancePolicy,
            PaymentGateway paymentGateway
    ) {
        if (!patient.isActive()) {
            throw new IllegalStateException("Patient record locked");
        }

        double totalFee = visit.getBaseFee();
        for (ServiceItem item : visit.getExtraServices()) {
            totalFee += item.getFee();
        }

        double finalFee = insurancePolicy.apply(totalFee);
        Invoice invoice = new Invoice(patient, finalFee, "PAID");

        paymentGateway.pay(invoice);
        notificationSender.send(patient, invoice);

        return invoice;
    }
}
