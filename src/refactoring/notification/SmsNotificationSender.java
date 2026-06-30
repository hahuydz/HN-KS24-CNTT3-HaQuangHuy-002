package refactoring.notification;

import refactoring.model.Invoice;
import refactoring.model.Patient;

public class SmsNotificationSender implements NotificationSender {
    @Override
    public void send(Patient patient, Invoice invoice) {
        System.out.println("Sending SMS to " + patient.getPhone() + " for billing info...");
    }
}
