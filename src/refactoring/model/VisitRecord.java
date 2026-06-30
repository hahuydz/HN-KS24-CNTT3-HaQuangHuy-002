package refactoring.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class VisitRecord {
    private final String visitId;
    private final double baseFee;
    private final List<ServiceItem> extraServices;

    public VisitRecord(String visitId, double baseFee, List<ServiceItem> extraServices) {
        this.visitId = visitId;
        this.baseFee = baseFee;
        this.extraServices = extraServices == null ? new ArrayList<>() : new ArrayList<>(extraServices);
    }

    public String getVisitId() {
        return visitId;
    }

    public double getBaseFee() {
        return baseFee;
    }

    public List<ServiceItem> getExtraServices() {
        return Collections.unmodifiableList(extraServices);
    }
}
