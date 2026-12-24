import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class Students {

    public record Student(String name, double grade) {}

    private final Connection conn;

    public Students(Connection conn) {
        this.conn = conn;
    }

    public static Connection connect() throws SQLException {
        return DriverManager.getConnection(
                "jdbc:postgresql://localhost:5432/tp", "postgres", "postgres");
    }

    public int add(String name, double grade) throws SQLException {
        String sql = "INSERT INTO students (name, grade) VALUES (?, ?) RETURNING id";
        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setString(1, name);
            st.setDouble(2, grade);
            try (ResultSet rs = st.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    public Optional<Student> get(int id) throws SQLException {
        String sql = "SELECT name, grade FROM students WHERE id = ?";
        try (PreparedStatement st = conn.prepareStatement(sql)) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new Student(rs.getString("name"), rs.getDouble("grade")));
            }
        }
    }

    /** Moyenne des notes (0 si la table est vide). */
    public double average() throws SQLException {
        try (PreparedStatement st = conn.prepareStatement("SELECT AVG(grade) FROM students");
             ResultSet rs = st.executeQuery()) {
            rs.next();
            return rs.getDouble(1);
        }
    }
}
