package model.bean;

import java.math.BigInteger;

/** Represents a row in the test_version_questions table. */
public class TestVersionQuestion {

    private BigInteger testVersionId;
    private BigInteger questionId;
    private BigInteger questionVersionId;
    private int displayOrder;

    public BigInteger getTestVersionId() {
        return testVersionId;
    }

    public void setTestVersionId(BigInteger testVersionId) {
        this.testVersionId = testVersionId;
    }

    public BigInteger getQuestionId() {
        return questionId;
    }

    public void setQuestionId(BigInteger questionId) {
        this.questionId = questionId;
    }

    public BigInteger getQuestionVersionId() {
        return questionVersionId;
    }

    public void setQuestionVersionId(BigInteger questionVersionId) {
        this.questionVersionId = questionVersionId;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }
}
