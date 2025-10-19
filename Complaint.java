import java.time.LocalDateTime;

public class Complaint {
    private String complaintId;
    private Patient patient;
    private String description;
    private LocalDateTime dateSubmitted;
    private String response;
    private boolean isResolved;

    public Complaint(String complaintId, Patient patient, String description) {
        this.complaintId = complaintId;
        this.patient = patient;
        this.description = description;
        this.dateSubmitted = LocalDateTime.now();
        this.response = "";
        this.isResolved = false;

        // Add complaint to patient's list
        patient.addComplaint(this);
    }

    // Getters and Setters
    public String getComplaintId() {
        return complaintId;
    }

    public Patient getPatient() {
        return patient;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getDateSubmitted() {
        return dateSubmitted;
    }

    public void setDateSubmitted(LocalDateTime dateSubmitted) {
        this.dateSubmitted = dateSubmitted;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public boolean isResolved() {
        return isResolved;
    }

    public void setResolved(boolean resolved) {
        isResolved = resolved;
    }
}