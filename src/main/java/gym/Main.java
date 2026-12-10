package gym;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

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
        }
    }
}

