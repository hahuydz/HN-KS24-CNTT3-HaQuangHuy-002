package refactoring.model;

public class Invoice {
    private final Patient patient;
    private final double totalFee;
    private final String status;

    public Invoice(Patient patient, double totalFee, String status) {
        this.patient = patient;
        this.totalFee = totalFee;
        this.status = status;
    }

    public Patient getPatient() {
        return patient;
    }

    public double getTotalFee() {
        return totalFee;
    }

    public String getStatus() {
        return status;
    }

    @Override
    public String toString() {
        return "Invoice{" +
                "patient=" + patient.getFullName() +
                ", totalFee=" + totalFee +
                ", status='" + status + '\'' +
                '}';
    }
}
