package logicole.common.servers.persistence;

import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.staging.ChangedField;
import logicole.common.servers.persistence.query.UpdateOperations;

import java.util.List;

public class UpdateInformation<T extends PersistedEntity> {
    public UpdateOperations<T> updateOperations;
    public List<ChangedField> changedFields;
}
