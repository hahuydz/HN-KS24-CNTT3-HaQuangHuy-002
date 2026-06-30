package refactoring.insurance;

public class BaoVietInsurancePolicy implements InsurancePolicy {
    private static final double DISCOUNT_AMOUNT = 500_000;

    @Override
    public double apply(double totalFee) {
        return Math.max(0, totalFee - DISCOUNT_AMOUNT);
    }

    @Override
    public String getName() {
        return "BaoViet";
    }
}
