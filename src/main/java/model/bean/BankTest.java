package model.bean;

import java.math.BigInteger;

public final class BankTest {

    private final TestTemplate template;
    private final TestVersion version;
    private final TestSelectionRule rule;
    private final String subjectName;
    private final String topicName;

    public BankTest(TestTemplate template, TestVersion version, TestSelectionRule rule,
            String subjectName, String topicName) {
        this.template = template;
        this.version = version;
        this.rule = rule;
        this.subjectName = subjectName;
        this.topicName = topicName;
    }

    public BigInteger getId() { return version.getId(); }
    public TestTemplate getTemplate() { return template; }
    public TestVersion getVersion() { return version; }
    public TestSelectionRule getRule() { return rule; }
    public String getSubjectName() { return subjectName; }
    public String getTopicName() { return topicName; }
}
