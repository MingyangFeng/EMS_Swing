package dao;

import db.DBConnection;
import model.Section;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SectionDAO {

    // Courses (use Section as id=class_id, label=title)
    public List<Section> listClasses() throws SQLException {
        String sql = "SELECT class_id, title FROM classes ORDER BY class_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Section> out = new ArrayList<>();
            while (rs.next()) out.add(new Section(rs.getLong(1), rs.getString(2)));
            return out;
        }
    }

    // Course -> Sessions
    public List<Section> listSessionsByClass(long classId) throws SQLException {
        String sql = """
            SELECT session_id,
                   CONCAT(DATE_FORMAT(start_time,'%Y-%m-%d %H:%i'),' - ',DATE_FORMAT(end_time,'%H:%i')) AS label
            FROM sessions
            WHERE class_id = ?
            ORDER BY start_time
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, classId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Section> out = new ArrayList<>();
                while (rs.next()) out.add(new Section(rs.getLong(1), rs.getString(2)));
                return out;
            }
        }
    }

    // Instructors (id=instructor_id, label=name)
    public List<Section> listInstructors() throws SQLException {
        String sql = """
            SELECT i.instructor_id, u.name
            FROM instructors i JOIN users u ON u.user_id = i.instructor_id
            ORDER BY i.instructor_id
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Section> out = new ArrayList<>();
            while (rs.next()) out.add(new Section(rs.getLong(1), rs.getString(2)));
            return out;
        }
    }

    // Instructor -> Sessions
    public List<Section> listSessionsByInstructor(long instructorId) throws SQLException {
        String sql = """
            SELECT s.session_id,
                   CONCAT(c.title,' @ ',DATE_FORMAT(s.start_time,'%m-%d %H:%i')) AS label
            FROM sessions s
            JOIN classes c ON c.class_id = s.class_id
            WHERE s.instructor_id = ?
            ORDER BY s.start_time
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, instructorId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Section> out = new ArrayList<>();
                while (rs.next()) out.add(new Section(rs.getLong(1), rs.getString(2)));
                return out;
            }
        }
    }

    // All sessions (for sections tab & overview combo)
    public List<Section> listAllSessions() throws SQLException {
        String sql = """
            SELECT s.session_id,
                   CONCAT(c.title,' @ ',DATE_FORMAT(s.start_time,'%m-%d %H:%i')) AS label
            FROM sessions s
            JOIN classes c ON c.class_id = s.class_id
            ORDER BY s.start_time
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Section> out = new ArrayList<>();
            while (rs.next()) out.add(new Section(rs.getLong(1), rs.getString(2)));
            return out;
        }
    }

    // Overview text for a session
    public String overviewForSession(long sessionId) throws SQLException {
        String sql = """
            SELECT 
              c.title AS course_title,
              DATE_FORMAT(s.start_time,'%Y-%m-%d %H:%i') AS begin_time,
              DATE_FORMAT(s.end_time,'%H:%i') AS end_time,
              u.name AS instructor_name,
              COALESCE(GROUP_CONCAT(CONCAT(st.first_name,' ',st.last_name)
                       ORDER BY st.student_id SEPARATOR ', '),'(no students)') AS students
            FROM sessions s
            JOIN classes c ON c.class_id = s.class_id
            LEFT JOIN instructors i ON i.instructor_id = s.instructor_id
            LEFT JOIN users u ON u.user_id = i.instructor_id
            LEFT JOIN enrollments e ON e.class_id = s.class_id
            LEFT JOIN students st ON st.student_id = e.student_id
            WHERE s.session_id = ?
            GROUP BY s.session_id, c.title, s.start_time, s.end_time, u.name
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "No such session.";
                return "Course: " + rs.getString("course_title") +
                        "\nSection time: " + rs.getString("begin_time") + " - " + rs.getString("end_time") +
                        "\nTeacher: " + (rs.getString("instructor_name")==null? "(unassigned)":rs.getString("instructor_name")) +
                        "\nStudents: " + rs.getString("students");
            }
        }
    }
}
