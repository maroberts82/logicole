package logicole.common.datamodels.realproperty.lookupdata.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import org.bson.codecs.pojo.annotations.BsonIgnore;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmisId extends PersistedEntity implements IReferencedData {
    public String dmisId;                           // dmisId
    public String facilityName;                     // dmisFacilityName; 42 char maximum
    public String facilityTypeCode;                 // 6 char maximum
    public String dmisParentId;
    public String authorizedTricareEnrollSiteInd;   // Y/N
    public String dhpCodeInd;                       // Y/N
    public OrganizationRef managedByNodeRef = new OrganizationRef();

    @Override
    @BsonIgnore
    @JsonIgnore
    public DmisIdRef getRef() {
        DmisIdRef ref = new DmisIdRef();
        ref.id = getId();
        ref.dmisId = dmisId;
        ref.facilityName = facilityName;
        return ref;
    }

}
