import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AdminDashboardGUI extends JFrame {
    private Administrator admin;
    private JTabbedPane tabbedPane;
    private DefaultTableModel doctorsTableModel;
    private JTable doctorsTable;
    private DefaultTableModel patientsTableModel;
    private JTable patientsTable;
    private DefaultTableModel complaintsTableModel;
    private JTable complaintsTable;
    private JTextArea complaintDetailsArea;
    private JTextArea responseArea;

    public AdminDashboardGUI(Administrator admin) {
        this.admin = admin;
        setTitle("Administrator Dashboard - " + admin.getName());
        setSize(900, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        // Manage Doctors Panel
        JPanel doctorsPanel = createDoctorsPanel();
        tabbedPane.addTab("Manage Doctors", doctorsPanel);

        // Manage Patients Panel
        JPanel patientsPanel = createPatientsPanel();
        tabbedPane.addTab("Manage Patients", patientsPanel);

        // Handle Complaints Panel
        JPanel complaintsPanel = createComplaintsPanel();
        tabbedPane.addTab("Handle Complaints", complaintsPanel);

        // Add Logout Button at bottom
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);

        // Add panels to frame
        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createDoctorsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create table for doctors
        String[] columns = {"Doctor ID", "Name", "Username", "Specialization"};
        doctorsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        doctorsTable = new JTable(doctorsTableModel);
        JScrollPane scrollPane = new JScrollPane(doctorsTable);

        // Create buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton addButton = new JButton("Add New Doctor");
        JButton scheduleButton = new JButton("Manage Schedule");

        refreshButton.addActionListener(e -> loadDoctors());
        addButton.addActionListener(e -> addNewDoctor());
        scheduleButton.addActionListener(e -> manageSchedule());

        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);
        buttonPanel.add(scheduleButton);

        // Add components to panel
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Load doctors
        loadDoctors();

        return panel;
    }

    private void loadDoctors() {
        // Clear the table
        doctorsTableModel.setRowCount(0);

        // Get all doctors
        List<Doctor> doctors = HospitalSystem.getInstance().getAllDoctors();

        // Add each doctor to the table
        for (Doctor doctor : doctors) {
            Object[] row = {
                    doctor.getUserId(),
                    doctor.getName(),
                    doctor.getUsername(),
                    doctor.getSpecialization()
            };
            doctorsTableModel.addRow(row);
        }
    }

    private void addNewDoctor() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        JTextField specializationField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Doctor ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Specialization:"));
        panel.add(specializationField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Doctor",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String specialization = specializationField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || username.isEmpty() ||
                    password.isEmpty() || specialization.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "All fields are required.",
                        "Add Doctor",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Add the doctor
            admin.addDoctor(id, username, password, name, specialization);

            JOptionPane.showMessageDialog(this,
                    "Doctor added successfully!",
                    "Add Doctor",
                    JOptionPane.INFORMATION_MESSAGE);

            // Refresh the table
            loadDoctors();
        }
    }

    private void manageSchedule() {
        int selectedRow = doctorsTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a doctor to manage schedule.",
                    "Manage Schedule",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String doctorId = (String) doctorsTableModel.getValueAt(selectedRow, 0);

        // Find the doctor
        Doctor selectedDoctor = null;
        List<Doctor> doctors = HospitalSystem.getInstance().getAllDoctors();
        for (Doctor doctor : doctors) {
            if (doctor.getUserId().equals(doctorId)) {
                selectedDoctor = doctor;
                break;
            }
        }

        if (selectedDoctor == null) {
            return;
        }

        // Show dialog to add schedule
        JTextField dayField = new JTextField();
        JTextField startHourField = new JTextField();
        JTextField endHourField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(3, 2, 5, 5));
        panel.add(new JLabel("Days from now (1-30):"));
        panel.add(dayField);
        panel.add(new JLabel("Start Hour (0-23):"));
        panel.add(startHourField);
        panel.add(new JLabel("End Hour (0-23):"));
        panel.add(endHourField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add Schedule for " + selectedDoctor.getName(),
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            try {
                int days = Integer.parseInt(dayField.getText().trim());
                int startHour = Integer.parseInt(startHourField.getText().trim());
                int endHour = Integer.parseInt(endHourField.getText().trim());

                if (days < 1 || days > 30 || startHour < 0 || startHour > 23 ||
                        endHour < 0 || endHour > 23 || startHour >= endHour) {
                    throw new NumberFormatException();
                }

                // Add the schedule
                LocalDateTime now = LocalDateTime.now();
                LocalDateTime startTime = now.plusDays(days).withHour(startHour).withMinute(0);
                LocalDateTime endTime = now.plusDays(days).withHour(endHour).withMinute(0);

                selectedDoctor.addSchedule(startTime, endTime);

                JOptionPane.showMessageDialog(this,
                        "Schedule added successfully!",
                        "Add Schedule",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                        "Please enter valid numbers for days and hours.",
                        "Add Schedule",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createPatientsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create table for patients
        String[] columns = {"Patient ID", "Name", "Username", "Contact Number"};
        patientsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        patientsTable = new JTable(patientsTableModel);
        JScrollPane scrollPane = new JScrollPane(patientsTable);

        // Create buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton addButton = new JButton("Add New Patient");

        refreshButton.addActionListener(e -> loadPatients());
        addButton.addActionListener(e -> addNewPatient());

        buttonPanel.add(refreshButton);
        buttonPanel.add(addButton);

        // Add components to panel
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Load patients
        loadPatients();

        return panel;
    }

    private void loadPatients() {
        // Clear the table
        patientsTableModel.setRowCount(0);

        // Get all patients
        List<Patient> patients = HospitalSystem.getInstance().getAllPatients();

        // Add each patient to the table
        for (Patient patient : patients) {
            Object[] row = {
                    patient.getUserId(),
                    patient.getName(),
                    patient.getUsername(),
                    patient.getContactNumber()
            };
            patientsTableModel.addRow(row);
        }
    }

    private void addNewPatient() {
        JTextField idField = new JTextField();
        JTextField nameField = new JTextField();
        JTextField usernameField = new JTextField();
        JTextField passwordField = new JTextField();
        JTextField contactField = new JTextField();

        JPanel panel = new JPanel(new GridLayout(5, 2, 5, 5));
        panel.add(new JLabel("Patient ID:"));
        panel.add(idField);
        panel.add(new JLabel("Name:"));
        panel.add(nameField);
        panel.add(new JLabel("Username:"));
        panel.add(usernameField);
        panel.add(new JLabel("Password:"));
        panel.add(passwordField);
        panel.add(new JLabel("Contact Number:"));
        panel.add(contactField);

        int result = JOptionPane.showConfirmDialog(this, panel, "Add New Patient",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String id = idField.getText().trim();
            String name = nameField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();
            String contact = contactField.getText().trim();

            if (id.isEmpty() || name.isEmpty() || username.isEmpty() ||
                    password.isEmpty() || contact.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                        "All fields are required.",
                        "Add Patient",
                        JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Add the patient
            admin.addPatient(id, username, password, name, contact);

            JOptionPane.showMessageDialog(this,
                    "Patient added successfully!",
                    "Add Patient",
                    JOptionPane.INFORMATION_MESSAGE);

            // Refresh the table
            loadPatients();
        }
    }

    private JPanel createComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create split pane for complaints
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.5);

        // Create table for complaints
        String[] columns = {"Complaint ID", "Patient", "Date Submitted", "Status"};
        complaintsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        complaintsTable = new JTable(complaintsTableModel);
        JScrollPane tableScrollPane = new JScrollPane(complaintsTable);

        // Create panel for complaint details and response
        JPanel detailsPanel = new JPanel(new BorderLayout(5, 5));

        JPanel complaintPanel = new JPanel(new BorderLayout(5, 5));
        complaintPanel.setBorder(BorderFactory.createTitledBorder("Complaint Details"));
        complaintDetailsArea = new JTextArea();
        complaintDetailsArea.setEditable(false);
        complaintPanel.add(new JScrollPane(complaintDetailsArea), BorderLayout.CENTER);

        JPanel responsePanel = new JPanel(new BorderLayout(5, 5));
        responsePanel.setBorder(BorderFactory.createTitledBorder("Response"));
        responseArea = new JTextArea();
        responsePanel.add(new JScrollPane(responseArea), BorderLayout.CENTER);

        JButton respondButton = new JButton("Submit Response");
        respondButton.addActionListener(e -> respondToComplaint());
        responsePanel.add(respondButton, BorderLayout.SOUTH);

        detailsPanel.add(complaintPanel, BorderLayout.CENTER);
        detailsPanel.add(responsePanel, BorderLayout.SOUTH);

        // Add components to split pane
        splitPane.setTopComponent(tableScrollPane);
        splitPane.setBottomComponent(detailsPanel);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadComplaints());
        buttonPanel.add(refreshButton);

        // Add table selection listener
        complaintsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displayComplaintDetails();
            }
        });

        // Add components to panel
        panel.add(splitPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Load complaints
        loadComplaints();

        return panel;
    }

    private void loadComplaints() {
        // Clear the table
        complaintsTableModel.setRowCount(0);

        // Get all complaints
        List<Complaint> complaints = HospitalSystem.getInstance().getAllComplaints();

        // Add each complaint to the table
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Complaint complaint : complaints) {
            Object[] row = {
                    complaint.getComplaintId(),
                    complaint.getPatient().getName(),
                    complaint.getDateSubmitted().format(formatter),
                    complaint.isResolved() ? "Resolved" : "Pending"
            };
            complaintsTableModel.addRow(row);
        }
    }

    private void displayComplaintDetails() {
        int selectedRow = complaintsTable.getSelectedRow();

        if (selectedRow < 0) {
            complaintDetailsArea.setText("");
            responseArea.setText("");
            return;
        }

        String complaintId = (String) complaintsTableModel.getValueAt(selectedRow, 0);

        // Find the complaint
        Complaint selectedComplaint = null;
        List<Complaint> complaints = HospitalSystem.getInstance().getAllComplaints();
        for (Complaint complaint : complaints) {
            if (complaint.getComplaintId().equals(complaintId)) {
                selectedComplaint = complaint;
                break;
            }
        }

        if (selectedComplaint != null) {
            complaintDetailsArea.setText(selectedComplaint.getDescription());
            responseArea.setText(selectedComplaint.getResponse());
            responseArea.setEditable(!selectedComplaint.isResolved());
        }
    }

    private void respondToComplaint() {
        int selectedRow = complaintsTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select a complaint to respond to.",
                    "Respond to Complaint",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String complaintId = (String) complaintsTableModel.getValueAt(selectedRow, 0);
        String status = (String) complaintsTableModel.getValueAt(selectedRow, 3);

        if (status.equals("Resolved")) {
            JOptionPane.showMessageDialog(this,
                    "This complaint has already been resolved.",
                    "Respond to Complaint",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String response = responseArea.getText().trim();

        if (response.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a response.",
                    "Respond to Complaint",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Find the complaint
        Complaint selectedComplaint = null;
        List<Complaint> complaints = HospitalSystem.getInstance().getAllComplaints();
        for (Complaint complaint : complaints) {
            if (complaint.getComplaintId().equals(complaintId)) {
                selectedComplaint = complaint;
                break;
            }
        }

        if (selectedComplaint != null) {
            admin.replyToComplaint(selectedComplaint, response);

            JOptionPane.showMessageDialog(this,
                    "Response submitted successfully!",
                    "Respond to Complaint",
                    JOptionPane.INFORMATION_MESSAGE);

            // Refresh the complaints
            loadComplaints();
        }
    }

    private void logout() {
        LoginGUI loginGUI = new LoginGUI();
        loginGUI.setVisible(true);
        this.dispose();
    }
}