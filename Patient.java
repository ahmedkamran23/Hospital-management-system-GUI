import java.util.ArrayList;
import java.util.List;

public class Patient extends User {
    private String contactNumber;
    private List<Appointment> appointments;
    // Adding complaints list to track patient's complaints
    private List<Complaint> complaints;

    public Patient(String userId, String username, String password, String name, String contactNumber) {
        super(userId, username, password, name);
        this.contactNumber = contactNumber;
        this.appointments = new ArrayList<>();
        this.complaints = new ArrayList<>();
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public void addAppointment(Appointment appointment) {
        appointments.add(appointment);
    }

    public void cancelAppointment(Appointment appointment) {
        appointments.remove(appointment);
    }

    // Methods for managing complaints
    public List<Complaint> getComplaints() {
        return complaints;
    }

    public void addComplaint(Complaint complaint) {
        complaints.add(complaint);
    }
}