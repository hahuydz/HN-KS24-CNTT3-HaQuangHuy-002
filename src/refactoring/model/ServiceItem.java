package refactoring.model;

public class ServiceItem {
    private final String name;
    private final double fee;

    public ServiceItem(String name, double fee) {
        this.name = name;
        this.fee = fee;
    }

    public String getName() {
        return name;
    }

    public double getFee() {
        return fee;
    }
}
