package refactoring.notification;

import refactoring.model.Invoice;
import refactoring.model.Patient;

public class ZaloZnsNotificationSender implements NotificationSender {
    @Override
    public void send(Patient patient, Invoice invoice) {
        System.out.println("Sending Zalo ZNS to " + patient.getPhone() + " for billing info...");
    }
}
