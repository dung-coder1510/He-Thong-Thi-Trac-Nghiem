package model.bean;

import java.math.BigInteger;
import java.time.LocalDateTime;

/** Represents a row in the attempt_answers table. */
public class AttemptAnswer {

    private BigInteger attemptId;
    private BigInteger questionId;
    private BigInteger questionVersionId;
    private BigInteger optionId;
    private LocalDateTime savedAt;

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

    public BigInteger getOptionId() {
        return optionId;
    }

    public void setOptionId(BigInteger optionId) {
        this.optionId = optionId;
    }

    public LocalDateTime getSavedAt() {
        return savedAt;
    }

    public void setSavedAt(LocalDateTime savedAt) {
        this.savedAt = savedAt;
    }
}
