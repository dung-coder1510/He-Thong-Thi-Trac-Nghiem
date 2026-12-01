package model.bean;

import java.math.BigInteger;

/** Represents a row in the attempt_questions table. */
public class AttemptQuestion {

    private BigInteger attemptId;
    private BigInteger questionId;
    private BigInteger questionVersionId;
    private int displayOrder;

    public BigInteger getAttemptId() {
        return attemptId;
    }

    public void setAttemptId(BigInteger attemptId) {
        this.attemptId = attemptId;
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
