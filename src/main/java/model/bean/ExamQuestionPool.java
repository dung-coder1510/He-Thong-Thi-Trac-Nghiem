package model.bean;

import java.math.BigInteger;

/** Represents a row in the exam_question_pool table. */
public class ExamQuestionPool {

    private BigInteger examId;
    private BigInteger questionId;
    private BigInteger questionVersionId;
    private Integer displayOrder;

    public BigInteger getExamId() {
        return examId;
    }

    public void setExamId(BigInteger examId) {
        this.examId = examId;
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

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }
}
