package logicole.common.datamodels.asset.lookup;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.IReferencedData;
import org.bson.codecs.pojo.annotations.BsonIgnore;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AuthoritativeSpaceEquipmentCriteria extends PersistedEntity implements IReferencedData {
    public String jsn;
    public String contentName;
    public String roomCode;
    public String roomName;
    public OrganizationRef managedByNodeRef;

    @Override
    @JsonIgnore
    @BsonIgnore
    public AuthoritativeSpaceEquipmentCriteriaRef getRef() {
        return new AuthoritativeSpaceEquipmentCriteriaRef(getId(), jsn, contentName, roomCode, roomName);
    }

}
