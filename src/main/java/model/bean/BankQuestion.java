package model.bean;

import java.math.BigInteger;
import java.util.List;

public final class BankQuestion {

    private final QuestionVersion version;
    private final BigInteger subjectId;
    private final String subjectName;
    private final String topicName;
    private final List<AnswerOption> options;
    private final BigInteger sourceQuestionId;
    private final boolean pinned;

    public BankQuestion(QuestionVersion version, BigInteger subjectId, String subjectName,
            String topicName, List<AnswerOption> options) {
        this(version, subjectId, subjectName, topicName, options, version.getQuestionId(), false);
    }

    public BankQuestion(QuestionVersion version, BigInteger subjectId, String subjectName,
            String topicName, List<AnswerOption> options, BigInteger sourceQuestionId, boolean pinned) {
        this.version = version;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.topicName = topicName;
        this.options = options;
        this.sourceQuestionId = sourceQuestionId;
        this.pinned = pinned;
    }

    public QuestionVersion getVersion() { return version; }
    public BigInteger getSubjectId() { return subjectId; }
    public String getSubjectName() { return subjectName; }
    public String getTopicName() { return topicName; }
    public List<AnswerOption> getOptions() { return options; }
    public BigInteger getSourceQuestionId() { return sourceQuestionId; }
    public boolean isPinned() { return pinned; }
}
