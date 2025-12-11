package logicole.common.datamodels.dmlss;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.general.util.ObjectUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

public class DmlssServerFunction{
    public DmlssFunction.Ref dmlssFunctionRef;
    public Configuration serverConfiguration = new Configuration();
    public Transaction.Ref lastTransaction;
    public Transaction.Ref lastSuccessfullTransaction;

    public DmlssServerFunction(){};
    public DmlssServerFunction(DmlssFunction.Ref dmlssFunctionRef){
        this.dmlssFunctionRef = dmlssFunctionRef;
    }

    public static class Configuration{
        public Boolean isAllowed = Boolean.FALSE;
        public Date startingPullDate = new Date();

        public static Configuration createDefault() {
            Configuration configuration = new Configuration();
            configuration.isAllowed = false;
            return configuration;
        }
    }

    public static class Transaction extends DmlssTransaction {
        public DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef;
        public DmlssServerRef dmlssServerRef;

        public Transaction(){}
        public Transaction(DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef, DmlssServerRef dmlssServerRef){
            this.dmlssServerRef = dmlssServerRef;
            this.dmlssFunctionTransactionRef = dmlssFunctionTransactionRef;
        }

        @Override
        @JsonIgnore
        @BsonIgnore
        public Ref getRef() {
            Ref ref = new Ref();
            ref.id = getId();
            ref.dmlssFunctionTransactionRef = dmlssFunctionTransactionRef;
            ref.dmlssServerRef = dmlssServerRef;
            ref.requestDate = requestDate;
            ref.completionDate = completionDate;
            ref.status = status;
            ref.errorMessage = errorMessage;
            return ref;
        }

        public static class Ref extends DmlssTransaction.Ref{
            public DmlssServerRef dmlssServerRef;
            public DmlssFunction.Transaction.Ref dmlssFunctionTransactionRef;

            @Override
            public boolean equals(Object o) {
                if (this == o) return true;
                if (o == null || getClass() != o.getClass()) return false;
                if (!super.equals(o)) return false;
                Ref ref = (Ref) o;
                return Objects.equals(dmlssServerRef, ref.dmlssServerRef) && Objects.equals(dmlssFunctionTransactionRef, ref.dmlssFunctionTransactionRef);
            }

            @Override
            public int hashCode() {
                return Objects.hash(super.hashCode(), dmlssServerRef, dmlssFunctionTransactionRef);
            }
        }
    }
}
