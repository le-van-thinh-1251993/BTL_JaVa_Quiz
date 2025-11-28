package bin.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import bin.model.Question;

public class QuestionDAO {
    public void insert(Question q) throws SQLException {
        String sql = "INSERT INTO Question(question, optionA, optionB, optionC, optionD, correctAnswer) VALUES(?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getQuestion());
            ps.setString(2, q.getOptionA());
            ps.setString(3, q.getOptionB());
            ps.setString(4, q.getOptionC());
            ps.setString(5, q.getOptionD());
            ps.setString(6, q.getCorrectAnswer());
            ps.executeUpdate();
        }
    }

    public void update(Question q) throws SQLException {
        String sql = "UPDATE Question SET question=?, optionA=?, optionB=?, optionC=?, optionD=?, correctAnswer=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, q.getQuestion());
            ps.setString(2, q.getOptionA());
            ps.setString(3, q.getOptionB());
            ps.setString(4, q.getOptionC());
            ps.setString(5, q.getOptionD());
            ps.setString(6, q.getCorrectAnswer());
            ps.setInt(7, q.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM Question WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Question> getAll() throws SQLException {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM Question";
        try (Connection conn = DBConnection.getConnection();
             Statement s = conn.createStatement();
             ResultSet rs = s.executeQuery(sql)) {
            while (rs.next()) {
                Question q = new Question(
                        rs.getInt("id"),
                        rs.getString("question"),
                        rs.getString("optionA"),
                        rs.getString("optionB"),
                        rs.getString("optionC"),
                        rs.getString("optionD"),
                        rs.getString("correctAnswer")
                );
                list.add(q);
            }
        }
        return list;
    }

    public List<Question> getRandom(int limit) throws SQLException {
        List<Question> list = new ArrayList<>();
        String sql = "SELECT * FROM Question ORDER BY RANDOM() LIMIT ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Question q = new Question(
                            rs.getInt("id"),
                            rs.getString("question"),
                            rs.getString("optionA"),
                            rs.getString("optionB"),
                            rs.getString("optionC"),
                            rs.getString("optionD"),
                            rs.getString("correctAnswer")
                    );
                    list.add(q);
                }
            }
        }
        return list;
    }
}
