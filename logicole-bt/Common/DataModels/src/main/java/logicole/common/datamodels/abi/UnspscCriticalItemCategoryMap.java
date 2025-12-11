package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import org.bson.codecs.pojo.annotations.BsonIgnore;

public class UnspscCriticalItemCategoryMap extends PersistedEntity {

    public CriticalItemCategoryRef criticalItemCategoryRef;

    public Integer unspscCode;

}
