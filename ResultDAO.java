package bin.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import bin.model.Result;

public class ResultDAO {
    public void insert(Result r) throws SQLException {
        String sql = "INSERT INTO Result(username, score, total, examDate) VALUES(?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, r.getUsername());
            ps.setInt(2, r.getScore());
            ps.setInt(3, r.getTotal());
            ps.setString(4, r.getExamDate());
            ps.executeUpdate();
        }
    }

    public List<Result> getAll() throws SQLException {
        List<Result> list = new ArrayList<>();
        String sql = "SELECT * FROM Result ORDER BY id DESC";
        try (Connection conn = DBConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Result r = new Result();
                r.setId(rs.getInt("id"));
                r.setUsername(rs.getString("username"));
                r.setScore(rs.getInt("score"));
                r.setTotal(rs.getInt("total"));
                r.setExamDate(rs.getString("examDate"));
                list.add(r);
            }
        }
        return list;
    }
}
