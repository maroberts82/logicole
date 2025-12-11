package logicole.common.datamodels.assemblage;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EquipmentReportingCode extends PersistedEntity implements IReferencedData {
    public OrganizationRef managedByNodeRef;
    public String code;
    public String text;

    @Override
    @JsonIgnore
    @BsonIgnore
    public EquipmentReportingCodeRef getRef() {
        EquipmentReportingCodeRef ref = new EquipmentReportingCodeRef();
        ref.id = getId();
        ref.code = code;
        ref.text = text;
        return ref;
    }

}
