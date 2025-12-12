package dao;

import db.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class EnrollmentDAO {

    public void enroll(long studentId, long classId) throws Exception {
        String sql = "INSERT IGNORE INTO enrollments(student_id, class_id) VALUES (?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, classId);
            ps.executeUpdate();
        }
    }

    public void unenroll(long studentId, long classId) throws Exception {
        String sql = "DELETE FROM enrollments WHERE student_id=? AND class_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            ps.setLong(2, classId);
            ps.executeUpdate();
        }
    }

    public List<Long> listClassIdsByStudent(long studentId) throws Exception {
        String sql = "SELECT class_id FROM enrollments WHERE student_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Long> out = new ArrayList<>();
                while (rs.next()) out.add(rs.getLong(1));
                return out;
            }
        }
    }
}
