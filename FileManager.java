import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

/**
 * FileManager handles all data persistence operations for the hospital management system.
 * This class manages reading from and writing to files for administrators, patients,
 * doctors, schedules, appointments, and complaints.
 */
public class FileManager {
    // File paths for different entity types
    private static final String ADMINS_FILE = "admins.txt";
    private static final String PATIENTS_FILE = "patients.txt";
    private static final String DOCTORS_FILE = "doctors.txt";
    private static final String SCHEDULES_FILE = "schedules.txt";
    private static final String APPOINTMENTS_FILE = "appointments.txt";
    private static final String COMPLAINTS_FILE = "complaints.txt";

    // Date formatter for consistent datetime serialization/deserialization
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // Initialize all required files for the system
    public static void initializeFiles() {
        createFileIfNotExist(ADMINS_FILE);
        createFileIfNotExist(PATIENTS_FILE);
        createFileIfNotExist(DOCTORS_FILE);
        createFileIfNotExist(SCHEDULES_FILE);
        createFileIfNotExist(APPOINTMENTS_FILE);
        createFileIfNotExist(COMPLAINTS_FILE);
    }

    /**
     * Creates a file if it doesn't exist and populates with default data if necessary.
     * For admin, patient, and doctor files, default data is added when first created.
     * @param fileName The name of the file to create
     */
    private static void createFileIfNotExist(String fileName) {
        File file = new File(fileName);
        if (!file.exists()) {
            try {
                file.createNewFile();

                // Add default admin if creating admins file
                if (fileName.equals(ADMINS_FILE)) {
                    Administrator admin = new Administrator("A001", "admin", "admin123", "System Admin");
                    List<Administrator> admins = new ArrayList<>();
                    admins.add(admin);
                    saveAdministrators(admins);
                }

                // Add default patient if creating patients file
                if (fileName.equals(PATIENTS_FILE)) {
                    Patient patient = new Patient("P001", "john", "pass123", "John Doe", "123-456-7890");
                    List<Patient> patients = new ArrayList<>();
                    patients.add(patient);
                    savePatients(patients);
                }

                // Add default doctors if creating doctors file
                if (fileName.equals(DOCTORS_FILE)) {
                    Doctor doc1 = new Doctor("D001", "dr.smith", "pass123", "Dr. Smith", "Cardiology");
                    Doctor doc2 = new Doctor("D002", "dr.johnson", "pass123", "Dr. Johnson", "Neurology");
                    List<Doctor> doctors = new ArrayList<>();
                    doctors.add(doc1);
                    doctors.add(doc2);
                    saveDoctors(doctors);

                    // Add default schedules
                    LocalDateTime now = LocalDateTime.now();
                    List<Schedule> schedules = new ArrayList<>();

                    // Add schedules for doctor 1
                    Schedule sch1 = new Schedule(
                            now.plusDays(1).withHour(9).withMinute(0),
                            now.plusDays(1).withHour(12).withMinute(0),
                            doc1);
                    Schedule sch2 = new Schedule(
                            now.plusDays(2).withHour(14).withMinute(0),
                            now.plusDays(2).withHour(17).withMinute(0),
                            doc1);

                    // Add schedules for doctor 2
                    Schedule sch3 = new Schedule(
                            now.plusDays(1).withHour(13).withMinute(0),
                            now.plusDays(1).withHour(16).withMinute(0),
                            doc2);
                    Schedule sch4 = new Schedule(
                            now.plusDays(3).withHour(10).withMinute(0),
                            now.plusDays(3).withHour(13).withMinute(0),
                            doc2);

                    schedules.add(sch1);
                    schedules.add(sch2);
                    schedules.add(sch3);
                    schedules.add(sch4);

                    saveSchedules(schedules);
                }

            } catch (IOException e) {
                System.err.println("Error creating file: " + fileName);
                e.printStackTrace();
            }
        }
    }

