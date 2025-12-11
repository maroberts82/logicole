package logicole.common.datamodels.realpropertyproject;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementClass;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.space.SpaceRef;
import logicole.common.datamodels.space.ZoneRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class RequirementsPackage {
    public String id;
    public String siteName;
    public String facilityName;
    public String facilityNumber;
    public String interimFacilityNumber;
    public String facilityRpuid;
    public Boolean isPackageInd;
    public String packageRefId;
    public List<PackageChild> packageChildList;
    public String requirementNumber;
    public String title;
    public String requirementType;
    public String requirementClass;
    public String requirementCode;
    public String requester;
    @LcJsonFormatDate
    public Date requestDate;
    public String requirementPriority;
    public String criticality;
    public Boolean recordStatus;
    public List<String> roomIdList;
    public String packageNumber;
    public MonetaryValue estimateDesignAmt;
    public MonetaryValue estimateWorkAmt;
    public String designFiscalYear;
    public String programFiscalYear;
    public String localProjectNumber;
    public OrganizationRef managedByNodeRef;

    // asset
    public List<AssetRef> assetRefList;
    // sections
    public List<SectionRef> sectionRefList;

    // zones...
    public List<ZoneRef> zoneRefList;
    // location...
    public List<SpaceRef> spaceRefList;

    //Analysis..
    public String impactNotProvided;
    public String currentSituation;
    public String requirementExplanation;
    public String hazmatInfo;
    public String projectExplanation;
    public String economicAnalysis;
    public String phasingSummary;
    public String otherProposedProjects;
}
