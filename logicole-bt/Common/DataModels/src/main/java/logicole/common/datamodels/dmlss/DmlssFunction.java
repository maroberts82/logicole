package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.util.ObjectUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssFunction extends PersistedEntity implements IReferencedData {
    public String name;
    public Transaction lastTransaction;

    @Override
    @JsonIgnore
    @BsonIgnore
    public Ref getRef() {
        Ref ref = new Ref();
        ref.id = this.getId();
        ref.name = name;
        return ref;
    }

    public static class Transaction extends DmlssTransaction {
        public DmlssFunction.Ref dmlssFunctionRef;
        public List<DmlssServerFunction.Transaction.Ref> dmlssServerTransactions = new ArrayList<>();

        public Transaction() {}

        public Transaction(DmlssFunction.Ref dmlssFunctionRef){
            this.dmlssFunctionRef = dmlssFunctionRef;
        }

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
            ref.dmlssFunctionRef = dmlssFunctionRef;
            return ref;
        }

        public static class Ref extends DmlssTransaction.Ref{
            public DmlssFunction.Ref dmlssFunctionRef;

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                if (!super.equals(o)) return false;
                Ref ref = (Ref) o;
                return Objects.equals(dmlssFunctionRef, ref.dmlssFunctionRef);
            }

            @Override
            public int hashCode() {
                return Objects.hash(super.hashCode(), dmlssFunctionRef);
            }
        }
    }

    public static class Ref extends ReferenceObject {
        public String name;

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            if (!super.equals(o)) return false;
            Ref ref = (Ref) o;
            return Objects.equals(name, ref.name);
        }

        @Override
        public int hashCode() {
            return Objects.hash(super.hashCode(), name);
        }
    }
}
