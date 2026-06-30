package refactoring.insurance;

public interface InsurancePolicy {
    double apply(double totalFee);

    String getName();
}
