package model.bean;

import java.math.BigInteger;
import java.time.LocalDateTime;

/** Represents a row in the exam_permissions table. */
public class ExamPermission {

    private BigInteger examId;
    private BigInteger studentId;
    private BigInteger grantedBy;
    private LocalDateTime grantedAt;
    private LocalDateTime revokedAt;

    public BigInteger getExamId() {
        return examId;
    }

    public void setExamId(BigInteger examId) {
        this.examId = examId;
    }

    public BigInteger getStudentId() {
        return studentId;
    }

    public void setStudentId(BigInteger studentId) {
        this.studentId = studentId;
    }

    public BigInteger getGrantedBy() {
        return grantedBy;
    }

    public void setGrantedBy(BigInteger grantedBy) {
        this.grantedBy = grantedBy;
    }

    public LocalDateTime getGrantedAt() {
        return grantedAt;
    }

    public void setGrantedAt(LocalDateTime grantedAt) {
        this.grantedAt = grantedAt;
    }

    public LocalDateTime getRevokedAt() {
        return revokedAt;
    }

    public void setRevokedAt(LocalDateTime revokedAt) {
        this.revokedAt = revokedAt;
    }
}
