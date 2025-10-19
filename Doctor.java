import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Doctor extends User {
    private String specialization;
    private List<Schedule> schedules;

    public Doctor(String userId, String username, String password, String name, String specialization) {
        super(userId, username, password, name);
        this.specialization = specialization;
        this.schedules = new ArrayList<>();
    }

    public String getSpecialization() {
        return specialization;
    }

    public List<Schedule> getSchedules() {
        return schedules;
    }

    // Original method - let's keep this for compatibility
    public void addSchedule(LocalDateTime startTime, LocalDateTime endTime) {
        schedules.add(new Schedule(startTime, endTime, this));
    }

    // Add a new overloaded method that accepts a Schedule object
    public void addSchedule(Schedule schedule) {
        schedules.add(schedule);
    }

    public void removeSchedule(Schedule schedule) {
        schedules.remove(schedule);
    }
}