    /**
     * Saves the list of administrators to the admins file.
     * Each admin is stored as a comma-separated line with userId, username, password, and name.
     * @param administrators List of Administrator objects to save
     */
    public static void saveAdministrators(List<Administrator> administrators) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(ADMINS_FILE))) {
            for (Administrator admin : administrators) {
                writer.println(admin.getUserId() + "," +
                        admin.getUsername() + "," +
                        admin.getPassword() + "," +
                        admin.getName());
            }
        } catch (IOException e) {
            System.err.println("Error writing to admins file");
            e.printStackTrace();
        }
    }

    /**
     * Loads all administrators from the admins file.
     * @return List of Administrator objects reconstructed from file data
     */
    public static List<Administrator> loadAdministrators() {
        List<Administrator> administrators = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(ADMINS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    Administrator admin = new Administrator(
                            parts[0], parts[1], parts[2], parts[3]
                    );
                    administrators.add(admin);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading admins file");
            e.printStackTrace();
        }

        return administrators;
    }

    /**
     * Saves the list of patients to the patients file.
     * Each patient is stored as comma-separated data with userId, username, password, name, and contact number.
     * @param patients List of Patient objects to save
     */
    public static void savePatients(List<Patient> patients) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(PATIENTS_FILE))) {
            for (Patient patient : patients) {
                writer.println(patient.getUserId() + "," +
                        patient.getUsername() + "," +
                        patient.getPassword() + "," +
                        patient.getName() + "," +
                        patient.getContactNumber());
            }
        } catch (IOException e) {
            System.err.println("Error writing to patients file");
            e.printStackTrace();
        }
    }

    /**
     * Loads all patients from the patients file.
     * @return List of Patient objects reconstructed from file data
     */
    public static List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(PATIENTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    Patient patient = new Patient(
                            parts[0], parts[1], parts[2], parts[3], parts[4]
                    );
                    patients.add(patient);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading patients file");
            e.printStackTrace();
        }

        return patients;
    }

    /**
     * Saves the list of doctors to the doctors file.
     * Each doctor is stored as comma-separated data with userId, username, password, name, and specialization.
     * @param doctors List of Doctor objects to save
     */
    public static void saveDoctors(List<Doctor> doctors) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(DOCTORS_FILE))) {
            for (Doctor doctor : doctors) {
                writer.println(doctor.getUserId() + "," +
                        doctor.getUsername() + "," +
                        doctor.getPassword() + "," +
                        doctor.getName() + "," +
                        doctor.getSpecialization());
            }
        } catch (IOException e) {
            System.err.println("Error writing to doctors file");
            e.printStackTrace();
        }
    }

    /**
     * Loads all doctors from the doctors file.
     * @return List of Doctor objects reconstructed from file data
     */
    public static List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(DOCTORS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 5) {
                    Doctor doctor = new Doctor(
                            parts[0], parts[1], parts[2], parts[3], parts[4]
                    );
                    doctors.add(doctor);
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading doctors file");
            e.printStackTrace();
        }

        return doctors;
    }

    /**
     * Saves the list of schedules to the schedules file.
     * Each schedule is stored with doctor ID, start time, end time, and booking status.
     * @param schedules List of Schedule objects to save
     */
    public static void saveSchedules(List<Schedule> schedules) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(SCHEDULES_FILE))) {
            for (Schedule schedule : schedules) {
                writer.println(schedule.getDoctor().getUserId() + "," +
                        schedule.getStartTime().format(DATE_FORMATTER) + "," +
                        schedule.getEndTime().format(DATE_FORMATTER) + "," +
                        schedule.isBooked());
            }
        } catch (IOException e) {
            System.err.println("Error writing to schedules file");
            e.printStackTrace();
        }
    }

    /**
     * Loads all schedules from the schedules file and associates them with their respective doctors.
     * @param doctors List of Doctor objects to associate with schedules
     * @return List of Schedule objects reconstructed from file data
     */
    public static List<Schedule> loadSchedules(List<Doctor> doctors) {
        List<Schedule> schedules = new ArrayList<>();
        Map<String, Doctor> doctorMap = new HashMap<>();

        // Create map for quick doctor lookup
        for (Doctor doctor : doctors) {
            doctorMap.put(doctor.getUserId(), doctor);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(SCHEDULES_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    String doctorId = parts[0];
                    Doctor doctor = doctorMap.get(doctorId);

                    if (doctor != null) {
                        LocalDateTime startTime = LocalDateTime.parse(parts[1], DATE_FORMATTER);
                        LocalDateTime endTime = LocalDateTime.parse(parts[2], DATE_FORMATTER);
                        boolean isBooked = Boolean.parseBoolean(parts[3]);

                        Schedule schedule = new Schedule(startTime, endTime, doctor);
                        schedule.setBooked(isBooked);
                        schedules.add(schedule);
                        doctor.getSchedules().add(schedule);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading schedules file");
            e.printStackTrace();
        }

        return schedules;
    }

    /**
     * Saves the list of appointments to the appointments file.
     * Special characters in followUpNotes are escaped for proper storage.
     * @param appointments List of Appointment objects to save
     */
    public static void saveAppointments(List<Appointment> appointments) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(APPOINTMENTS_FILE))) {
            for (Appointment appointment : appointments) {
                writer.println(appointment.getAppointmentId() + "," +
                        appointment.getPatient().getUserId() + "," +
                        appointment.getDoctor().getUserId() + "," +
                        appointment.getAppointmentTime().format(DATE_FORMATTER) + "," +
                        appointment.getStatus() + "," +
                        appointment.getFollowUpNotes().replace(",", "[comma]").replace("\n", "[newline]"));
            }
        } catch (IOException e) {
            System.err.println("Error writing to appointments file");
            e.printStackTrace();
        }
    }

    /**
     * Loads all appointments from the appointments file and associates them with patients and doctors.
     * Handles special character unescaping for followUpNotes.
     * @param patients List of Patient objects to associate with appointments
     * @param doctors List of Doctor objects to associate with appointments
     * @return List of Appointment objects reconstructed from file data
     */
    public static List<Appointment> loadAppointments(List<Patient> patients, List<Doctor> doctors) {
        List<Appointment> appointments = new ArrayList<>();
        Map<String, Patient> patientMap = new HashMap<>();
        Map<String, Doctor> doctorMap = new HashMap<>();

        // Create maps for quick lookups
        for (Patient patient : patients) {
            patientMap.put(patient.getUserId(), patient);
        }

        for (Doctor doctor : doctors) {
            doctorMap.put(doctor.getUserId(), doctor);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(APPOINTMENTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String appointmentId = parts[0];
                    String patientId = parts[1];
                    String doctorId = parts[2];

                    Patient patient = patientMap.get(patientId);
                    Doctor doctor = doctorMap.get(doctorId);

                    if (patient != null && doctor != null) {
                        LocalDateTime appointmentTime = LocalDateTime.parse(parts[3], DATE_FORMATTER);
                        String status = parts[4];

                        // Reconstruct followUpNotes by joining remaining parts
                        StringBuilder followUpNotes = new StringBuilder();
                        for (int i = 5; i < parts.length; i++) {
                            if (i > 5) followUpNotes.append(",");
                            followUpNotes.append(parts[i]);
                        }

                        String notes = followUpNotes.toString()
                                .replace("[comma]", ",")
                                .replace("[newline]", "\n");

                        Appointment appointment = new Appointment(appointmentId, patient, doctor, appointmentTime);
                        appointment.setStatus(status);
                        appointment.setFollowUpNotes(notes);

                        appointments.add(appointment);
                        patient.addAppointment(appointment);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading appointments file");
            e.printStackTrace();
        }

        return appointments;
    }

    /**
     * Saves the list of complaints to the complaints file.
     * Special characters in description and response are escaped for proper storage.
     * @param complaints List of Complaint objects to save
     */
    public static void saveComplaints(List<Complaint> complaints) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(COMPLAINTS_FILE))) {
            for (Complaint complaint : complaints) {
                String description = complaint.getDescription()
                        .replace(",", "[comma]")
                        .replace("\n", "[newline]");

                String response = complaint.getResponse()
                        .replace(",", "[comma]")
                        .replace("\n", "[newline]");

                writer.println(complaint.getComplaintId() + "," +
                        complaint.getPatient().getUserId() + "," +
                        complaint.getDateSubmitted().format(DATE_FORMATTER) + "," +
                        complaint.isResolved() + "," +
                        description + "," +
                        response);
            }
        } catch (IOException e) {
            System.err.println("Error writing to complaints file");
            e.printStackTrace();
        }
    }

    /**
     * Loads all complaints from the complaints file and associates them with patients.
     * Handles complex parsing and special character unescaping.
     * @param patients List of Patient objects to associate with complaints
     * @return List of Complaint objects reconstructed from file data
     */
    public static List<Complaint> loadComplaints(List<Patient> patients) {
        List<Complaint> complaints = new ArrayList<>();
        Map<String, Patient> patientMap = new HashMap<>();

        // Create map for quick patient lookup
        for (Patient patient : patients) {
            patientMap.put(patient.getUserId(), patient);
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(COMPLAINTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String complaintId = parts[0];
                    String patientId = parts[1];
                    Patient patient = patientMap.get(patientId);

                    if (patient != null) {
                        LocalDateTime dateSubmitted = LocalDateTime.parse(parts[2], DATE_FORMATTER);
                        boolean isResolved = Boolean.parseBoolean(parts[3]);

                        // Reconstruct description and response
                        StringBuilder descBuilder = new StringBuilder();
                        StringBuilder respBuilder = new StringBuilder();

                        // Find where the description ends and response begins
                        int responseStartIndex = -1;
                        for (int i = 5; i < parts.length; i++) {
                            if (parts[i].equals("true") || parts[i].equals("false")) {
                                responseStartIndex = i + 1;
                                break;
                            }
                        }

                        // If can't determine, use this approach
                        if (responseStartIndex == -1) {
                            // Just split in half if we can't determine
                            int midPoint = (parts.length - 4) / 2 + 4;

                            for (int i = 4; i < midPoint; i++) {
                                if (i > 4) descBuilder.append(",");
                                descBuilder.append(parts[i]);
                            }

                            for (int i = midPoint; i < parts.length; i++) {
                                if (i > midPoint) respBuilder.append(",");
                                respBuilder.append(parts[i]);
                            }
                        } else {
                            // Use the determined indices
                            for (int i = 4; i < responseStartIndex - 1; i++) {
                                if (i > 4) descBuilder.append(",");
                                descBuilder.append(parts[i]);
                            }

                            for (int i = responseStartIndex; i < parts.length; i++) {
                                if (i > responseStartIndex) respBuilder.append(",");
                                respBuilder.append(parts[i]);
                            }
                        }

                        String description = descBuilder.toString()
                                .replace("[comma]", ",")
                                .replace("[newline]", "\n");

                        String response = respBuilder.toString()
                                .replace("[comma]", ",")
                                .replace("[newline]", "\n");

                        Complaint complaint = new Complaint(complaintId, patient, description);
                        complaint.setDateSubmitted(dateSubmitted);
                        complaint.setResponse(response);
                        complaint.setResolved(isResolved);

                        complaints.add(complaint);
                    }
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading complaints file");
            e.printStackTrace();
        }

        return complaints;
    }
}