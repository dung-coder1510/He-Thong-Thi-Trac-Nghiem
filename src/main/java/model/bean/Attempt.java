package model.bean;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.LocalDateTime;

import config.ExamTime;

/** Represents a row in the attempts table. */
public class Attempt {

    private BigInteger id;
    private BigInteger examId;
    private BigInteger testVersionId;
    private BigInteger studentId;
    private BigInteger guestSessionId;
    private int attemptNo;
    private LocalDateTime startedAt;
    private LocalDateTime deadlineAt;
    private LocalDateTime finishedAt;
    private String status = "IN_PROGRESS";
    private Integer correctCount;
    private BigDecimal score;

    public BigInteger getId() {
        return id;
    }

    public void setId(BigInteger id) {
        this.id = id;
    }

    public BigInteger getExamId() {
        return examId;
    }

    public void setExamId(BigInteger examId) {
        this.examId = examId;
    }

    public BigInteger getTestVersionId() {
        return testVersionId;
    }

    public void setTestVersionId(BigInteger testVersionId) {
        this.testVersionId = testVersionId;
    }

    public BigInteger getStudentId() {
        return studentId;
    }

    public void setStudentId(BigInteger studentId) {
        this.studentId = studentId;
    }

    public BigInteger getGuestSessionId() {
        return guestSessionId;
    }

    public void setGuestSessionId(BigInteger guestSessionId) {
        this.guestSessionId = guestSessionId;
    }

    public int getAttemptNo() {
        return attemptNo;
    }

    public void setAttemptNo(int attemptNo) {
        this.attemptNo = attemptNo;
    }

    public LocalDateTime getStartedAt() {
        return startedAt;
    }

    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }

    public LocalDateTime getDeadlineAt() {
        return deadlineAt;
    }

    public void setDeadlineAt(LocalDateTime deadlineAt) {
        this.deadlineAt = deadlineAt;
    }

    public LocalDateTime getFinishedAt() {
        return finishedAt;
    }

    public void setFinishedAt(LocalDateTime finishedAt) {
        this.finishedAt = finishedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Integer getCorrectCount() {
        return correctCount;
    }

    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
    }

    public BigDecimal getScore() {
        return score;
    }

    public void setScore(BigDecimal score) {
        this.score = score;
    }

    public Integer getActiveSlot() {
        return "IN_PROGRESS".equalsIgnoreCase(status) ? 1 : null;
    }

    public String getStartedLabel() { return ExamTime.display(startedAt); }
    public String getFinishedLabel() { return ExamTime.display(finishedAt); }
}
