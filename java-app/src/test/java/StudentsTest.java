import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Optional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class StudentsTest {

    private Connection conn;
    private Students students;

    @BeforeEach
    void preparer() throws SQLException {
        conn = Students.connect();
        try (Statement st = conn.createStatement()) {
            st.execute("TRUNCATE students RESTART IDENTITY");
        }
        students = new Students(conn);
    }

    @AfterEach
    void fermer() throws SQLException {
        conn.close();
    }

    @Test
    void ajouterEtLire() throws SQLException {
        int id = students.add("Amel", 15);
        assertEquals(Optional.of(new Students.Student("Amel", 15.0)), students.get(id));
    }

    @Test
    void etudiantInexistant() throws SQLException {
        assertEquals(Optional.empty(), students.get(999));
    }

    @Test
    void moyenne() throws SQLException {
        students.add("Amel", 10);
        students.add("Karim", 14);
        assertEquals(12.0, students.average());
    }
}
