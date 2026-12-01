
package model.bean;

import java.math.BigInteger;
import java.util.Objects;

public record ExamParticipant(BigInteger id, boolean guest) {
    public ExamParticipant {
        Objects.requireNonNull(id, "Participant id");
    }
}
