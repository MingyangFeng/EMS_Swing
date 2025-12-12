package dao;

import db.DBConnection;
import model.Level;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class LevelDAO {
    public List<Level> listLevels() throws SQLException {
        String sql = "SELECT level_id, code, name FROM levels ORDER BY level_id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Level> out = new ArrayList<>();
            while (rs.next()) {
                out.add(new Level(rs.getLong(1), rs.getString(2), rs.getString(3)));
            }
            return out;
        }
    }
}
