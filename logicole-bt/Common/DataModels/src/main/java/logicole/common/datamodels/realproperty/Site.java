package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.general.GeoLocation;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.address.RealPropertyAddress;
import logicole.common.datamodels.realproperty.lookupdata.*;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Site extends PersistedEntity implements IReferencedData {
    public String code;
    public String name;
    public String rpsuid;
    public CommandClaimantRef commandClaimantRef;
    public SiteOperationalStatusRef operationalStatusRef;
    public Boolean isPrimary;
    public ReportingComponentRef reportingComponentRef;
    public Boolean isRecordActive;
    public String ruralUrbanCode;
    @LcJsonFormatDate
    public Date createdDate;
    @LcJsonFormatDate
    public Date closedDate;
    @LcJsonFormatDate
    public Date releaseDate;
    public String congressionalDistrictCode;
    public EpaRegionRef epaRegionRef;
    public GsaRegionRef gsaRegionRef;
    public MetroStatisticalAreaRef metroStatisticalAreaRef;
    public SiteLandArea landArea = new SiteLandArea();
    public Boolean isLeased;
    public RealPropertyAddress address = new RealPropertyAddress();
    public GeoLocation geoLocation = new GeoLocation();
    public List<String> siteDodaac = new ArrayList<>();
    public List<OrganizationRef> managedByNodeRef = new ArrayList<>();
    public Boolean isOverrideUserOrg;
    public InstallationRef installationRef;

    @Override
    @BsonIgnore
    @JsonIgnore
    public SiteRef getRef() {
        SiteRef ref = new SiteRef();
        ref.id = getId();
        ref.name = name;
        ref.rpsuid = rpsuid;
        return ref;
    }
}
