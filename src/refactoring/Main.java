package refactoring;

import refactoring.insurance.BHYTInsurancePolicy;
import refactoring.insurance.BaoVietInsurancePolicy;
import refactoring.model.Invoice;
import refactoring.model.Patient;
import refactoring.model.ServiceItem;
import refactoring.model.VisitRecord;
import refactoring.notification.SmsNotificationSender;
import refactoring.notification.ZaloZnsNotificationSender;
import refactoring.payment.CashPaymentGateway;
import refactoring.payment.VNPayGateway;
import refactoring.service.ClinicBillingService;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        Patient patient = new Patient("P001", "Ha Quang Huy", "0987654321", true);
        VisitRecord visit = new VisitRecord(
                "V001",
                800_000,
                List.of(
                        new ServiceItem("Blood test", 250_000),
                        new ServiceItem("X-ray", 350_000)
                )
        );

        ClinicBillingService smsBillingService = new ClinicBillingService(new SmsNotificationSender());
        Invoice invoice1 = smsBillingService.calculateAndPay(
                patient,
                visit,
                new BHYTInsurancePolicy(),
                new VNPayGateway()
        );
        System.out.println(invoice1);

        System.out.println("---------------------------");

        ClinicBillingService zaloBillingService = new ClinicBillingService(new ZaloZnsNotificationSender());
        Invoice invoice2 = zaloBillingService.calculateAndPay(
                patient,
                visit,
                new BaoVietInsurancePolicy(),
                new CashPaymentGateway()
        );
        System.out.println(invoice2);
    }
}
