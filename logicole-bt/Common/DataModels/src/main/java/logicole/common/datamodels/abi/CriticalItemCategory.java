package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CriticalItemCategory extends PersistedEntity implements IReferencedData {

    public String category;
    public String subCategory;

    @Override
    @BsonIgnore
    @JsonIgnore
    public CriticalItemCategoryRef getRef() {
        CriticalItemCategoryRef ref = new CriticalItemCategoryRef();
        ref.id = getId();
        ref.name = category + '_' + subCategory;
        return ref;
    }
}
