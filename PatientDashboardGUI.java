import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PatientDashboardGUI extends JFrame {
    private Patient patient;
    private JTabbedPane tabbedPane;
    private JTable appointmentsTable;
    private DefaultTableModel appointmentsTableModel;
    private JTable schedulesTable;
    private DefaultTableModel schedulesTableModel;
    private JTextArea followUpNotesArea;
    private JTextField currentPasswordField;
    private JTextField newPasswordField;
    private JTextField confirmPasswordField;
    private JTextArea complaintTextArea;

    // New components for viewing complaint responses
    private JTable complaintsTable;
    private DefaultTableModel complaintsTableModel;
    private JTextArea complaintDetailsArea;
    private JTextArea responseDetailsArea;

    public PatientDashboardGUI(Patient patient) {
        this.patient = patient;
        setTitle("Patient Dashboard - " + patient.getName());
        setSize(800, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        initComponents();
    }

    private void initComponents() {
        tabbedPane = new JTabbedPane();

        // My Appointments Panel
        JPanel appointmentsPanel = createAppointmentsPanel();
        tabbedPane.addTab("My Appointments", appointmentsPanel);

        // Doctor Schedules Panel
        JPanel schedulesPanel = createSchedulesPanel();
        tabbedPane.addTab("Doctor Schedules", schedulesPanel);

        // Follow-up Notes Panel
        JPanel followUpPanel = createFollowUpPanel();
        tabbedPane.addTab("Follow-up Notes", followUpPanel);

        // Change Password Panel
        JPanel passwordPanel = createPasswordPanel();
        tabbedPane.addTab("Change Password", passwordPanel);

        // Submit Complaint Panel
        JPanel complaintPanel = createComplaintPanel();
        tabbedPane.addTab("Submit Complaint", complaintPanel);

        // New panel to view complaint responses
        JPanel viewComplaintsPanel = createViewComplaintsPanel();
        tabbedPane.addTab("View Complaints", viewComplaintsPanel);

        // Add Logout Button at bottom
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());
        bottomPanel.add(logoutButton);

        // Add panels to frame
        add(tabbedPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private JPanel createAppointmentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create table for appointments
        String[] columns = {"Appointment ID", "Doctor", "Date & Time", "Status"};
        appointmentsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appointmentsTable = new JTable(appointmentsTableModel);
        JScrollPane scrollPane = new JScrollPane(appointmentsTable);

        // Create button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        JButton bookButton = new JButton("Book New Appointment");
        JButton cancelButton = new JButton("Cancel Selected Appointment");

        refreshButton.addActionListener(e -> loadAppointments());
        bookButton.addActionListener(e -> bookNewAppointment());
        cancelButton.addActionListener(e -> cancelAppointment());

        buttonPanel.add(refreshButton);
        buttonPanel.add(bookButton);
        buttonPanel.add(cancelButton);

        // Add components to panel
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Load appointments
        loadAppointments();

        return panel;
    }

    private void loadAppointments() {
        // Clear the table
        appointmentsTableModel.setRowCount(0);

        // Load appointments from patient
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Appointment appointment : patient.getAppointments()) {
            Object[] row = {
                    appointment.getAppointmentId(),
                    appointment.getDoctor().getName() + " (" + appointment.getDoctor().getSpecialization() + ")",
                    appointment.getAppointmentTime().format(formatter),
                    appointment.getStatus()
            };
            appointmentsTableModel.addRow(row);
        }
    }

    private void bookNewAppointment() {
        List<Schedule> availableSchedules = HospitalSystem.getInstance().getAvailableSchedules();

        if (availableSchedules.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No available schedules found.",
                    "Book Appointment",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        // Convert schedules to array for JComboBox
        String[] scheduleStrings = new String[availableSchedules.size()];
        for (int i = 0; i < availableSchedules.size(); i++) {
            scheduleStrings[i] = availableSchedules.get(i).toString();
        }

        String selectedSchedule = (String) JOptionPane.showInputDialog(
                this,
                "Choose an available time slot:",
                "Book Appointment",
                JOptionPane.QUESTION_MESSAGE,
                null,
                scheduleStrings,
                scheduleStrings[0]);

        if (selectedSchedule != null) {
            // Find selected schedule
            int index = -1;
            for (int i = 0; i < scheduleStrings.length; i++) {
                if (scheduleStrings[i].equals(selectedSchedule)) {
                    index = i;
                    break;
                }
            }

            if (index >= 0) {
                Schedule schedule = availableSchedules.get(index);
                Doctor doctor = schedule.getDoctor();
                LocalDateTime appointmentTime = schedule.getStartTime();

                // Create appointment
                Appointment appointment = HospitalSystem.getInstance().createAppointment(
                        patient, doctor, appointmentTime);

                // Mark schedule as booked
                schedule.setBooked(true);

                JOptionPane.showMessageDialog(this,
                        "Appointment booked successfully!",
                        "Book Appointment",
                        JOptionPane.INFORMATION_MESSAGE);

                // Refresh appointments list
                loadAppointments();
            }
        }
    }

    private void cancelAppointment() {
        int selectedRow = appointmentsTable.getSelectedRow();

        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this,
                    "Please select an appointment to cancel.",
                    "Cancel Appointment",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        String appointmentId = (String) appointmentsTableModel.getValueAt(selectedRow, 0);
        String status = (String) appointmentsTableModel.getValueAt(selectedRow, 3);

        if (!status.equals("SCHEDULED")) {
            JOptionPane.showMessageDialog(this,
                    "Only scheduled appointments can be cancelled.",
                    "Cancel Appointment",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Find the appointment
        Appointment appointmentToCancel = null;
        for (Appointment appointment : patient.getAppointments()) {
            if (appointment.getAppointmentId().equals(appointmentId)) {
                appointmentToCancel = appointment;
                break;
            }
        }

        if (appointmentToCancel != null) {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Are you sure you want to cancel this appointment?",
                    "Cancel Appointment",
                    JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                appointmentToCancel.setStatus("CANCELLED");
                JOptionPane.showMessageDialog(this,
                        "Appointment cancelled successfully!",
                        "Cancel Appointment",
                        JOptionPane.INFORMATION_MESSAGE);
                loadAppointments();
            }
        }
    }

    private JPanel createSchedulesPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create table for doctor schedules
        String[] columns = {"Doctor", "Specialization", "Start Time", "End Time", "Status"};
        schedulesTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        schedulesTable = new JTable(schedulesTableModel);
        JScrollPane scrollPane = new JScrollPane(schedulesTable);

        // Create button for refreshing
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh Schedules");
        refreshButton.addActionListener(e -> loadSchedules());
        buttonPanel.add(refreshButton);

        // Add components to panel
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Load schedules
        loadSchedules();

        return panel;
    }

    private void loadSchedules() {
        // Clear the table
        schedulesTableModel.setRowCount(0);

        // Get all doctors
        List<Doctor> doctors = HospitalSystem.getInstance().getAllDoctors();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // Add each schedule to the table
        for (Doctor doctor : doctors) {
            for (Schedule schedule : doctor.getSchedules()) {
                Object[] row = {
                        doctor.getName(),
                        doctor.getSpecialization(),
                        schedule.getStartTime().format(formatter),
                        schedule.getEndTime().format(formatter),
                        schedule.isBooked() ? "Booked" : "Available"
                };
                schedulesTableModel.addRow(row);
            }
        }
    }

    private JPanel createFollowUpPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create combo box for selecting appointments
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel appointmentLabel = new JLabel("Select Appointment:");
        JComboBox<String> appointmentComboBox = new JComboBox<>();

        // Load appointments for the combo box
        for (Appointment appointment : patient.getAppointments()) {
            appointmentComboBox.addItem(appointment.toString());
        }

        topPanel.add(appointmentLabel);
        topPanel.add(appointmentComboBox);

        // Create text area for follow-up notes
        followUpNotesArea = new JTextArea();
        followUpNotesArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(followUpNotesArea);

        // Action listener for when appointment is selected
        appointmentComboBox.addActionListener(e -> {
            int selectedIndex = appointmentComboBox.getSelectedIndex();
            if (selectedIndex >= 0 && selectedIndex < patient.getAppointments().size()) {
                Appointment selectedAppointment = patient.getAppointments().get(selectedIndex);
                followUpNotesArea.setText(selectedAppointment.getFollowUpNotes());
            }
        });

        // Add components to panel
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPasswordPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create form for changing password
        JPanel formPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        JLabel currentPasswordLabel = new JLabel("Current Password:");
        currentPasswordField = new JTextField();

        JLabel newPasswordLabel = new JLabel("New Password:");
        newPasswordField = new JTextField();

        JLabel confirmPasswordLabel = new JLabel("Confirm Password:");
        confirmPasswordField = new JTextField();

        formPanel.add(currentPasswordLabel);
        formPanel.add(currentPasswordField);
        formPanel.add(newPasswordLabel);
        formPanel.add(newPasswordField);
        formPanel.add(confirmPasswordLabel);
        formPanel.add(confirmPasswordField);

        // Create button for changing password
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton changePasswordButton = new JButton("Change Password");
        changePasswordButton.addActionListener(e -> changePassword());
        buttonPanel.add(changePasswordButton);

        // Add components to panel
        panel.add(formPanel, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void changePassword() {
        String currentPassword = currentPasswordField.getText();
        String newPassword = newPasswordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        // Validate inputs
        if (currentPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "All fields are required.",
                    "Change Password",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!currentPassword.equals(patient.getPassword())) {
            JOptionPane.showMessageDialog(this,
                    "Current password is incorrect.",
                    "Change Password",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!newPassword.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                    "New password and confirmation do not match.",
                    "Change Password",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Change the password
        patient.setPassword(newPassword);

        JOptionPane.showMessageDialog(this,
                "Password changed successfully!",
                "Change Password",
                JOptionPane.INFORMATION_MESSAGE);

        // Clear fields
        currentPasswordField.setText("");
        newPasswordField.setText("");
        confirmPasswordField.setText("");
    }

    private JPanel createComplaintPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create text area for complaint
        JLabel complaintLabel = new JLabel("Enter your complaint:");
        complaintTextArea = new JTextArea();
        JScrollPane scrollPane = new JScrollPane(complaintTextArea);

        // Create button for submitting complaint
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        JButton submitButton = new JButton("Submit Complaint");
        submitButton.addActionListener(e -> submitComplaint());
        buttonPanel.add(submitButton);

        // Add components to panel
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(complaintLabel);

        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void submitComplaint() {
        String complaintText = complaintTextArea.getText().trim();

        if (complaintText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please enter your complaint.",
                    "Submit Complaint",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Submit the complaint
        HospitalSystem.getInstance().submitComplaint(patient, complaintText);

        JOptionPane.showMessageDialog(this,
                "Complaint submitted successfully!",
                "Submit Complaint",
                JOptionPane.INFORMATION_MESSAGE);

        // Clear the text area
        complaintTextArea.setText("");

        // Refresh complaints in the view tab
        loadComplaints();
    }

    // New method for creating the complaints view panel
    private JPanel createViewComplaintsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Create split pane for better UI organization
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT);
        splitPane.setResizeWeight(0.4);

        // Create table for complaints
        String[] columns = {"Complaint ID", "Date Submitted", "Status"};
        complaintsTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        complaintsTable = new JTable(complaintsTableModel);
        JScrollPane tableScrollPane = new JScrollPane(complaintsTable);

        // Create details panel
        JPanel detailsPanel = new JPanel(new GridLayout(2, 1, 5, 5));

        // Panel for complaint details
        JPanel complaintPanel = new JPanel(new BorderLayout(5, 5));
        complaintPanel.setBorder(BorderFactory.createTitledBorder("Your Complaint"));
        complaintDetailsArea = new JTextArea(5, 30);
        complaintDetailsArea.setEditable(false);
        complaintPanel.add(new JScrollPane(complaintDetailsArea), BorderLayout.CENTER);

        // Panel for response details
        JPanel responsePanel = new JPanel(new BorderLayout(5, 5));
        responsePanel.setBorder(BorderFactory.createTitledBorder("Admin Response"));
        responseDetailsArea = new JTextArea(5, 30);
        responseDetailsArea.setEditable(false);
        responsePanel.add(new JScrollPane(responseDetailsArea), BorderLayout.CENTER);

        detailsPanel.add(complaintPanel);
        detailsPanel.add(responsePanel);

        // Add selection listener to the table
        complaintsTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                displayComplaintDetails();
            }
        });

        // Add components to split pane
        splitPane.setTopComponent(tableScrollPane);
        splitPane.setBottomComponent(detailsPanel);

        // Add refresh button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadComplaints());
        buttonPanel.add(refreshButton);

        // Add components to panel
        panel.add(splitPane, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        // Load complaints
        loadComplaints();

        return panel;
    }

    // Method to load patient's complaints
    private void loadComplaints() {
        // Clear table
        complaintsTableModel.setRowCount(0);

        // Format date
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        // Add each complaint to the table
        for (Complaint complaint : patient.getComplaints()) {
            Object[] row = {
                    complaint.getComplaintId(),
                    complaint.getDateSubmitted().format(formatter),
                    complaint.isResolved() ? "Answered" : "Pending"
            };
            complaintsTableModel.addRow(row);
        }
    }

    // Method to display selected complaint details
    private void displayComplaintDetails() {
        int selectedRow = complaintsTable.getSelectedRow();

        if (selectedRow < 0) {
            complaintDetailsArea.setText("");
            responseDetailsArea.setText("");
            return;
        }

        String complaintId = (String) complaintsTableModel.getValueAt(selectedRow, 0);

        // Find selected complaint
        for (Complaint complaint : patient.getComplaints()) {
            if (complaint.getComplaintId().equals(complaintId)) {
                // Display complaint and response
                complaintDetailsArea.setText(complaint.getDescription());
                responseDetailsArea.setText(complaint.getResponse().isEmpty() ?
                        "No response yet." : complaint.getResponse());
                break;
            }
        }
    }

    private void logout() {
        LoginGUI loginGUI = new LoginGUI();
        loginGUI.setVisible(true);
        this.dispose();
    }
}