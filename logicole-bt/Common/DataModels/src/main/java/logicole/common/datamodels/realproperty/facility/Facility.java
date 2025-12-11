package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.communications.transmitproperty.RealPropertyDataSyncResponse;
import logicole.common.datamodels.general.GeoLocation;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.address.RealPropertyAddress;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimantRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.annotations.LcJsonFormatDate;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Facility extends PersistedEntity implements IReferencedData {

    public SiteRef siteRef;
    public String facilityNumber;
    public String name;
    public FacilityTypeRef facilityTypeRef;
    public Boolean isPrimaryFacility;
    @LcJsonFormatDate
    public Date yearBuilt;
    public String siteDodaac;
    public Integer dmlssFacilitySerial;
    
    // condition fields..
    public ConditionCodeRef conditionCodeRef;
    public Integer bciIndexValue;
    public Integer bfiIndexValue;
    public Integer bpiIndexValue;
    public Integer fciIndexValue;
    public Boolean isLinkedToSMS;
    public Boolean isRequiredInSMS;
    
    public String categoryCodeId;
    public CategoryCodeRef categoryCodeRef;
    public ConstructionTypeRef constructionTypeRef;
    public String facilityRpuid;
    public String propertyRecord;
    public MonetaryValue originalCost;
    public MonetaryValue plantReplacementValue;
    public RpaTypeRef rpaTypeRef;
    public RpaInterestTypeRef rpaInterestTypeRef;
    public RpaOperationalStatusRef rpaOperationalStatusRef;
    public Double rpaUtilizationRate;
    public CommandClaimantRef rpaCommandClaimantRef;
    public FunctionalCapabilityRef rpaCurrentUseFunctionRef;
    @LcJsonFormatDate
    public Date rpaPlacedInServiceDate;
    public Integer floorsAboveGroundQty;
    public Integer floorsBelowGroundQty;
    public String rpaNeigborhoodName;
    public String rpaDescription;
    public String rpaDesignCategoryId;
    public HistoricStatusRef rpaHistoricStatusRef;
    @LcJsonFormatDate
    public Date rpaHistoricStatusDate;

    public ConstructionMaterialRef rpaConstructMaterialRef;
    public Integer estimatedUsefulQty;
    @LcJsonFormatDate
    public Date acquisitionDate;
    public RpaSustainabilityRef rpaSustainabilityRef;
    public AdaComplianceRef adaComplianceRef;
    public Boolean isHandicappedAccessible;
    public Boolean hasCipPhase;

    public OrganizationCodeRef financialReportingOrgRef;
    public OrganizationCodeRef acquisitionFundingOrgRef;
    public OrganizationCodeRef replacementFundingOrgRef;
    public OrganizationCodeRef modernFundingOrgRef;
    public MonetaryValue annualOperatingCost;
    public MainAccountCodeRef acquisitionFundRef;
    public MainAccountCodeRef replacementFundRef;
    public MainAccountCodeRef modernizationFundRef;
    public Boolean isFacilityActive;

    public RealPropertyAddress facilityAddress = new RealPropertyAddress();
    public MonetaryValue currentDepreciation;
    public MonetaryValue totalDepreciation;
    public Boolean isIncludedInMajorRangeTest;
    public MonetaryValue acquisitionBasicCost;
    public MonetaryValue acquisitionCost;
    public MonetaryValue acquisitionRecordedCost;

    @LcJsonFormatDate
    public Date lastAuditDate;
    public String lastAuditBy;

    public RecordTypeRef recordTypeRef;

    @LcJsonFormatDate
    public Boolean isEquivalencyRequired;
    @LcJsonFormatDate
    public Date equivalencyDate;
    public Boolean isStatementConditionRequired;
    @LcJsonFormatDate
    public Date statementConditionReqDate;
    public String jointCommissionId;

    public GeoLocation geoLocation;

    public List<Attachment> attachments = new ArrayList<>();
    public List<Note> notes = new ArrayList<>();
    public List<RealPropertyDataSyncResponse> dataSyncResponses = new ArrayList<>();

    public OrganizationRef managedByNodeRef;
    public Boolean isOverrideUserOrg;
    public List<FacilityBusinessContact> businessContacts = new ArrayList<>();

    public List<FacilityAttributeRef> facilityAttributeList = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public FacilityRef getRef() {
        FacilityRef ref = new FacilityRef();
        ref.id = getId();
        ref.name = name;
        ref.facilityNumber = facilityNumber;
        ref.siteDodaac = siteDodaac;
        return ref;
    }
}

