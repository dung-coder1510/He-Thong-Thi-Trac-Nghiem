package model.bean;

import java.math.BigInteger;

/** Represents a row in the answer_options table. */
public class AnswerOption {

    private BigInteger id;
    private BigInteger questionVersionId;
    private String content;
    private int displayOrder;
    private boolean correct;

    public BigInteger getId() {
        return id;
    }

    public void setId(BigInteger id) {
        this.id = id;
    }

    public BigInteger getQuestionVersionId() {
        return questionVersionId;
    }

    public void setQuestionVersionId(BigInteger questionVersionId) {
        this.questionVersionId = questionVersionId;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(int displayOrder) {
        this.displayOrder = displayOrder;
    }

    public boolean isCorrect() {
        return correct;
    }

    public void setCorrect(boolean correct) {
        this.correct = correct;
    }

}
