package model.bean;

import java.math.BigInteger;
import java.util.List;

public record NewBankQuestion(BigInteger subjectId, QuestionVersion version, List<AnswerOption> options) {
}
