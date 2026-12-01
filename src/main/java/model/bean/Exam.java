package model.bean;

import java.math.BigInteger;
import java.time.LocalDateTime;

import config.ExamTime;

/** Represents a row in the exams table. */
public class Exam {

    private BigInteger id;
    private String code;
    private String title;
    private String description;
    private BigInteger testVersionId;
    private String accessMode = "RESTRICTED";
    private boolean allowGuests;
    private String status = "DRAFT";
    private LocalDateTime opensAt;
    private LocalDateTime closesAt;
    private int durationMinutes;
    private int maxAttempts = 1;
    private String drawScope;
    private String answerReviewPolicy = "SCORE_ONLY";
    private BigInteger createdBy;
    private LocalDateTime createdAt;

    public BigInteger getId() {
        return id;
    }

    public void setId(BigInteger id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigInteger getTestVersionId() {
        return testVersionId;
    }

    public void setTestVersionId(BigInteger testVersionId) {
        this.testVersionId = testVersionId;
    }

    public String getAccessMode() {
        return accessMode;
    }

    public void setAccessMode(String accessMode) {
        this.accessMode = accessMode;
    }

    public boolean isAllowGuests() {
        return allowGuests;
    }

    public void setAllowGuests(boolean allowGuests) {
        this.allowGuests = allowGuests;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getOpensAt() {
        return opensAt;
    }

    public void setOpensAt(LocalDateTime opensAt) {
        this.opensAt = opensAt;
    }

    public LocalDateTime getClosesAt() {
        return closesAt;
    }

    public void setClosesAt(LocalDateTime closesAt) {
        this.closesAt = closesAt;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(int durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public int getMaxAttempts() {
        return maxAttempts;
    }

    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }

    public String getDrawScope() {
        return drawScope;
    }

    public void setDrawScope(String drawScope) {
        this.drawScope = drawScope;
    }

    public String getAnswerReviewPolicy() {
        return answerReviewPolicy;
    }

    public void setAnswerReviewPolicy(String answerReviewPolicy) {
        this.answerReviewPolicy = answerReviewPolicy;
    }

    public BigInteger getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(BigInteger createdBy) {
        this.createdBy = createdBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public String getOpensInput() { return ExamTime.input(opensAt); }
    public String getClosesInput() { return ExamTime.input(closesAt); }
    public String getOpensLabel() { return ExamTime.display(opensAt); }
    public String getClosesLabel() { return ExamTime.display(closesAt); }

    public boolean acceptsStartsAt(LocalDateTime time) {
        return "PUBLISHED".equals(status) && opensAt != null
                && !time.isBefore(opensAt) && (closesAt == null || time.isBefore(closesAt));
    }
}
