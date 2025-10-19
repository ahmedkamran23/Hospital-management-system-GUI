import java.time.LocalDateTime;
import java.util.*;

public class HospitalSystem {
    private static HospitalSystem instance;

    private Map<String, Patient> patients;
    private Map<String, Doctor> doctors;
    private Map<String, Administrator> administrators;
    private List<Appointment> appointments;
    private List<Complaint> complaints;
    private List<Schedule> schedules;
    private int nextAppointmentId;
    private int nextComplaintId;

    private HospitalSystem() {
        patients = new HashMap<>();
        doctors = new HashMap<>();
        administrators = new HashMap<>();
        appointments = new ArrayList<>();
        complaints = new ArrayList<>();
        schedules = new ArrayList<>();

        // Initialize files
        FileManager.initializeFiles();

        // Load data from files
        loadDataFromFiles();

        // Set next IDs
        setNextIds();
    }

    private void loadDataFromFiles() {
        // Load administrators
        List<Administrator> adminList = FileManager.loadAdministrators();
        for (Administrator admin : adminList) {
            administrators.put(admin.getUserId(), admin);
        }

        // Load doctors
        List<Doctor> doctorList = FileManager.loadDoctors();
        for (Doctor doctor : doctorList) {
            doctors.put(doctor.getUserId(), doctor);
        }

        // Load patients
        List<Patient> patientList = FileManager.loadPatients();
        for (Patient patient : patientList) {
            patients.put(patient.getUserId(), patient);
        }

        // Load schedules (depends on doctors)
        schedules = FileManager.loadSchedules(doctorList);

        // Load appointments (depends on patients and doctors)
        appointments = FileManager.loadAppointments(patientList, doctorList);

        // Load complaints (depends on patients)
        complaints = FileManager.loadComplaints(patientList);
    }

    private void setNextIds() {
        // Find the highest appointment ID
        int maxAppId = 0;
        for (Appointment appointment : appointments) {
            String idStr = appointment.getAppointmentId().replace("APP", "");
            try {
                int id = Integer.parseInt(idStr);
                if (id > maxAppId) {
                    maxAppId = id;
                }
            } catch (NumberFormatException e) {
                // Ignore if not a number
            }
        }
        nextAppointmentId = maxAppId + 1;

        // Find the highest complaint ID
        int maxCompId = 0;
        for (Complaint complaint : complaints) {
            String idStr = complaint.getComplaintId().replace("COMP", "");
            try {
                int id = Integer.parseInt(idStr);
                if (id > maxCompId) {
                    maxCompId = id;
                }
            } catch (NumberFormatException e) {
                // Ignore if not a number
            }
        }
        nextComplaintId = maxCompId + 1;
    }

    private void saveAll() {
        FileManager.saveAdministrators(new ArrayList<>(administrators.values()));
        FileManager.saveDoctors(new ArrayList<>(doctors.values()));
        FileManager.savePatients(new ArrayList<>(patients.values()));
        FileManager.saveSchedules(schedules);
        FileManager.saveAppointments(appointments);
        FileManager.saveComplaints(complaints);
    }

    public static synchronized HospitalSystem getInstance() {
        if (instance == null) {
            instance = new HospitalSystem();
        }
        return instance;
    }

    public User validateLogin(String username, String password) {
        for (Patient patient : patients.values()) {
            if (patient.validateLogin(username, password)) {
                return patient;
            }
        }

        for (Administrator admin : administrators.values()) {
            if (admin.validateLogin(username, password)) {
                return admin;
            }
        }

        for (Doctor doctor : doctors.values()) {
            if (doctor.validateLogin(username, password)) {
                return doctor;
            }
        }

        return null;
    }

    public void addPatient(Patient patient) {
        patients.put(patient.getUserId(), patient);
        saveAll();
    }

    public void addDoctor(Doctor doctor) {
        doctors.put(doctor.getUserId(), doctor);
        saveAll();
    }

    public void addSchedule(Schedule schedule) {
        schedules.add(schedule);
        saveAll();
    }

    public List<Doctor> getAllDoctors() {
        return new ArrayList<>(doctors.values());
    }

    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients.values());
    }

    public Appointment createAppointment(Patient patient, Doctor doctor, LocalDateTime time) {
        String appointmentId = "APP" + nextAppointmentId++;
        Appointment appointment = new Appointment(appointmentId, patient, doctor, time);
        appointments.add(appointment);
        patient.addAppointment(appointment);
        saveAll();
        return appointment;
    }

    public Complaint submitComplaint(Patient patient, String description) {
        String complaintId = "COMP" + nextComplaintId++;
        Complaint complaint = new Complaint(complaintId, patient, description);
        complaints.add(complaint);
        patient.addComplaint(complaint); // Add complaint to patient's list
        saveAll();
        return complaint;
    }

    public void updateComplaint(Complaint complaint) {
        saveAll(); // Save changes after complaint is updated
    }

    public List<Complaint> getAllComplaints() {
        return new ArrayList<>(complaints);
    }

    public List<Schedule> getAvailableSchedules() {
        List<Schedule> availableSchedules = new ArrayList<>();
        for (Schedule schedule : schedules) {
            if (!schedule.isBooked()) {
                availableSchedules.add(schedule);
            }
        }
        return availableSchedules;
    }

    public void updateUserPassword(User user) {
        saveAll(); // Save after password change
    }
}