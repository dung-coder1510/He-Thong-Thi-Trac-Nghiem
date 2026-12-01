package model.bean;

import java.math.BigInteger;

/** Represents a row in the test_selection_rules table. */
public class TestSelectionRule {

    private BigInteger testVersionId;
    private int questionCount;
    private BigInteger topicId;
    private String difficulty;

    public BigInteger getTestVersionId() {
        return testVersionId;
    }

    public void setTestVersionId(BigInteger testVersionId) {
        this.testVersionId = testVersionId;
    }

    public int getQuestionCount() {
        return questionCount;
    }

    public void setQuestionCount(int questionCount) {
        this.questionCount = questionCount;
    }

    public BigInteger getTopicId() {
        return topicId;
    }

    public void setTopicId(BigInteger topicId) {
        this.topicId = topicId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }
}
