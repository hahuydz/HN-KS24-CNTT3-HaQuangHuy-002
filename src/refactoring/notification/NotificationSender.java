package refactoring.notification;

import refactoring.model.Invoice;
import refactoring.model.Patient;

public interface NotificationSender {
    void send(Patient patient, Invoice invoice);
}
