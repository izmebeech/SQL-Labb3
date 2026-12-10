package gym;

import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

// Uppgift 4 – Entiteter

@Entity
@Table(name = "instructor")
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String name;
    private String phone;
    @OneToMany(mappedBy = "instructor")
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Instructor() {
    }

    public Instructor(String name, String phone) {
        this.name = name;
        this.phone = phone;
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
    // Phone number
    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

}
