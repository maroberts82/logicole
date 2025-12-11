package logicole.common.datamodels.asset.classification;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NomenclatureClassName extends PersistedEntity implements IReferencedData {
    public String code;
    public String text;
    public OrganizationRef managedByNodeRef;
    public boolean isActive;

    @Override
    @JsonIgnore
    @BsonIgnore
    public NomenclatureClassNameRef getRef() {
        NomenclatureClassNameRef ref = new NomenclatureClassNameRef();
        ref.id = getId();
        ref.code = code;
        ref.text = text;
        return ref;
    }
}
