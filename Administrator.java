import java.time.LocalDateTime;

public class Administrator extends User {

    public Administrator(String userId, String username, String password, String name) {
        super(userId, username, password, name);
    }

    public Doctor addDoctor(String userId, String username, String password, String name, String specialization) {
        Doctor doctor = new Doctor(userId, username, password, name, specialization);
        HospitalSystem.getInstance().addDoctor(doctor);
        return doctor;
    }

    public Patient addPatient(String userId, String username, String password, String name, String contactNumber) {
        Patient patient = new Patient(userId, username, password, name, contactNumber);
        HospitalSystem.getInstance().addPatient(patient);
        return patient;
    }

    public void addSchedule(Doctor doctor, LocalDateTime startTime, LocalDateTime endTime) {
        Schedule schedule = new Schedule(startTime, endTime, doctor);
        doctor.addSchedule(schedule);
        HospitalSystem.getInstance().addSchedule(schedule);
    }

    public void replyToComplaint(Complaint complaint, String response) {
        complaint.setResponse(response);
        complaint.setResolved(true);
        HospitalSystem.getInstance().updateComplaint(complaint);
    }
}