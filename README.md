# Inlämning 3 – JPA-CRUD

## Uppgift 1 och 2 – Databas och testdata

Databasen gymdb består av två tabeller: instructor och workout_class.
En instruktör kan leda flera träningspass.

SQL-skriptet tar bort databasen om den redan finns och skapar den på nytt,
vilket gör att det kan köras upprepade gånger.

Testdatan består av två instruktörer och fyra träningspass,
varav en instruktör inte leder några pass. Se innehållet i hela SQL-filen nedan.

```sql
-- uppgift 1: Databas
drop database if exists gymdb;
create database gymdb;
use gymdb;

create table instructor(
    id int primary key auto_increment,
    name varchar(255) not null,
    phone varchar(20) not null
);

create table workout_class(
    id int primary key auto_increment,
    name varchar (255) not null,
    weekday varchar(10) not null,
    start_time time not null,
    max_spots int not null check (max_spots>0),
    instructor_id int not null,
    foreign key (instructor_id) references instructor(id)
);

-- Uppgift 2: Testdata
insert into instructor (name, phone)
values ('Max Payne', '0702123456'),
       ('Anita Workout','0730123456');

select * from instructor;

insert into workout_class (name, weekday, start_time, max_spots, instructor_id)
values ('Pilates','Monday', '09:00:00', 15, 2),
       ('Yoga', 'Monday', '13:30:00', 12, 2),
       ('Kickboxing', 'Wednesday', '10:00:00', 20, 2),
       ('Qi gong', 'Friday', '17:00:00', 25, 2);

select * from workout_class;

-- Uppgift 3c Group by antal pass per instruktör

select instructor.name, count(workout_class.id) as antal_pass
from instructor
left join workout_class on instructor.id = workout_class.instructor_id
group by instructor.id, instructor.name;

-- Uppgift 3d instruktörer utan pass (left join)
select instructor.name
from instructor
left join workout_class on instructor.id = workout_class.instructor_id
where workout_class.id is null;
```


## Uppgift 3 – SQL-frågor

### 3a – Pass en viss veckodag, sorterade på starttid
```sql
select * from workout_class
where weekday = 'Monday'
order by start_time;
```

**Resultat:** 2 rader.

| id | name | weekday | start\_time | max\_spots | instructor\_id |
| :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Pilates | Monday | 09:00:00 | 15 | 2 |
| 2 | Yoga | Monday | 13:30:00 | 12 | 2 |

### 3b – Pass med instruktörens namn

```sql 
select workout_class.name, instructor.name
from workout_class
join instructor
on workout_class.instructor_id = instructor.id;
```

| name | name |
| :--- | :--- |
| Pilates | Anita Workout |
| Yoga | Anita Workout |
| Kickboxing | Anita Workout |
| Qi gong | Anita Workout |

### 3c – Antal pass per instruktör (GROUP BY)

```sql
select instructor.name, count(workout_class.id) as antal_pass
from instructor
left join workout_class on instructor.id = workout_class.instructor_id
group by instructor.id, instructor.name;
```

**Resultat:** 2 rader.

| name | antal_pass |
| :--- | :--- |
| Max Payne | 0 |
| Anita Workout | 4 |

### 3d – Instruktörer utan pass (LEFT JOIN)

```sql
select instructor.name
from instructor
left join workout_class on instructor.id = workout_class.instructor_id
where workout_class.id is null;
```

**Resultat:** 1 rad.

| name |
| :--- |
| Max Payne |


## Uppgift 4 – Entiteter

Entiteterna Instructor och WorkoutClass är mappade med Jakarta Persistence
och Hibernate 7.

Relationen mellan entiteterna är dubbelriktad och använder @OneToMany
i Instructor och @ManyToOne i WorkoutClass.

### Instructor.java

```java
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

```
### WorkoutClass.java

```java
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

```

## Uppgift 5 – WorkoutClassRepository

Repository-klassen hanterar CRUD-operationer med hjälp av JPA och EntityManager.

Skrivande operationer utförs inom transaktioner med commit vid lyckad
operation och rollback vid fel. EntityManagern stängs automatiskt med hjälp av en
try-with-resources.

Metoden findByWeekday använder JPQL med en namngiven parameter för att undvika strängsammanfogning.

### WorkoutClassRepository.java

