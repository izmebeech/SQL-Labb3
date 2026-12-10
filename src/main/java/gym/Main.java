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
