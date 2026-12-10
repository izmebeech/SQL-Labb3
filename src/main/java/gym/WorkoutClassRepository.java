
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
