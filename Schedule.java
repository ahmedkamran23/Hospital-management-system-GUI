import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Schedule {
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private Doctor doctor;
    private boolean isBooked;

    public Schedule(LocalDateTime startTime, LocalDateTime endTime, Doctor doctor) {
        this.startTime = startTime;
        this.endTime = endTime;
        this.doctor = doctor;
        this.isBooked = false;
    }

    public LocalDateTime getStartTime() {
        return startTime;
    }

    public LocalDateTime getEndTime() {
        return endTime;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public boolean isBooked() {
        return isBooked;
    }

    public void setBooked(boolean booked) {
        isBooked = booked;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        return "Dr. " + doctor.getName() +
                " (" + doctor.getSpecialization() + ") - " +
                startTime.format(formatter) + " to " +
                endTime.format(formatter);
    }
}