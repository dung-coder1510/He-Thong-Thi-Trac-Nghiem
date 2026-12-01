package model.bean;

import java.math.BigInteger;

/** Represents a row in the subject_topics table. */
public class SubjectTopic {

    private BigInteger id;
    private BigInteger subjectId;
    private String name;
    private boolean active = true;

    public BigInteger getId() {
        return id;
    }

    public void setId(BigInteger id) {
        this.id = id;
    }

    public BigInteger getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(BigInteger subjectId) {
        this.subjectId = subjectId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }
}
