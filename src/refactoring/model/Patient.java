package refactoring.model;

public class Patient {
    private final String id;
    private final String fullName;
    private final String phone;
    private final boolean active;

    public Patient(String id, String fullName, String phone, boolean active) {
        this.id = id;
        this.fullName = fullName;
        this.phone = phone;
        this.active = active;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getPhone() {
        return phone;
    }

    public boolean isActive() {
        return active;
    }
}
