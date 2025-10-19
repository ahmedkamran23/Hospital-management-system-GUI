import java.time.LocalDateTime;

public class Appointment {
    private String appointmentId;
    private Patient patient;
    private Doctor doctor;
    private LocalDateTime appointmentTime;
    private String status; // "SCHEDULED", "COMPLETED", "CANCELLED"
    private String followUpNotes;

    public Appointment(String appointmentId, Patient patient, Doctor doctor,
                       LocalDateTime appointmentTime) {
        this.appointmentId = appointmentId;
        this.patient = patient;
        this.doctor = doctor;
        this.appointmentTime = appointmentTime;
        this.status = "SCHEDULED";
        this.followUpNotes = "";
    }

    // Getters and Setters
    public String getAppointmentId() {
        return appointmentId;
    }

    public Patient getPatient() {
        return patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public LocalDateTime getAppointmentTime() {
        return appointmentTime;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getFollowUpNotes() {
        return followUpNotes;
    }

    public void setFollowUpNotes(String followUpNotes) {
        this.followUpNotes = followUpNotes;
    }

    @Override
    public String toString() {
        return "Appointment with Dr. " + doctor.getName() +
                " on " + appointmentTime.toString() +
                " - Status: " + status;
    }
}