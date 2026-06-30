package refactoring.insurance;

public class NoInsurancePolicy implements InsurancePolicy {
    @Override
    public double apply(double totalFee) {
        return totalFee;
    }

    @Override
    public String getName() {
        return "No Insurance";
    }
}
