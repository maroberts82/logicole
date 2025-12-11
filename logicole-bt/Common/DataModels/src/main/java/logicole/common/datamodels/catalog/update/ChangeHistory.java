package logicole.common.datamodels.catalog.update;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.annotations.LcJsonFormatDate;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ChangeHistory extends PersistedEntity {
    public String changedRecordId;
    public String collectionName;      // ‘item’, ‘catalog’
    public CurrentUserBtRef changedBy;
    public String operation; // create, update, delete
    public List<FieldChange> fieldChanges;
}
