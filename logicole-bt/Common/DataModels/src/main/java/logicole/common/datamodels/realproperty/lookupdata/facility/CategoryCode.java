package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CategoryCode extends PersistedEntity implements IReferencedData {

    public String serviceAgencyCode;
    public String code;
    public String name;
    public Boolean isRetired;
    public String primaryUomCode;
    public String uom1Code;
    public String uom2Code;
    public String uom3Code;
    public FacCodeRef facCodeRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public CategoryCodeRef getRef() {
        CategoryCodeRef ref = new CategoryCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.name = serviceAgencyCode;
        return ref;
    }
}
