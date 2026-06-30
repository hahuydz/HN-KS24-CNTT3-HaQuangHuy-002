package refactoring.insurance;

public class InsurancePolicyFactory {
    public InsurancePolicy create(String insuranceType) {
        if (insuranceType == null || insuranceType.isBlank()) {
            return new NoInsurancePolicy();
        }

        return switch (insuranceType.trim().toLowerCase()) {
            case "bhyt" -> new BHYTInsurancePolicy();
            case "baoviet" -> new BaoVietInsurancePolicy();
            default -> throw new IllegalArgumentException("Insurance not supported: " + insuranceType);
        };
    }
}
