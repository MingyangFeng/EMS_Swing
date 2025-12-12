package dao;

import db.DBConnection;
import model.Section; // 复用 Section(id,label) 作为简单的 class 列表展示

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClassDAO {


    public List<Section> listClasses() throws SQLException {
        String sql = "SELECT class_id, title FROM classes ORDER BY class_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Section> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Section(rs.getLong(1), rs.getString(2)));
            }
            return out;
        }
    }

    public long insertClass(String title, Long levelId) throws SQLException {
        String sql = "INSERT INTO classes(title, level_id) VALUES (?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title);
            if (levelId == null) ps.setNull(2, Types.BIGINT);
            else ps.setLong(2, levelId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getLong(1);
            }
        }
        return -1;
    }

    public int updateClass(long classId, String title, Long levelId) throws SQLException {
        String sql = "UPDATE classes SET title=?, level_id=? WHERE class_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, title);
            if (levelId == null) ps.setNull(2, Types.BIGINT);
            else ps.setLong(2, levelId);
            ps.setLong(3, classId);
            return ps.executeUpdate();
        }
    }

    public int deleteClass(long classId) throws SQLException {

        String sql = "DELETE FROM classes WHERE class_id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setLong(1, classId);
            return ps.executeUpdate();
        }
    }
}