```java

package gym;

import jakarta.persistence.*;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

// Uppgift 5 – WorkoutClassRepository

public class WorkoutClassRepository {

    private final EntityManagerFactory emf;

    public WorkoutClassRepository(EntityManagerFactory emf) {
        this.emf = emf;
    }

    // Create – Save a new workout class
    public void create(WorkoutClass workoutClass) {
        try (EntityManager em = emf.createEntityManager()) {
            EntityTransaction tx = em.getTransaction();

            try {
                tx.begin();               // Starts the transaction.
                em.persist(workoutClass); // Makes the object persistent.
                tx.commit();              // Makes the database changes permanent.

            } catch (Exception e) {
                if (tx.isActive()) {      // Checks if the transaction is active.
                    tx.rollback();        // Undoes uncommitted database changes.
                }
                throw e;                  // Passes the exception onwards.
            }
        }
    }

    // FindById – Find a specific workout class
    public WorkoutClass findById(int id) {
        try (var em = emf.createEntityManager()) {
            return em.find(WorkoutClass.class, id);
        }
    }

    // FindAll – Retrieve all workout classes
    public List<WorkoutClass> findAll() {
        try (var em = emf.createEntityManager()) {
            return em.createQuery("select w from WorkoutClass w",
                            WorkoutClass.class)
                    .getResultList();
        }
    }

    // Update – Modify an existing workout class
    public WorkoutClass update(WorkoutClass workoutClass) {
        return inTransaction(em -> em.merge(workoutClass));
    }

    // Delete – Remove a workout class
    public void delete(int id) {
        inTransactionVoid(em -> {
            var workoutClass = em.find(WorkoutClass.class, id);

            if (workoutClass != null) {
                em.remove(workoutClass);
            }
        });
    }

    // FindByWeekday – Find workout classes on a specific weekday
    public List<WorkoutClass> findByWeekday(String weekday) {
        try (var em = emf.createEntityManager()) {
            return em.createQuery(
                            "select w from WorkoutClass w where w.weekday = :weekday",
                            WorkoutClass.class)
                    .setParameter("weekday", weekday)
                    .getResultList();
        }
    }

    // Transaction helper – Without return value
    public void inTransactionVoid(Consumer<EntityManager> work) {
        try (EntityManager em = emf.createEntityManager()) {
            var tx = em.getTransaction();

            try {
                tx.begin();

                work.accept(em);

                tx.commit();
            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }

    // Transaction helper – With return value
    public <T> T inTransaction(Function<EntityManager, T> work) {
        try (EntityManager em = emf.createEntityManager()) {
            var tx = em.getTransaction();

            try {
                tx.begin();

                T result = work.apply(em);

                tx.commit();
                return result;

            } catch (Exception e) {
                if (tx.isActive()) {
                    tx.rollback();
                }
                throw e;
            }
        }
    }
}

```

## Uppgift 6 – Main

Main-klassen demonstrerar samtliga CRUD-operationer samt sökning
efter träningspass på en specifik veckodag.

Ett rollback-test utförs genom att försöka skapa ett träningspass
med ett negativt antal platser, vilket bryter mot databasens
CHECK-villkor.

Databasens lösenord hämtas från miljövariabeln gymdb_password
och är därför inte hårdkodat i projektet.

### Main.java

```java
package gym;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.time.LocalTime;
import java.util.Map;

public class Main {
    static void main() {
        Map<String, Object> properties = Map.of(
                "jakarta.persistence.jdbc.password",
                System.getenv("gymdb_password")
        );

        try (EntityManagerFactory emf =
                     Persistence.createEntityManagerFactory("gymdb", properties)) {

            IO.println("Hibernate connected successfully!");

            WorkoutClassRepository repository = new WorkoutClassRepository(emf);
            // Uppgift 6 – Demonstration av CRUD-operationer

            // FindById
            WorkoutClass workout = repository.findById(1);

            IO.println("Workout: " + workout.getName());

            // FindAll
            IO.println("\nAll workout classes:");

            for (WorkoutClass workoutClass : repository.findAll()) {
                IO.println(workoutClass.getName());
            }

            // FindByWeekday
            IO.println("\nWorkout classes on Monday:");

            for (WorkoutClass workoutClass : repository.findByWeekday("Monday")) {
                IO.println(workoutClass.getName());
            }

            // Create
            IO.println("\nCreating a new workout class:");

            WorkoutClass newWorkout = new WorkoutClass(
                    "Zumba",
                    "Thursday",
                    LocalTime.of(14, 0),
                    20,
                    workout.getInstructor()
            );

            repository.create(newWorkout);

            IO.println("Created: " + newWorkout.getName());
            IO.println("Generated ID: " + newWorkout.getId());

            // Update
            IO.println("\nUpdating workout class:");

            newWorkout.setMaxSpots(30);
            repository.update(newWorkout);

            WorkoutClass updatedWorkout = repository.findById(newWorkout.getId());

            IO.println("Updated: " + updatedWorkout.getName());
            IO.println("Max spots: " + updatedWorkout.getMaxSpots());

            // Delete
            IO.println("\nDeleting workout class:");

            repository.delete(newWorkout.getId());

            if (repository.findById(newWorkout.getId()) == null) {
                IO.println("Workout class successfully deleted.");
            } else {
                IO.println("Deletion failed.");
            }

            // Test rollback
            IO.println("\nTesting rollback:");

            try {
                WorkoutClass invalidWorkout = new WorkoutClass(
                        "Moonlight dancing with spiders",
                        "Saturday",
                        LocalTime.of(16, 45),
                        -10,
                        workout.getInstructor()
                );

                repository.create(invalidWorkout);
                IO.println("Rollback test failed: invalid workout was created.");

            } catch (Exception e) {
                IO.println("Creation failed as expected: " + e.getMessage());
            }

            IO.println("Number of workout classes: " + repository.findAll().size());
        }
    }
}

```

## Testresultat

- SQL-skriptet har körts upprepade gånger utan fel.
- Samtliga sex repository-metoder har testats med lyckat resultat.
- Rollback-testet genomfördes genom att försöka skapa ett träningspass med ett negativt antal platser.
- Databasen nekade insättningen enligt CHECK-villkoret.
- Efter samtliga tester återstod de fyra ursprungliga träningspassen.
- Programmet avslutades med exit code 0.

