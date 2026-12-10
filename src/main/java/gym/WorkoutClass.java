package gym;

import jakarta.persistence.*;

import java.time.LocalTime;


// Uppgift 4 entiteter
@Entity
@Table(name = "workout_class")
public class WorkoutClass {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String weekday;
    @Column(name = "start_time")        //@column för att ändå kunna namnge med camelCase i java
    private LocalTime startTime;
    @Column(name = "max_spots")
    private int maxSpots;

    @ManyToOne
    @JoinColumn(name = "instructor_id")
    private Instructor instructor;

    public WorkoutClass() {
    }

    public WorkoutClass(String name, String weekday, LocalTime startTime, int maxSpots, Instructor instructor) {
        this.name = name;
        this.weekday = weekday;
        this.startTime = startTime;
        this.maxSpots = maxSpots;
        this.instructor = instructor;
    }

    public Integer getId() {
        return id;
    }
    // Name
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
    // Weekday
    public String getWeekday() {
        return weekday;
    }

    public void setWeekday(String weekday) {
        this.weekday = weekday;
    }
    // Time
    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }
    // Max spots
    public int getMaxSpots() {
        return maxSpots;
    }

    public void setMaxSpots(int maxSpots) {
        this.maxSpots = maxSpots;
    }
    // Instructor
    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }
}
