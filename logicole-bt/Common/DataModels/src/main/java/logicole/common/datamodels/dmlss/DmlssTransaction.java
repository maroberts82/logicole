package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;
import java.util.Objects;

public abstract class DmlssTransaction extends PersistedEntity implements IReferencedData {
    @LcJsonFormatDate
    public Date requestDate = new Date();
    @LcJsonFormatDate
    public Date completionDate;
    public EStatus status = EStatus.Pending;
    public String errorMessage;
    public String errorMessageWithStack;

    public DmlssTransaction(){}

    @Override
    @JsonIgnore
    @BsonIgnore
    public Ref getRef() {
        Ref ref = new Ref();
        ref.id = getId();
        ref.requestDate = requestDate;
        ref.completionDate = completionDate;
        ref.status = status;
        ref.errorMessage = errorMessage;
        return ref;
    }

    public static class Ref extends ReferenceObject{
        @LcJsonFormatDate
        public Date requestDate = new Date();
        @LcJsonFormatDate
        public Date completionDate;
        public String errorMessage;
        public EStatus status = EStatus.Pending;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            Ref ref = (Ref) o;
            return Objects.equals(requestDate, ref.requestDate) && Objects.equals(completionDate, ref.completionDate) && Objects.equals(errorMessage, ref.errorMessage) && status == ref.status;
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), requestDate, completionDate, errorMessage, status);
        }
    }

    public enum EStatus{
        Pending,
        Initiated,
        Succeeded,
        NotAllowed,
        Failed
    }
}
