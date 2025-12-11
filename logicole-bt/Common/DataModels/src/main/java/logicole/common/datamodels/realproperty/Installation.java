package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.InstallationOperationalStatusRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.ReportingComponentRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Installation extends PersistedEntity implements IReferencedData {
    public String name;
    public String code;
    public InstallationOperationalStatusRef operationalStatusRef;
    public ReportingComponentRef reportingComponentRef;
    public Boolean isRecordActive;
    @LcJsonFormatDate
    public Date createdDate;
    @LcJsonFormatDate
    public Date closedDate;
    public Boolean isVirtualInstallation;
    public List<String> siteDodaac = new ArrayList<>();
    public List<OrganizationRef> managedByNodeRef = new ArrayList<>();
    
    
    public String getCode() {
        return code;
    }

    @Override
    @BsonIgnore
    @JsonIgnore
    public InstallationRef getRef() {
        InstallationRef ref = new InstallationRef();
        ref.id = getId();
        ref.name = name;
        ref.code = code;
        return ref;
    }
}
