package dao;

import db.DBConnection;
import model.Section;
import model.Student;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {


    public List<Student> listStudents() throws SQLException {
        String sql = "SELECT student_id, first_name, last_name FROM students ORDER BY student_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Student> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Student(rs.getLong(1), rs.getString(2), rs.getString(3)));
            }
            return out;
        }
    }


    public List<Section> listSessionsByStudent(long studentId) throws SQLException {
        String sql = """
            SELECT s.session_id,
                   CONCAT(c.title,' @ ',DATE_FORMAT(s.start_time,'%m-%d %H:%i')) AS label
            FROM enrollments e
            JOIN sessions s ON s.class_id = e.class_id
            JOIN classes  c ON c.class_id = s.class_id
            WHERE e.student_id = ?
            ORDER BY s.start_time
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Section> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Section(rs.getLong(1), rs.getString(2)));
                }
                return out;
            }
        }
    }


    public List<Student> listStudentsBySession(long sessionId) throws SQLException {
        String sql = """
            SELECT st.student_id, st.first_name, st.last_name
            FROM sessions s
            JOIN enrollments e ON e.class_id = s.class_id
            JOIN students   st ON st.student_id = e.student_id
            WHERE s.session_id = ?
            ORDER BY st.student_id
        """;
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, sessionId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Student(rs.getLong(1), rs.getString(2), rs.getString(3)));
                }
                return out;
            }
        }
    }

    // ========== CRUD ==========
    public long insertStudent(String first, String last) throws SQLException {
        String sql = "INSERT INTO students(first_name,last_name) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, first);
            ps.setString(2, last);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        }
        return -1;
    }

    public int updateStudent(long id, String first, String last) throws SQLException {
        String sql = "UPDATE students SET first_name=?, last_name=? WHERE student_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, first);
            ps.setString(2, last);
            ps.setLong(3, id);
            return ps.executeUpdate();
        }
    }

    public int deleteStudent(long id) throws SQLException {
        // 注意：若 enrollments 有外键依赖，需先清 enrollments 或设置外键级联
        String sql = "DELETE FROM students WHERE student_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            return ps.executeUpdate();
        }
    }

    // ========== 搜索 & 单查 ==========
    public List<Student> searchStudents(String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        String sql = "SELECT student_id, first_name, last_name FROM students " +
                "WHERE first_name LIKE ? OR last_name LIKE ? ORDER BY student_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                List<Student> out = new ArrayList<>();
                while (rs.next()) {
                    out.add(new Student(rs.getLong(1), rs.getString(2), rs.getString(3)));
                }
                return out;
            }
        }
    }

    public Student getById(long id) throws SQLException {
        String sql = "SELECT student_id, first_name, last_name FROM students WHERE student_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Student(rs.getLong(1), rs.getString(2), rs.getString(3));
                }
            }
        }
        return null;
    }
    public void createStudentLoginAndBind(long studentId, String name, String email, String passwordPlain) throws Exception {
        String sqlUser = "INSERT INTO users(role,name,email,password_hash) VALUES ('STUDENT',?,?,?)";
        String sqlBind = "INSERT INTO student_accounts(student_id,user_id) VALUES(?,?) ON DUPLICATE KEY UPDATE user_id=VALUES(user_id)";

        try (var c = db.DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try (var ps1 = c.prepareStatement(sqlUser, java.sql.Statement.RETURN_GENERATED_KEYS)) {
                ps1.setString(1, name);
                ps1.setString(2, email);
                ps1.setString(3, passwordPlain);
                ps1.executeUpdate();
                long userId;
                try (var keys = ps1.getGeneratedKeys()) { keys.next(); userId = keys.getLong(1); }

                try (var ps2 = c.prepareStatement(sqlBind)) {
                    ps2.setLong(1, studentId);
                    ps2.setLong(2, userId);
                    ps2.executeUpdate();
                }
                c.commit();
            } catch (Exception e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

}
