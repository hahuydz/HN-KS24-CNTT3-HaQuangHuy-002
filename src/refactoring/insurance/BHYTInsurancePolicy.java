package refactoring.insurance;

public class BHYTInsurancePolicy implements InsurancePolicy {
    @Override
    public double apply(double totalFee) {
        return totalFee * 0.2;
    }

    @Override
    public String getName() {
        return "BHYT";
    }
}
