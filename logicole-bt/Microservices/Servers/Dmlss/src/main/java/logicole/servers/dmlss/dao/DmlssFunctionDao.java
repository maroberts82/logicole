package logicole.servers.dmlss.dao;


import logicole.common.datamodels.dmlss.DmlssFunction;
import logicole.common.datamodels.dmlss.ERecurrenceState;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;

@Dependent
public class DmlssFunctionDao extends BaseDmlssDao<DmlssFunction> {
    public DmlssFunctionDao() {
        super(DmlssFunction.class, "DmlssFunction", true);
    }

    public void setLastTransaction(DmlssFunction.Transaction transaction, boolean isRunning) {
        Query<DmlssFunction> query = getQuery();
        query.field(EField.ID.fieldName).equal(new ObjectId(transaction.dmlssFunctionRef.id));

        UpdateOperations updateOperations = getDatabaseOperation();
        updateOperations.set(EField.IS_RUNNING.fieldName, isRunning);
        updateOperations.set(EField.LAST_TRANSACTION.fieldName, transaction);
        update(query, updateOperations);
    }

    private enum EField {
        ID("_id"),
        LAST_TRANSACTION("lastTransaction"),
        IS_RUNNING("isRunning");

        public final String fieldName;

        EField(String fieldName) {
            this.fieldName = fieldName;
        }
    }
}
