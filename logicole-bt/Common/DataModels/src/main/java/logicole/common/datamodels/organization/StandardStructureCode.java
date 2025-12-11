package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.util.string.StringUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class StandardStructureCode extends PersistedEntity implements IReferencedData {
    public String guid;
    public String type;
    public String code;
    public String nomenclature;
    public String parent;
    public Boolean isActive;

    @Override
    @BsonIgnore
    @JsonIgnore
    public StandardStructureCodeRef getRef() {
        StandardStructureCodeRef ref = new StandardStructureCodeRef();
        ref.id = getId();
        ref.type = type;
        ref.code = StringUtil.safeToUppercase(code);
        ref.parent = parent;
        ref.nomenclature = nomenclature;
        return ref;
    }
}
