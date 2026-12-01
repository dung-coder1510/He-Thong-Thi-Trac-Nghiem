package model.dao;

import java.math.BigInteger;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import model.bean.Subject;
import model.bean.SubjectTopic;

public final class CatalogDAO {

    public List<Subject> findSubjects() throws SQLException {
        String sql = "SELECT id, code, name, is_active FROM subjects ORDER BY name, id";
        List<Subject> subjects = new ArrayList<>();
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Subject subject = new Subject();
                subject.setId(BankSql.id(result, "id"));
                subject.setCode(result.getString("code"));
                subject.setName(result.getString("name"));
                subject.setActive(result.getBoolean("is_active"));
                subjects.add(subject);
            }
        }
        return subjects;
    }

    public List<SubjectTopic> findTopics() throws SQLException {
        String sql = "SELECT t.id, t.subject_id, t.name, t.is_active FROM subject_topics t"
                + " JOIN subjects s ON s.id = t.subject_id ORDER BY s.name, t.name, t.id";
        List<SubjectTopic> topics = new ArrayList<>();
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                SubjectTopic topic = new SubjectTopic();
                topic.setId(BankSql.id(result, "id"));
                topic.setSubjectId(BankSql.id(result, "subject_id"));
                topic.setName(result.getString("name"));
                topic.setActive(result.getBoolean("is_active"));
                topics.add(topic);
            }
        }
        return topics;
    }

    public boolean insertSubject(String code, String name) throws SQLException {
        String sql = "INSERT INTO subjects (code, name, created_at) VALUES (?, ?, ?)";
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, code);
            statement.setString(2, name);
            statement.setObject(3, BankSql.now());
            return statement.executeUpdate() == 1;
        } catch (SQLException error) {
            if (BankSql.duplicate(error)) return false;
            throw error;
        }
    }

    public boolean insertTopic(BigInteger subjectId, String name) throws SQLException {
        String sql = "INSERT INTO subject_topics (subject_id, name) VALUES (?, ?)";
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, subjectId);
            statement.setString(2, name);
            return statement.executeUpdate() == 1;
        } catch (SQLException error) {
            if (BankSql.duplicate(error)) return false;
            throw error;
        }
    }

    public boolean activeSubject(BigInteger subjectId) throws SQLException {
        return exists("SELECT 1 FROM subjects WHERE id = ? AND is_active = 1", subjectId, null);
    }

    public boolean activeTopic(BigInteger subjectId, BigInteger topicId) throws SQLException {
        return exists("SELECT 1 FROM subject_topics WHERE subject_id = ? AND id = ? AND is_active = 1",
                subjectId, topicId);
    }

    private static boolean exists(String sql, BigInteger subjectId, BigInteger topicId) throws SQLException {
        try (Connection connection = BankSql.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            BankSql.id(statement, 1, subjectId);
            if (topicId != null) BankSql.id(statement, 2, topicId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }
}
