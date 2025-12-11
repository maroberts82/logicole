package logicole.common.datamodels.communications.response;

import logicole.common.datamodels.ref.*;

import java.util.Objects;

public class CommunicationResponseRef extends ReferenceObject {
    public String name;
    public String transactionId;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CommunicationResponseRef that = (CommunicationResponseRef) o;
        return Objects.equals(name, that.name) && Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), name, transactionId);
    }
}
