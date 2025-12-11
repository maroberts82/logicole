package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.DmlssHostRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class DmlssHost extends PersistedEntity implements IReferencedData {
    public String dodaac;
    public String hostname;
    public String ip;
    @LcJsonFormatDate
    public Date siteCatalogLastSyncTime;
    @LcJsonFormatDate
    public Date equipmentLastSyncTime;
    @JsonProperty("organizationRef")
    public OrganizationRef nodeRef;
    public boolean isFacilitySyncEnabled;
    public boolean isRPFuncEnabled;


    @Override
    @BsonIgnore
    @JsonIgnore
    public DmlssHostRef getRef() {
        DmlssHostRef ref = new DmlssHostRef();
        ref.id = getId();
        ref.dodaac = dodaac;
        ref.hostname = hostname;
        ref.ip = ip;
        ref.organizationRef = nodeRef;

        return ref;
    }
}
