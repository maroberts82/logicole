package logicole.servers.realproperty.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.filemanager.FileRef;
import logicole.common.datamodels.general.EGeoLocationType;
import logicole.common.datamodels.general.GeoLocation;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.facility.FacilityAllocation;
import logicole.common.datamodels.realproperty.facility.FacilityConfiguration;
import logicole.common.datamodels.realproperty.facility.FacilityFunction;
import logicole.common.datamodels.realproperty.facility.FacilityMeasurement;
import logicole.common.datamodels.realproperty.facility.FacilityOccupancy;
import logicole.common.datamodels.realproperty.facility.FacilityPermit;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.facility.FacilityReview;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimantRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.AdaCompliance;
import logicole.common.datamodels.realproperty.lookupdata.facility.AdaComplianceRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewType;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConditionCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConditionCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionMaterial;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionMaterialRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionType;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityType;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FunctionalCapability;
import logicole.common.datamodels.realproperty.lookupdata.facility.FunctionalCapabilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.HistoricStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.HistoricStatusRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.MainAccountCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.MainAccountCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementType;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.NfpaConstructionType;
import logicole.common.datamodels.realproperty.lookupdata.facility.OccupancyType;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCodeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.PermitType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RecordType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RecordTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.ReimbursableAgreementSupport;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaInterestType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaInterestTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatusRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaSustainability;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaSustainabilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaTypeRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.EpaRegion;
import logicole.common.datamodels.realproperty.lookupdata.installation.EpaRegionRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.GsaRegion;
import logicole.common.datamodels.realproperty.lookupdata.installation.GsaRegionRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.InstallationOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.installation.MetroStatisticalArea;
import logicole.common.datamodels.realproperty.lookupdata.installation.MetroStatisticalAreaRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.ReportingComponent;
import logicole.common.datamodels.realproperty.lookupdata.installation.ReportingComponentRef;
import logicole.common.datamodels.realproperty.lookupdata.installation.SiteOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.installation.SiteOperationalStatusRef;
import logicole.common.datamodels.realproperty.rpim.RpimInstallation;
import logicole.common.datamodels.realproperty.rpim.RpimSite;
import logicole.common.datamodels.realproperty.staging.EFacilityMigrationContent;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAllocation;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAttachment;
import logicole.common.datamodels.realproperty.staging.StagingFacilityConfiguration;
import logicole.common.datamodels.realproperty.staging.StagingFacilityFunction;
import logicole.common.datamodels.realproperty.staging.StagingFacilityNote;
import logicole.common.datamodels.realproperty.staging.StagingFacilityOccupancy;
import logicole.common.datamodels.realproperty.staging.StagingFacilityPermit;
import logicole.common.datamodels.realproperty.staging.StagingFacilityReview;
import logicole.common.datamodels.realproperty.staging.StagingInstallation;
import logicole.common.datamodels.realproperty.staging.StagingReviewMapping;
import logicole.common.datamodels.realproperty.staging.StagingSite;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.EDateFormat;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realproperty.dao.InstallationDao;
import logicole.servers.realproperty.dao.SiteDao;
import logicole.servers.realproperty.dao.facility.FacilityAllocationDao;
import logicole.servers.realproperty.dao.facility.FacilityConfigurationDao;
import logicole.servers.realproperty.dao.facility.FacilityDao;
import logicole.servers.realproperty.dao.facility.FacilityFunctionDao;
import logicole.servers.realproperty.dao.facility.FacilityOccupancyDao;
import logicole.servers.realproperty.dao.facility.FacilityPermitDao;
import logicole.servers.realproperty.dao.facility.FacilityReviewDao;
import logicole.servers.realproperty.dao.lookupdata.CommandClaimantDao;
import logicole.servers.realproperty.dao.lookupdata.installation.EpaRegionDao;
import logicole.servers.realproperty.dao.lookupdata.installation.GsaRegionDao;
import logicole.servers.realproperty.dao.lookupdata.installation.InstallationOperationalStatusDao;
import logicole.servers.realproperty.dao.lookupdata.installation.MetroStatisticalAreaDao;
import logicole.servers.realproperty.dao.lookupdata.installation.ReportingComponentDao;
import logicole.servers.realproperty.dao.lookupdata.installation.SiteOperationalStatusDao;
import logicole.servers.realproperty.dao.rpim.RpimInstallationDao;
import logicole.servers.realproperty.dao.rpim.RpimSiteDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityAllocationDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityAttachmentDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityConfigurationDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityFunctionDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityNoteDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityOccupancyDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityPermitDao;
import logicole.servers.realproperty.dao.staging.StagingFacilityReviewDao;
import logicole.servers.realproperty.dao.staging.StagingInstallationDao;
import logicole.servers.realproperty.dao.staging.StagingSiteDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@ApplicationScoped
public class DataloadManager extends BaseManager {

    private static final String NO_FACILITY_ERR = "Facility does not exist";
    private static final String PRIMARY_AREA = "Primary";
    private static final String SECONDARY_AREA = "Secondary";
    private static final String ERR = "#ERR#";
    private static final String DMLSS_PERMT_TYPE_WATER = "Water Discharge Permit";        // 20 Chars

    @Inject
    private InstallationDao installationDao;
    @Inject
    private SiteDao siteDao;
    @Inject
    private FacilityDao facilityDao;
    @Inject
    private RpimInstallationDao rpimInstallationDao;
    @Inject
    private RpimSiteDao rpimSiteDao;
    @Inject
    private InstallationOperationalStatusDao installationOperationalStatusDao;
    @Inject
    private ReportingComponentDao reportingComponentDao;
    @Inject
    private CommandClaimantDao commandClaimantDao;
    @Inject
    private SiteOperationalStatusDao siteOperationalStatusDao;
    @Inject
    private EpaRegionDao epaRegionDao;
    @Inject
    private GsaRegionDao gsaRegionDao;
    @Inject
    private MetroStatisticalAreaDao metroStatisticalAreaDao;
    @Inject
    private StagingInstallationDao stagingInstallationDao;
    @Inject
    private StagingSiteDao stagingSiteDao;
    @Inject
    private StagingFacilityDao stagingFacilityDao;
    @Inject
    private StagingFacilityNoteDao stagingFacilityNoteDao;
    @Inject
    private LookUpDataManager lookUpDataManager;
    @Inject
    private StagingFacilityAllocationDao stagingFacilityAllocationDao;
    @Inject
    private StagingFacilityConfigurationDao stagingFacilityConfigurationDao;
    @Inject
    private StagingFacilityFunctionDao stagingFacilityFunctionDao;
    @Inject
    private StagingFacilityReviewDao stagingFacilityReviewDao;
    @Inject
    private StagingFacilityOccupancyDao stagingFacilityOccupancyDao;
    @Inject
    private StagingFacilityPermitDao stagingFacilityPermitDao;
    @Inject
    private StagingFacilityAttachmentDao stagingFacilityAttachmentDao;
    // @Inject
    // private FileManager fileManager;
    @Inject
    private FacilityManager facilityManager;

    @Inject
    private ILogger logger;
    @Inject
    private StringUtil stringUtil;
    @Inject
    private FacilityAllocationDao facilityAllocationDao;
    @Inject
    private FacilityConfigurationDao facilityConfigurationDao;
    @Inject
    private FacilityOccupancyDao facilityOccupancyDao;
    @Inject
    private FacilityFunctionDao facilityFunctionDao;
    @Inject
    private FacilityReviewDao facilityReviewDao;
    @Inject
    private FacilityPermitDao facilityPermitDao;

    /////////////////////////////
    // 1. Installation Methods...
    //////////////////////////////
    public Installation createInstallationFromStagingRecord(String code, Organization installationOrg) throws ApplicationException {

        if (StringUtil.isEmptyOrNull(code)) {

            return null;
        }

        RpimInstallation rpimInstallation = rpimInstallationDao.findByRpuid(code);
        List<StagingInstallation> stagingInstallations = stagingInstallationDao.getStagingInstallationsByCode(code);

        if (null == rpimInstallation) {

            return null;
        }

        // Check if it already exists
        Installation newInstallation = installationDao.getInstallationByCode(code);
        if (null == newInstallation) {
            newInstallation = new Installation();
        }

        newInstallation.name = rpimInstallation.installationName;
        newInstallation.code = rpimInstallation.installationCode;
        if (null != installationOrg && !StringUtil.isEmptyOrNull(installationOrg.nodeIdentifier)) {
            newInstallation.managedByNodeRef = Arrays.asList(installationOrg.getRef());
        }

        InstallationOperationalStatus operationalStatus = installationOperationalStatusDao.findByCode(rpimInstallation.installationOperationalStatusCode);
        if (operationalStatus == null || ERR.equals(operationalStatus)) {
            // Default to ACT if no operational status is found
            operationalStatus = installationOperationalStatusDao.findByCode("ACT");
            newInstallation.operationalStatusRef = operationalStatus.getRef();
        } else {
            newInstallation.operationalStatusRef = operationalStatus.getRef();
        }

        ReportingComponent reportingComponent = reportingComponentDao.findByCode(rpimInstallation.installationReportingComponentCode);
        if (null != reportingComponent) {
            newInstallation.reportingComponentRef = (ReportingComponentRef) reportingComponent.getRef();
        }

        newInstallation.isRecordActive = true;


        newInstallation.createdDate = EDateFormat.RPIM.parse(rpimInstallation.installationCreationDate, null);
        newInstallation.closedDate = EDateFormat.RPIM.parse(rpimInstallation.installationCloseDate, null);


        newInstallation.isVirtualInstallation = getBooleanFromIndicator(rpimInstallation.installationVirtualIndicator);

        // Add unique siteDodaacs from Staging Installation
        Set<String> siteDodaacs = stagingInstallations.stream().map(StagingInstallation::getSiteDodaac).collect(Collectors.toSet());
        newInstallation.siteDodaac = new ArrayList<>(siteDodaacs);

        if (null != newInstallation.getId()) {
            newInstallation = installationDao.update(newInstallation);
        } else {
            newInstallation = installationDao.insert(newInstallation);
        }

        return newInstallation;
    }

    public StagingInstallation createStagingInstallation(StagingInstallation stagingInstallation) {
        return stagingInstallationDao.insert(stagingInstallation);
    }

    public List<StagingInstallation> insertStagingInstallations(List<StagingInstallation> stagingInstallations) {
        List<StagingInstallation> stagingInstallations1 = new ArrayList<>();

        for (StagingInstallation stagingInstallation : stagingInstallations) {
            StagingInstallation stagingInstallation1 = createStagingInstallation(stagingInstallation);
            stagingInstallations1.add(stagingInstallation1);
        }
        return stagingInstallations1;

    }

    ///////////////////////////
    //2. Site Methods...
    ///////////////////////////

    public Site createSiteFromStagingRecord(String siteUid, Organization siteOrg) throws ApplicationException {

        if (StringUtil.isEmptyOrNull(siteUid)) {

            return null;
        }

        RpimSite rpimSite = rpimSiteDao.findByRpSiteId(siteUid);
        List<StagingSite> stagingSites = stagingSiteDao.getStagingSitesByUid(siteUid);

        if (null == rpimSite) {

            return null;
        }

        Site newSite = siteDao.getSiteByUID(siteUid);
        if (null == newSite) {
            newSite = new Site();
        }

        newSite.code = rpimSite.siteCode;
        newSite.name = rpimSite.siteName;
        newSite.rpsuid = rpimSite.realPropertySiteUniqueIdentifier;
        if (null != siteOrg && !StringUtil.isEmptyOrNull(siteOrg.nodeIdentifier)) {
            newSite.managedByNodeRef = Arrays.asList(siteOrg.getRef());
        }

        CommandClaimant commandClaimant = commandClaimantDao.findByCode(rpimSite.siteCommandClaimantCode);
        if (null != commandClaimant) {
            newSite.commandClaimantRef = (CommandClaimantRef) commandClaimant.getRef();
        }

        SiteOperationalStatus siteOperationalStatus = siteOperationalStatusDao.findByCode(rpimSite.siteOperationalStatusCode);
        if (null != siteOperationalStatus) {
            newSite.operationalStatusRef = (SiteOperationalStatusRef) siteOperationalStatus.getRef();
        }

        newSite.isPrimary = getBooleanFromIndicator(rpimSite.sitePrimaryIndicator);

        ReportingComponent reportingComponent = reportingComponentDao.findByCode(rpimSite.siteReportingComponentCode);
        if (null != reportingComponent) {
            newSite.reportingComponentRef = (ReportingComponentRef) reportingComponent.getRef();
        }

        newSite.isRecordActive = true;
        newSite.ruralUrbanCode = rpimSite.siteRuralUrbanCode;

        newSite.createdDate = EDateFormat.RPIM.parse(rpimSite.siteCreationDate, null);
        newSite.closedDate = EDateFormat.RPIM.parse(rpimSite.siteCloseDate, null);
        newSite.releaseDate = EDateFormat.RPIM.parse(rpimSite.siteReleaseDate, null);


        newSite.congressionalDistrictCode = rpimSite.congressionalDistrictCode;

        EpaRegion epaRegion = epaRegionDao.findByCode(rpimSite.epaRegionCode);
        if (null != epaRegion) {
            newSite.epaRegionRef = (EpaRegionRef) epaRegion.getRef();
        }

        GsaRegion gsaRegion = gsaRegionDao.findByCode(rpimSite.gsaRegionCode);
        if (null != gsaRegion) {
            newSite.gsaRegionRef = (GsaRegionRef) gsaRegion.getRef();
        }

        MetroStatisticalArea metroStatisticalArea = metroStatisticalAreaDao.findByCode(rpimSite.metroStatisticalAreaCode);
        if (null != metroStatisticalArea) {
            newSite.metroStatisticalAreaRef = (MetroStatisticalAreaRef) metroStatisticalArea.getRef();
        }

        newSite.landArea.uomCode = rpimSite.siteLandTotalAreaUnitOfMeasureCode;
        newSite.landArea.value = getDoubleFromString(rpimSite.siteLandTotalAreaQuantity);

        newSite.isLeased = getBooleanFromIndicator(rpimSite.leasedSiteIndicator);

        newSite.address.addresseeTitleName = rpimSite.addresseeTitleName;
        newSite.address.city.name = rpimSite.cityName;
        newSite.address.city.code = rpimSite.cityCode;
        newSite.address.state.name = rpimSite.stateName;
        newSite.address.state.code = rpimSite.federalOrStateCode;
        newSite.address.country.name = rpimSite.countryName;
        newSite.address.country.code = rpimSite.countryCode;
        newSite.address.county.name = rpimSite.countyName;
        newSite.address.county.code = rpimSite.countyCode;
        newSite.address.directionCode = rpimSite.addressStreetPostdirectionCode;
        newSite.address.postalCode = rpimSite.postalCode;
        newSite.address.primarySubdivisionCode = rpimSite.stateOrCountryPrimarySubdivisionCode;
        newSite.address.locationDirections = rpimSite.locationDirectionsText;
        newSite.address.streetName = rpimSite.addressStreetName;
        newSite.address.streetNumber = rpimSite.addressStreetNumber;
        newSite.address.addressTypeCode = rpimSite.addressTypeCode;
        newSite.address.streetTypeCode = rpimSite.addressStreetTypeCode;
        newSite.address.unitNumber = rpimSite.addressUnitNumber;

        GeoLocation location = new GeoLocation();

        location.type = EGeoLocationType.POINT.name();
        location.coordinates.add(0, rpimSite.siteLatitudeCoordinate);
        location.coordinates.add(1, rpimSite.siteLongitudeCoordinate);

        newSite.geoLocation = location;

        // Add unique siteDodaacs from Staging Installation
        Set<String> siteDodaacs = stagingSites.stream().map(StagingSite::getSiteDodaac).collect(Collectors.toSet());
        newSite.siteDodaac = new ArrayList<>(siteDodaacs);

        if (null != newSite.getId()) {
            newSite = siteDao.update(newSite);
        } else {
            newSite = siteDao.insert(newSite);
        }

        return newSite;
    }

    public Integer updateSiteLocation() throws ApplicationException {
        List<Site> siteList = siteDao.findAll();
        RpimSite rpimSite = new RpimSite();

        for (Site newSite : siteList) {
            rpimSite = rpimSiteDao.findByRpSiteId(newSite.rpsuid);

            GeoLocation location = new GeoLocation();

            location.type = EGeoLocationType.POINT.name();
            location.coordinates.add(0, rpimSite.siteLatitudeCoordinate);
            location.coordinates.add(1, rpimSite.siteLongitudeCoordinate);

            newSite.geoLocation = location;

            newSite = siteDao.update(newSite);

        }

        return 0;
    }

    public StagingSite createStagingSite(StagingSite stagingSite) {
        return stagingSiteDao.insert(stagingSite);
    }

    public List<StagingSite> insertStagingSite(List<StagingSite> stagingSites) {
        List<StagingSite> stagingSites1 = new ArrayList<>();

        for (StagingSite stagingSite : stagingSites) {
            StagingSite stagingSite1 = createStagingSite(stagingSite);
            stagingSites1.add(stagingSite1);
        }
        return stagingSites1;
    }

    ///////////////////////
    // 3. Facility Methods
    ///////////////////////

    public Facility createFacilityFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);

        if (null == stagingFacility) {
            throw new ApplicationException("No DMLSS facility with id:" + id);
        }

        Facility facility = getFacilityByStagingRecord(stagingFacility);

        if (facility != null) {
            return null;
        }

        facility = new Facility();

        Site site = siteDao.getSiteByUID(stagingFacility.rpsuid);
        if (null != site) {
            facility.siteRef = (SiteRef) site.getRef();
        }
        facility.facilityNumber = stagingFacility.facilityNumber;
        if (!StringUtil.isEmptyOrNull(stagingFacility.facilityName)) {
            facility.name = StringUtil.toDisplayCase(stagingFacility.facilityName);
        }

        FacilityType facilityType = lookUpDataManager.getFacilityType(stagingFacility.facilityTypeRefName);
        if (null != facilityType) {
            facility.facilityTypeRef = (FacilityTypeRef) facilityType.getRef();
        }
        facility.siteDodaac = stagingFacility.siteDodaac;
        facility.dmlssFacilitySerial = getIntegerFromString(stagingFacility.dmlssFacilitySerial);

        facility.yearBuilt = getDateFromString(stagingFacility.yearBuilt);

        ConditionCode conditionCode = lookUpDataManager.getConditionCode(stagingFacility.conditionCodeRefName);
        if (null != conditionCode) {
            facility.conditionCodeRef = (ConditionCodeRef) conditionCode.getRef();
        }

        CategoryCode categoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacility.categoryCode, stagingFacility.categoryCodeServiceAgency);
        if (null != categoryCode) {
            facility.categoryCodeId = categoryCode.getId();
            facility.categoryCodeRef = (CategoryCodeRef) categoryCode.getRef();
        }

        ConstructionType constructionType = lookUpDataManager.getConstructionType(stagingFacility.constructionTypeRefType);
        if (null != constructionType) {
            facility.constructionTypeRef = (ConstructionTypeRef) constructionType.getRef();
        }

        facility.facilityRpuid = stagingFacility.facilityRpuid;
        facility.propertyRecord = stagingFacility.propertyRecord;
        facility.originalCost = new MonetaryValue(stagingFacility.originalCost);
        facility.plantReplacementValue = new MonetaryValue(stagingFacility.plantReplacementValue);

        if (!StringUtil.isEmptyOrNull(stagingFacility.rpaTypeRefCode)) {
            RpaType rpaType = lookUpDataManager.getRpaTypeByCode(stagingFacility.rpaTypeRefCode);
            if (null != rpaType) {
                facility.rpaTypeRef = (RpaTypeRef) rpaType.getRef();
            }
        }

        RpaInterestType rpaInterestType = lookUpDataManager.getRpaInterestTypeCode(stagingFacility.rpaInterestTypeRefCode);
        if (null != rpaInterestType) {
            facility.rpaInterestTypeRef = (RpaInterestTypeRef) rpaInterestType.getRef();
        }

        RpaOperationalStatus rpaOperationalStatus = lookUpDataManager.getRpaOperationalStatusCode(stagingFacility.rpaOperationStatusRefCode);
        if (null != rpaOperationalStatus) {
            facility.rpaOperationalStatusRef = (RpaOperationalStatusRef) rpaOperationalStatus.getRef();
        }

        facility.rpaUtilizationRate = getDoubleFromString(stagingFacility.rpaUtilization);

        CommandClaimant commandClaimant = lookUpDataManager.getCommandClaimantCode(stagingFacility.rpaCommandClaimantRefCode);
        if (null != commandClaimant) {
            facility.rpaCommandClaimantRef = (CommandClaimantRef) commandClaimant.getRef();
        }

        FunctionalCapability functionalCapability = lookUpDataManager.getFunctionalCapabilityCode(stagingFacility.rpaCurrentUseFunctionRefCode);
        if (null != functionalCapability) {
            facility.rpaCurrentUseFunctionRef = (FunctionalCapabilityRef) functionalCapability.getRef();
        }

        facility.rpaPlacedInServiceDate = getDateFromString(stagingFacility.rpaPlacedInServiceDate);
        facility.floorsAboveGroundQty = getIntegerFromString(stagingFacility.floorsAboveGround);
        facility.floorsBelowGroundQty = getIntegerFromString(stagingFacility.floorsBelowGround);
        if (!StringUtil.isEmptyOrNull(stagingFacility.rpaNeighborhoodName)) {
            facility.rpaNeigborhoodName = StringUtil.toDisplayCase(stagingFacility.rpaNeighborhoodName);
        }
        if (!StringUtil.isEmptyOrNull(stagingFacility.rpaDescription)) {
            facility.rpaDescription = StringUtil.toDisplayCase(stagingFacility.rpaDescription);
        }

        CategoryCode designCategoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacility.rpaDesignCategoryCode, stagingFacility.rpaDesignCategoryServiceBranch);
        if (null != designCategoryCode) {
            facility.rpaDesignCategoryId = designCategoryCode.getId();
        }

        HistoricStatus historicStatus = lookUpDataManager.getHistoricStatusCode(stagingFacility.rpaHistoricStatusRefCode);
        if (null != historicStatus) {
            facility.rpaHistoricStatusRef = (HistoricStatusRef) historicStatus.getRef();
        }

        //TODO: facility.rpaHistoricStatusDate

        ConstructionMaterial constructionMaterial = lookUpDataManager.getConstructionMaterialCode(stagingFacility.rpaConstructionMaterialRefCode);
        if (null != constructionMaterial) {
            facility.rpaConstructMaterialRef = (ConstructionMaterialRef) constructionMaterial.getRef();
        }

        facility.estimatedUsefulQty = getIntegerFromString(stagingFacility.estimateUsefulQty);

        facility.acquisitionDate = getDateFromString(stagingFacility.acquisitionDate);

        RpaSustainability rpaSustainability = lookUpDataManager.getRpaSustainabilityCode(stagingFacility.rpaSustainabilityRefCode);
        if (null != rpaSustainability) {
            facility.rpaSustainabilityRef = (RpaSustainabilityRef) rpaSustainability.getRef();
        }

        AdaCompliance adaCompliance = lookUpDataManager.getAdaComplianceCode(stagingFacility.adaComplianceRefCode);
        if (null != adaCompliance) {
            facility.adaComplianceRef = (AdaComplianceRef) adaCompliance.getRef();
        }
        facility.isHandicappedAccessible = getBooleanFromIndicator(stagingFacility.handicappedAccessible);
        facility.hasCipPhase = getBooleanFromIndicator(stagingFacility.cipPhaseIndicator);

        OrganizationCode financialReportingOrg = lookUpDataManager.getOrganizationCode(stagingFacility.financialReportingOrgRefCode);
        if (null != financialReportingOrg) {
            facility.financialReportingOrgRef = (OrganizationCodeRef) financialReportingOrg.getRef();
        }

        OrganizationCode acquisitionFundingOrg = lookUpDataManager.getOrganizationCode(stagingFacility.acquisitionFundingOrgRefCode);
        if (null != acquisitionFundingOrg) {
            facility.acquisitionFundingOrgRef = (OrganizationCodeRef) acquisitionFundingOrg.getRef();
        }

        OrganizationCode replacementFundingOrg = lookUpDataManager.getOrganizationCode(stagingFacility.replacementFundingOrgRefCode);
        if (null != replacementFundingOrg) {
            facility.replacementFundingOrgRef = (OrganizationCodeRef) replacementFundingOrg.getRef();
        }

        OrganizationCode modernFundingOrg = lookUpDataManager.getOrganizationCode(stagingFacility.modernizationOrgRefCode);
        if (null != modernFundingOrg) {
            facility.modernFundingOrgRef = (OrganizationCodeRef) modernFundingOrg.getRef();
        }

        facility.annualOperatingCost = new MonetaryValue(stagingFacility.annualOperatingCost);

        MainAccountCode acquisitionFund = lookUpDataManager.getMainAccountCode(stagingFacility.acquisitionFundRefCode, stagingFacility.acquisitionFundRefName);
        if (null != acquisitionFund) {
            facility.acquisitionFundRef = (MainAccountCodeRef) acquisitionFund.getRef();
        }

        MainAccountCode replacementFund = lookUpDataManager.getMainAccountCode(stagingFacility.replacementFundRefCode, stagingFacility.replacementFundRefName);
        if (null != replacementFund) {
            facility.replacementFundRef = (MainAccountCodeRef) replacementFund.getRef();
        }

        MainAccountCode modernizationFund = lookUpDataManager.getMainAccountCode(stagingFacility.modernizationFundRefCode, stagingFacility.modernizationFundRefName);
        if (null != modernizationFund) {
            facility.modernizationFundRef = (MainAccountCodeRef) modernizationFund.getRef();
        }

        facility.isFacilityActive = !getBooleanFromIndicator(stagingFacility.recordInActiveInd);
        facility.facilityAddress.state.code = stagingFacility.addressStateAbbr;
        if (!StringUtil.isEmptyOrNull(stagingFacility.addressStateName)) {
            facility.facilityAddress.state.name = StringUtil.toDisplayCase(stagingFacility.addressStateName);
        }
        if (!StringUtil.isEmptyOrNull(stagingFacility.addressCity)) {
            facility.facilityAddress.city.name = StringUtil.toDisplayCase(stagingFacility.addressCity);
        }

        facility.facilityAddress.country.name = (stagingFacility.addressCountry);
        if (!StringUtil.isEmptyOrNull(stagingFacility.addressStreetNumber)) {
            facility.facilityAddress.streetNumber = StringUtil.toDisplayCase(stagingFacility.addressStreetNumber);
        }
        if (!StringUtil.isEmptyOrNull(stagingFacility.addressStreetName)) {
            facility.facilityAddress.streetName = StringUtil.toDisplayCase(stagingFacility.addressStreetName);
        }
        facility.facilityAddress.postalCode = stagingFacility.addressPostalCode;

        facility.currentDepreciation = new MonetaryValue(0);
        facility.totalDepreciation = new MonetaryValue(0); //TODO: default to 0 for now
        facility.isIncludedInMajorRangeTest = false; //TODO: default to false for now
        facility.acquisitionBasicCost = new MonetaryValue(stagingFacility.originalCost);
        facility.acquisitionCost = new MonetaryValue(0); //TODO: default to 0 for now
        facility.acquisitionRecordedCost = new MonetaryValue(0); //TODO: default to 0 for now
        facility.isEquivalencyRequired = getBooleanFromIndicator(stagingFacility.equivalencyReqIndicator);
        facility.equivalencyDate = getDateFromString(stagingFacility.equivalencyDate);
        facility.statementConditionReqDate = getDateFromString(stagingFacility.statementConditionReqDate);
        facility.isStatementConditionRequired = getBooleanFromIndicator(stagingFacility.statementConditionReq);
        facility.isPrimaryFacility = false;

        //TODO: facility.latitudeCoordinate
        //TODO: facility.longitudeCoordinate
        if (StringUtil.isEmptyOrNull(stagingFacility.validationUserName)) {
            facility.lastAuditBy = "None";
        } else {
            facility.lastAuditBy = StringUtil.toDisplayCase(stagingFacility.validationUserName);
        }
        if (StringUtil.isEmptyOrNull(stagingFacility.validationDate)) {
            facility.lastAuditDate = new Date();
        } else {
            facility.lastAuditDate = getDateFromString(stagingFacility.validationDate);
        }

        RecordType recordType = lookUpDataManager.getRecordType(stagingFacility.recordTypeRefCode);
        if (null != recordType) {
            facility.recordTypeRef = (RecordTypeRef) recordType.getRef();
        }

        if (null != facility.getId()) {
            facility = facilityDao.update(facility);
        } else {
            facility = facilityDao.insert(facility);
        }

        return facility;
    }

    public StagingFacility insertStagingFacility(StagingFacility stagingFacility) {
        return stagingFacilityDao.insert(stagingFacility);
    }

    public List<Facility> createFacilityFromStagingList(List<StagingFacility> stagingFacilities) throws ApplicationException {

        List<Facility> facilities = new ArrayList<>();

        for (StagingFacility stagingFacility : stagingFacilities) {
            try {
                Facility facility = createFacilityFromStagingById(stagingFacility.getId());
                if (facility == null) {
                    logger.info("FI - Facility serial {} was not added.  It already exists", stagingFacility.dmlssFacilitySerial);
                    continue;
                }

                facility.managedByNodeRef = stagingFacility.managedByNodeRef;
                facilityDao.update(facility);

                facilities.add(facility);

                MeasurementType primaryArea = lookUpDataManager.getMeasurementType(PRIMARY_AREA);
                MeasurementType secondaryArea = lookUpDataManager.getMeasurementType(SECONDARY_AREA);

                CategoryCode categoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacility.categoryCode, stagingFacility.categoryCodeServiceAgency);
                if (categoryCode != null) {
                    FacilityMeasurement primary = new FacilityMeasurement();
                    primary.facilityRef = facility.getRef();
                    primary.uomCode = categoryCode.primaryUomCode;
                    primary.value = getDoubleFromString(stagingFacility.measurementPrimaryAreaValue);
                    primary.measurementTypeRef = (MeasurementTypeRef) primaryArea.getRef();

                    facilityManager.addFacilityMeasurement(primary);

                    Double value1 = getDoubleFromString(stagingFacility.primaryAreaValue);
                    Double value2 = getDoubleFromString(stagingFacility.measurementSecondAreaValue);
                    Double value3 = getDoubleFromString(stagingFacility.measurementThirdAreaValue);

                    if (!categoryCode.primaryUomCode.equals(categoryCode.uom1Code) && !categoryCode.uom1Code.isEmpty() && value1 > 0.0) {
                        FacilityMeasurement secondary = new FacilityMeasurement();
                        secondary.facilityRef = facility.getRef();
                        secondary.uomCode = categoryCode.uom1Code;
                        secondary.value = value1;
                        secondary.measurementTypeRef = (MeasurementTypeRef) secondaryArea.getRef();
                        facilityManager.addFacilityMeasurement(secondary);
                    }

                    if (!categoryCode.primaryUomCode.equals(categoryCode.uom2Code) && !categoryCode.uom2Code.isEmpty() && value2 > 0.0) {
                        FacilityMeasurement secondary = new FacilityMeasurement();
                        secondary.facilityRef = (FacilityRef) facility.getRef();
                        secondary.uomCode = categoryCode.uom2Code;
                        secondary.value = value2;
                        secondary.measurementTypeRef = (MeasurementTypeRef) secondaryArea.getRef();
                        facilityManager.addFacilityMeasurement(secondary);
                    }

                    if (!categoryCode.primaryUomCode.equals(categoryCode.uom3Code) && !categoryCode.uom3Code.isEmpty() && value3 > 0.0) {
                        FacilityMeasurement secondary = new FacilityMeasurement();
                        secondary.facilityRef = (FacilityRef) facility.getRef();
                        secondary.uomCode = categoryCode.uom3Code;
                        secondary.value = value3;
                        secondary.measurementTypeRef = (MeasurementTypeRef) secondaryArea.getRef();
                        facilityManager.addFacilityMeasurement(secondary);
                    }
                }
            } catch (Exception e) {
                // Fortify Note: Keeping broad catch exception to insure the for loop fully processes
                logFacilityIngestError("Facility", "Serial", stagingFacility.dmlssFacilitySerial, e);
            }
        }

        return facilities;
    }

    public List<StagingFacility> insertStagingFacilities(List<StagingFacility> stagingFacilities) {
        List<StagingFacility> stagingFacilities1 = new ArrayList<>();

        for (StagingFacility stagingFacility : stagingFacilities) {
            StagingFacility stagingFacility1 = insertStagingFacility(stagingFacility);
            stagingFacilities1.add(stagingFacility1);
        }
        return stagingFacilities1;

    }

    public Facility getFacilityByStagingRecord(StagingFacility stagingFacility) {
        Facility facility = null;

        if (null != stagingFacility) {
            if (!StringUtil.isEmptyOrNull(stagingFacility.facilityRpuid)) {
                facility = facilityDao.findByUID(stagingFacility.facilityRpuid);
            } else {
                facility = facilityDao.findBySerialAndDodaac(getIntegerFromString(stagingFacility.dmlssFacilitySerial), stagingFacility.siteDodaac);
            }
        }

        return facility;
    }

    ////////////////////////
    // 3a. Facility Notes...
    ////////////////////////

    public List<Facility> createFacilityNoteFromStagingList(List<StagingFacilityNote> stagingFacilityNotes) {
        List<Facility> facilities = new ArrayList<>();

        stagingFacilityNotes.forEach(sfn -> {
            try {
                Facility facility = facilityDao.findBySerialAndDodaac(sfn.dmlssFacilitySerial, sfn.siteDodaac);
                if (facility == null) return;

                Note note = convertStagingFacilityNoteToFacilityNote(sfn);
                if (!StringUtil.isBlankOrNull(note.noteText)) {
                    facility.notes.add(note);
                    facility = facilityDao.update(facility);
                    facilities.add(facility);
                }
            } catch (Exception e) {
                logFacilityIngestError("Facility Node", "Note Serial", sfn.dmlssNoteSerial, e);
            }
        });

        return facilities;
    }

    private void logFacilityIngestError(String recordType, String recordIdentifierLabel, String recordIdentifier, Exception e) {
        logger.error("FI = Error loading {}. {}: {}\r\nError: {}", recordType, recordIdentifierLabel, recordIdentifier, StringUtil.getExceptionText(e, true));

    }

    private Note convertStagingFacilityNoteToFacilityNote(StagingFacilityNote stagingFacilityNote) {
        Note note = new Note();
        note.noteId = stringUtil.getUUID();
        note.noteText = stagingFacilityNote.note;
        note.dateCreated = getDateFromString(stagingFacilityNote.noteDate);
        note.dateModified = new Date();
        note.firstName = "";
        note.lastName = "";
        note.userId = "";
        return note;
    }

    public StagingFacilityNote insertStagingFacilityNote(StagingFacilityNote stagingFacilityNote) {
        return stagingFacilityNoteDao.insert(stagingFacilityNote);
    }

    public List<StagingFacilityNote> insertStagingFacilityNotes(List<StagingFacilityNote> stagingFacilityNotes) {
        List<StagingFacilityNote> stagingFacilityNotes1 = new ArrayList<>();

        for (StagingFacilityNote stagingFacilityNote : stagingFacilityNotes) {
            StagingFacilityNote stagingFacilityNote1 = insertStagingFacilityNote(stagingFacilityNote);
            stagingFacilityNotes1.add(stagingFacilityNote1);
        }
        return stagingFacilityNotes1;

    }

    /////////////////////////////
    // 3b. Facility Allocation
    //////////////////////////////

    public List<FacilityAllocation> createFacilityAllocationFromStagingList(List<StagingFacilityAllocation> stagingFacilityAllocations) {
        List<FacilityAllocation> facilityAllocations = new ArrayList<>();
        stagingFacilityAllocations.forEach(sfa -> {
            try {
                FacilityAllocation facilityAllocation = convertStagingFacilityAllocationToFacilityAllocation(sfa);
                facilityAllocationDao.insert(facilityAllocation);
                facilityAllocations.add(facilityAllocation);
            } catch (Exception e) {
                logFacilityIngestError("Facility Allocation", "Serial", sfa.dmlssAllocSerial, e);
            }
        });

        return facilityAllocations;
    }

    public List<FacilityFunction> createFacilityFunctionFromStagingList(List<StagingFacilityFunction> stagingFacilityFunctionList) {
        List<FacilityFunction> facilityFunctions = new ArrayList<>();
        stagingFacilityFunctionList.forEach(sff -> {
            try {
                FacilityFunction facilityFunction = convertStagingFacilityFunctionToFacilityFunction(sff);
                facilityFunctionDao.insert(facilityFunction);
                facilityFunctions.add(facilityFunction);
            } catch (Exception e) {
                logFacilityIngestError("Facility Function", "Category Code", sff.functionalCategoryCode, e);
            }
        });

        return facilityFunctions;
    }

    private FacilityFunction convertStagingFacilityFunctionToFacilityFunction(StagingFacilityFunction stagingFacilityFunction) {
        FacilityFunction facilityFunction = new FacilityFunction();

        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityFunction.dmlssFacilitySerial, stagingFacilityFunction.siteDodaac);
        facilityFunction.facilityRef = facility.getRef();

        CategoryCode categoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacilityFunction.functionalCategoryCode, stagingFacilityFunction.functionalCatCodeServiceAgency);
        if (categoryCode != null) {
            facilityFunction.categoryCodeId = categoryCode.getId();
        }

        facilityFunction.functionalGrossAreaValue = getDoubleFromString(stagingFacilityFunction.functionalGrossAreaValue);
        facilityFunction.functionalGrossAreaUomCode = stagingFacilityFunction.functionalGrossAreaUom;
        facilityFunction.primaryLocation = stagingFacilityFunction.primaryLocation;
        return facilityFunction;
    }

    private FacilityAllocation convertStagingFacilityAllocationToFacilityAllocation(StagingFacilityAllocation stagingFacilityAllocation) {
        FacilityAllocation facilityAllocation = new FacilityAllocation();

        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityAllocation.dmlssFacilitySerial, stagingFacilityAllocation.siteDodaac);
        facilityAllocation.facilityRef = facility.getRef();

        OrganizationCode userOrg = lookUpDataManager.getOrganizationCode(stagingFacilityAllocation.userOrganizationRefCode);
        if (userOrg != null) {
            facilityAllocation.userOrganizationRef = userOrg.getRef();
        }

        MainAccountCode sustainmentFund = lookUpDataManager.getMainAccountCode(stagingFacilityAllocation.sustainmentFundRefCode, stagingFacilityAllocation.sustainmentFundRefName);
        if (sustainmentFund != null) {
            facilityAllocation.sustainmentFundRef = sustainmentFund.getRef();
        }

        OrganizationCode sustainmentOrg = lookUpDataManager.getOrganizationCode(stagingFacilityAllocation.sustainmentOrgRefCode);
        if (sustainmentOrg != null) {
            facilityAllocation.sustainmentOrgRef = sustainmentOrg.getRef();
        }

        MainAccountCode operationalFund = lookUpDataManager.getMainAccountCode(stagingFacilityAllocation.operationalFundRefCode, stagingFacilityAllocation.operationalFundRefName);
        if (operationalFund != null) {
            facilityAllocation.operationalFundRef = operationalFund.getRef();
        }

        OrganizationCode operationalOrg = lookUpDataManager.getOrganizationCode(stagingFacilityAllocation.operationalOrgRefCode);
        if (operationalOrg != null) {
            facilityAllocation.operationalOrgRef = operationalOrg.getRef();
        }

        CategoryCode categoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacilityAllocation.categoryCode, stagingFacilityAllocation.categoryCodeServiceAgency);
        if (categoryCode != null) {
            facilityAllocation.categoryCodeId = categoryCode.getId();
        }

        facilityAllocation.sizeQty = getDoubleFromString(stagingFacilityAllocation.sizeQty);
        facilityAllocation.sizeQtyUomCode = stagingFacilityAllocation.sizeQtyUom;
        facilityAllocation.sharedUseType = stagingFacilityAllocation.sharedUseType;
        facilityAllocation.dmlssAllocSerial = getIntegerFromString(stagingFacilityAllocation.dmlssAllocSerial);

        ReimbursableAgreementSupport reimbursableAgreementSupport = lookUpDataManager.getReimbursableAgreementSupportCode(stagingFacilityAllocation.reimbAgrmntSupportRefCode);
        if (reimbursableAgreementSupport != null) {
            facilityAllocation.reimbursableAgreementSupportRef = reimbursableAgreementSupport.getRef();
        }

        return facilityAllocation;
    }

    public List<StagingFacilityAllocation> insertStagingFacilityAllocations(List<StagingFacilityAllocation> stagingFacilityAllocations) {
        List<StagingFacilityAllocation> stagingFacilityAllocations1 = new ArrayList<>();

        for (StagingFacilityAllocation stagingFacilityAllocation : stagingFacilityAllocations) {
            StagingFacilityAllocation stagingFacilityAllocation1 = stagingFacilityAllocationDao.insert(stagingFacilityAllocation);
            stagingFacilityAllocations1.add(stagingFacilityAllocation1);
        }
        return stagingFacilityAllocations1;

    }

    /////////////////////////////
    // 3c. Facility Configuration
    //////////////////////////////
    public List<FacilityConfiguration> createFacilityConfigurationFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);
        Facility facility = getFacilityByStagingRecord(stagingFacility);

        if (null == facility) {
            throw new ApplicationException(NO_FACILITY_ERR);
        }

        List<FacilityConfiguration> facilityConfigurations = new ArrayList<>();
        List<StagingFacilityConfiguration> configurations = stagingFacilityConfigurationDao.findByFacility(facility);

        for (StagingFacilityConfiguration stagingFacilityConfiguration : configurations) {
            FacilityConfiguration facilityConfiguration = convertStagingFacilityConfigurationToFacilityConfiguration(stagingFacilityConfiguration);
            facilityConfiguration = facilityConfigurationDao.insert(facilityConfiguration);
            facilityConfigurations.add(facilityConfiguration);
        }

        return facilityConfigurations;
    }

    private FacilityConfiguration convertStagingFacilityConfigurationToFacilityConfiguration(StagingFacilityConfiguration stagingFacilityConfiguration) {
        FacilityConfiguration facilityConfiguration = new FacilityConfiguration();
        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityConfiguration.dmlssFacilitySerial, stagingFacilityConfiguration.siteDodaac);
        facilityConfiguration.facilityRef = facility.getRef();

        CategoryCode designCategoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacilityConfiguration.designCategoryCode, stagingFacilityConfiguration.designCatCodeServiceAgency);

        if (designCategoryCode != null) {
            facilityConfiguration.designCategoryCodeId = designCategoryCode.getId();
        }

        facilityConfiguration.designSizeQty = getDoubleFromString(stagingFacilityConfiguration.designSizeQty);
        facilityConfiguration.designSizeUom = stagingFacilityConfiguration.designSizeUom;
        facilityConfiguration.dmlssConfigSerial = getIntegerFromString(stagingFacilityConfiguration.dmlssConfigSerial);
        return facilityConfiguration;
    }

    public List<FacilityConfiguration> createFacilityConfigurationFromStagingByRpsuid(String rpsuid) throws ApplicationException {
        List<StagingFacility> stagingFacilities = stagingFacilityDao.findByRpsuid(rpsuid);
        List<FacilityConfiguration> facilityConfigurations = new ArrayList<>();

        for (StagingFacility stagingFacility : stagingFacilities) {
            facilityConfigurations.addAll(createFacilityConfigurationFromStagingById(stagingFacility.getId()));
        }

        return facilityConfigurations;
    }

    public StagingFacilityConfiguration insertStagingFacilityConfiguration(StagingFacilityConfiguration stagingFacilityConfiguration) {
        return stagingFacilityConfigurationDao.insert(stagingFacilityConfiguration);
    }

    public List<FacilityConfiguration> createFacilityConfigurationFromStagingList(List<StagingFacilityConfiguration> stagingFacilityConfigurationList) {
        List<FacilityConfiguration> facilityConfigurations = new ArrayList<>();

        stagingFacilityConfigurationList.forEach(sfc -> {
            try {
                FacilityConfiguration facilityConfiguration = convertStagingFacilityConfigurationToFacilityConfiguration(sfc);
                facilityConfigurationDao.insert(facilityConfiguration);
                facilityConfigurations.add(facilityConfiguration);
            } catch (Exception e) {
                logFacilityIngestError("Facility Configuration", "Serial", sfc.dmlssConfigSerial, e);
            }
        });

        return facilityConfigurations;
    }

    public List<StagingFacilityConfiguration> insertStagingFacilityConfigurations(List<StagingFacilityConfiguration> stagingFacilityConfigurationList) {
        List<StagingFacilityConfiguration> stagingFacilityConfigurationList1 = new ArrayList<>();

        for (StagingFacilityConfiguration stagingFacilityConfiguration : stagingFacilityConfigurationList) {
            StagingFacilityConfiguration stagingFacilityConfiguration1 = insertStagingFacilityConfiguration(stagingFacilityConfiguration);
            stagingFacilityConfigurationList1.add(stagingFacilityConfiguration1);
        }
        return stagingFacilityConfigurationList1;
    }


    /////////////////////////////
    // 3d. Facility Function
    //////////////////////////////

    public List<FacilityFunction> createFacilityFunctionFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);
        Facility facility = getFacilityByStagingRecord(stagingFacility);

        if (null == facility) {
            throw new ApplicationException(NO_FACILITY_ERR);
        }

        List<FacilityFunction> facilityFunctions = new ArrayList<>();
        List<StagingFacilityFunction> functions = stagingFacilityFunctionDao.findByFacility(facility);

        for (StagingFacilityFunction stagingFacilityFunction : functions) {
            FacilityFunction facilityFunction = convertStagingFacilityFunctionToFacilityFunction(stagingFacilityFunction);
            FacilityFunction facilityFunctionNew = facilityFunctionDao.insert(facilityFunction);
            facilityFunctions.add(facilityFunctionNew);
        }

        return facilityFunctions;
    }

    public List<StagingFacilityFunction> insertStagingFacilityFunctions(List<StagingFacilityFunction> stagingFacilityFunctionList) {
        List<StagingFacilityFunction> stagingFacilityFunctionList1 = new ArrayList<>();

        for (StagingFacilityFunction stagingFacilityFunction : stagingFacilityFunctionList) {
            StagingFacilityFunction stagingFacilityFunction1 = stagingFacilityFunctionDao.insert(stagingFacilityFunction);
            stagingFacilityFunctionList1.add(stagingFacilityFunction1);
        }
        return stagingFacilityFunctionList1;
    }

    /////////////////////////////
    // 3e. Facility Review
    //////////////////////////////

    public List<FacilityReview> createFacilityReviewFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);
        Facility facility = getFacilityByStagingRecord(stagingFacility);

        if (null == facility) {
            throw new ApplicationException(NO_FACILITY_ERR);
        }

        List<FacilityReview> facilityReviews = new ArrayList<>();
        List<StagingFacilityReview> reviews = stagingFacilityReviewDao.findByFacility(facility);

        for (StagingFacilityReview stagingFacilityReview : reviews) {
            FacilityReview facilityReview = convertStagingFacilityReviewToFacilityReview(stagingFacilityReview);

            if (facilityReview != null) {
                if (facilityReview.assetReviewTypeRef == null) {
                    Note note = new Note();
                    String noteText = "Review Data From DMLSS : " + "Description :" + stagingFacilityReview.assetReviewDescription + " Review Date :" + stagingFacilityReview.reviewDate + " Key Event ID :" + stagingFacilityReview.assetReviewIdentifier;
                    note.noteId = stringUtil.getUUID();
                    note.noteText = noteText;
                    note.dateCreated = new Date();
                    note.dateModified = new Date();
                    note.firstName = "";
                    note.lastName = "";
                    note.userId = "";
                    facilityManager.saveFacilityNote(facility.getId(), note);
                }
            }
        }

        return facilityReviews;
    }

    private FacilityReview convertStagingFacilityReviewToFacilityReview(StagingFacilityReview stagingFacilityReview) {
        if (StringUtil.isEmptyOrNull(stagingFacilityReview.assetReviewDescription)) {
            //TODO: Tom - Why do we care about the assetReviewDescription when we might not even use it.
            logger.warn("FI - Not converting Facility Review {}.  AssetReviewDescription is empty.", stagingFacilityReview.assetReviewIdentifier);
            return null;
        }

        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityReview.dmlssFacilitySerial, stagingFacilityReview.siteDodaac);

        FacilityReview facilityReview = new FacilityReview();

        String description = StringUtil.truncate(stagingFacilityReview.assetReviewDescription, 35);

        facilityReview.assetReviewDescription = stagingFacilityReview.assetReviewDescription;
        facilityReview.facilityRef = facility.getRef();
        facilityReview.reviewDate = getDateFromString(stagingFacilityReview.reviewDate);
        facilityReview.fairMarketValue = new MonetaryValue(stagingFacilityReview.fairMarketValue);
        facilityReview.assetReviewIdentifier = stagingFacilityReview.assetReviewIdentifier;
        facilityReview.dmlssEventSerial = stagingFacilityReview.dmlssEventSerial;

        AssetReviewType assetReviewType = lookUpDataManager.getAssetReviewTypeByDesc(description);
        if (assetReviewType != null) {
            facilityReview.assetReviewTypeRef = (AssetReviewTypeRef) assetReviewType.getRef();
            facilityReview.assetReviewDescription = null;
        } else {
            StagingReviewMapping reviewMapping = lookUpDataManager.getAssetReviewMappingByDesc(stagingFacilityReview.assetReviewDescription);
            if (reviewMapping != null) {
                assetReviewType = lookUpDataManager.getAssetReviewTypeByDesc(reviewMapping.title);

                if (assetReviewType != null) {
                    facilityReview.assetReviewTypeRef = assetReviewType.getRef();
                    facilityReview.assetReviewDescription = stagingFacilityReview.assetReviewDescription;
                }
            }
        }

        return facilityReview;
    }

    public List<FacilityReview> createFacilityReviewFromStagingByRpsuid(String rpsuid) throws ApplicationException {
        List<StagingFacility> stagingFacilities = stagingFacilityDao.findByRpsuid(rpsuid);
        List<FacilityReview> facilityReviews = new ArrayList<>();

        for (StagingFacility stagingFacility : stagingFacilities) {
            facilityReviews.addAll(createFacilityReviewFromStagingById(stagingFacility.getId()));
        }

        return facilityReviews;
    }

    public List<StagingFacilityReview> insertStagingFacilityReviews(List<StagingFacilityReview> stagingFacilityReviewList) {
        List<StagingFacilityReview> stagingFacilityReviewList1 = new ArrayList<>();

        for (StagingFacilityReview stagingFacilityReview : stagingFacilityReviewList) {
            StagingFacilityReview stagingFacilityReview1 = insertStagingFacilityReview(stagingFacilityReview);
            stagingFacilityReviewList1.add(stagingFacilityReview1);
        }
        return stagingFacilityReviewList1;
    }

    public StagingFacilityReview insertStagingFacilityReview(StagingFacilityReview stagingFacilityReview) {
        return stagingFacilityReviewDao.insert(stagingFacilityReview);
    }

    public List<FacilityReview> createFacilityReviewFromStagingList(List<StagingFacilityReview> stagingFacilityReviewList) {
        List<FacilityReview> facilityReviews = new ArrayList<>();

        stagingFacilityReviewList.forEach(stagingFacilityReview -> {
            try {
                FacilityReview facilityReview = convertStagingFacilityReviewToFacilityReview(stagingFacilityReview);
                if (facilityReview == null) {
                    logger.warn("FI - Skipping Facility Review {}", stagingFacilityReview.assetReviewIdentifier);
                    return;
                }

                if (facilityReview.assetReviewTypeRef == null) {
                    Note note = new Note();
                    String noteText = "Review Data From DMLSS : " + "Description :" + stagingFacilityReview.assetReviewDescription + " Review Date :" + stagingFacilityReview.reviewDate + " Key Event ID :" + stagingFacilityReview.assetReviewIdentifier;
                    note.noteId = stringUtil.getUUID();
                    note.noteText = noteText;
                    note.dateCreated = new Date();
                    note.dateModified = new Date();
                    note.firstName = "";
                    note.lastName = "";
                    note.userId = "";
                    facilityManager.saveFacilityNote(facilityReview.facilityRef.id, note);
                } else {
                    facilityReviewDao.insert(facilityReview);
                    facilityReviews.add(facilityReview);
    }

            } catch (Exception e) {
                logFacilityIngestError("Facility Review", "Serial", stagingFacilityReview.assetReviewIdentifier, e);
            }

        });

        return facilityReviews;
    }

    /////////////////////////////
    // 3f. Facility Occupancy
    //////////////////////////////

    public List<FacilityOccupancy> createFacilityOccupancyFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);
        Facility facility = getFacilityByStagingRecord(stagingFacility);

        if (null == facility) {
            throw new ApplicationException(NO_FACILITY_ERR);
        }

        List<FacilityOccupancy> facilityOccupancies = new ArrayList<>();
        List<StagingFacilityOccupancy> occupancies = stagingFacilityOccupancyDao.findByFacility(facility);

        for (StagingFacilityOccupancy stagingFacilityOccupancy : occupancies) {
            FacilityOccupancy facilityOccupancy = convertStagingFacilityOccupancyToFacilityOccupancy(stagingFacilityOccupancy);
            // Do not insert duplicate Occupancy Type...
            if (facilityOccupancyDao.findBySerial(facility.getId(), getIntegerFromString(stagingFacilityOccupancy.dmlssOccupancySerial)) == null) {
                FacilityOccupancy facilityOccupancyNew = facilityOccupancyDao.insert(facilityOccupancy);
                facilityOccupancies.add(facilityOccupancyNew);
            }
        }

        return facilityOccupancies;
    }

    private FacilityOccupancy convertStagingFacilityOccupancyToFacilityOccupancy(StagingFacilityOccupancy stagingFacilityOccupancy) {
        FacilityOccupancy facilityOccupancy = new FacilityOccupancy();
        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityOccupancy.dmlssFacilitySerial, stagingFacilityOccupancy.siteDodaac);
        facilityOccupancy.facilityRef = facility.getRef();

        OccupancyType occupancyType = lookUpDataManager.getOccupancyType(stagingFacilityOccupancy.occupancyTypeRefType);
        if (occupancyType != null) {
            facilityOccupancy.occupancyTypeRef = occupancyType.getRef();
        }

        NfpaConstructionType nfpaConstructionType = lookUpDataManager.getNfpaConstructionType(stagingFacilityOccupancy.nfpaConstructionTypeRefName);
        if (nfpaConstructionType != null) {
            facilityOccupancy.nfpaConstructionTypeRef = nfpaConstructionType.getRef();
        }

        facilityOccupancy.dmlssOccupancySerial = getIntegerFromString(stagingFacilityOccupancy.dmlssOccupancySerial);
        return facilityOccupancy;
    }

    public List<FacilityOccupancy> createFacilityOccupancyFromStagingList(List<StagingFacilityOccupancy> stagingFacilityOccupancyList) {
        List<FacilityOccupancy> facilityOccupancies = new ArrayList<>();

        stagingFacilityOccupancyList.forEach(sfa -> {
            try {
                FacilityOccupancy facilityOccupancy = convertStagingFacilityOccupancyToFacilityOccupancy(sfa);
                facilityOccupancyDao.insert(facilityOccupancy);
                facilityOccupancies.add(facilityOccupancy);
            } catch (Exception e) {
                logFacilityIngestError("Facility Occupancy", "Serial", sfa.dmlssOccupancySerial, e);
            }
        });

        return facilityOccupancies;
    }

    public List<StagingFacilityOccupancy> insertStagingFacilityOccupancies(List<StagingFacilityOccupancy> stagingFacilityOccupancyList) {
        List<StagingFacilityOccupancy> stagingFacilityOccupancyList1 = new ArrayList<>();

        for (StagingFacilityOccupancy stagingFacilityOccupancy : stagingFacilityOccupancyList) {
            StagingFacilityOccupancy stagingFacilityOccupancy1 = stagingFacilityOccupancyDao.insert(stagingFacilityOccupancy);
            stagingFacilityOccupancyList1.add(stagingFacilityOccupancy1);
        }
        return stagingFacilityOccupancyList1;
    }

    /////////////////////////////
    // 3g. Facility Measurement.
    //////////////////////////////


    public List<FacilityMeasurement> createFacilityMeasurementFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);
        Facility facility = getFacilityByStagingRecord(stagingFacility);

        if (null == facility || null == stagingFacility) {
            throw new ApplicationException(NO_FACILITY_ERR);
        }

        List<FacilityMeasurement> facilityMeasurements = new ArrayList<>();

        MeasurementType primaryArea = lookUpDataManager.getMeasurementType(PRIMARY_AREA);
        MeasurementType secondaryArea = lookUpDataManager.getMeasurementType(SECONDARY_AREA);

        CategoryCode categoryCode = lookUpDataManager.getCategoryCodeByService(stagingFacility.categoryCode, stagingFacility.categoryCodeServiceAgency);
        if (null != categoryCode) {
            FacilityMeasurement primary = new FacilityMeasurement();
            primary.facilityRef = (FacilityRef) facility.getRef();
            primary.uomCode = categoryCode.primaryUomCode;
            primary.value = getDoubleFromString(stagingFacility.measurementPrimaryAreaValue);
            primary.measurementTypeRef = (MeasurementTypeRef) primaryArea.getRef();

            FacilityMeasurement primaryFacilityMeasurement = facilityManager.addFacilityMeasurement(primary);
            facilityMeasurements.add(primaryFacilityMeasurement);

            Double value1 = getDoubleFromString(stagingFacility.primaryAreaValue);
            Double value2 = getDoubleFromString(stagingFacility.measurementSecondAreaValue);
            Double value3 = getDoubleFromString(stagingFacility.measurementThirdAreaValue);

            if (!categoryCode.primaryUomCode.equals(categoryCode.uom1Code) && !categoryCode.uom1Code.isEmpty() && value1 > 0.0) {
                FacilityMeasurement secondary = new FacilityMeasurement();
                secondary.facilityRef = (FacilityRef) facility.getRef();
                secondary.uomCode = categoryCode.uom1Code;
                secondary.value = value1;
                secondary.measurementTypeRef = (MeasurementTypeRef) secondaryArea.getRef();
                facilityMeasurements.add(facilityManager.addFacilityMeasurement(secondary));
            }

            if (!categoryCode.primaryUomCode.equals(categoryCode.uom2Code) && !categoryCode.uom2Code.isEmpty() && value2 > 0.0) {
                FacilityMeasurement secondary = new FacilityMeasurement();
                secondary.facilityRef = (FacilityRef) facility.getRef();
                secondary.uomCode = categoryCode.uom2Code;
                secondary.value = value2;
                secondary.measurementTypeRef = (MeasurementTypeRef) secondaryArea.getRef();
                facilityMeasurements.add(facilityManager.addFacilityMeasurement(secondary));
            }

            if (!categoryCode.primaryUomCode.equals(categoryCode.uom3Code) && !categoryCode.uom3Code.isEmpty() && value3 > 0.0) {
                FacilityMeasurement secondary = new FacilityMeasurement();
                secondary.facilityRef = (FacilityRef) facility.getRef();
                secondary.uomCode = categoryCode.uom3Code;
                secondary.value = value3;
                secondary.measurementTypeRef = (MeasurementTypeRef) secondaryArea.getRef();
                facilityMeasurements.add(facilityManager.addFacilityMeasurement(secondary));
            }
        }

        return facilityMeasurements;
    }

    public List<FacilityMeasurement> createFacilityMeasurementFromStagingByRpsuid(String rpsuid) throws ApplicationException {
        List<StagingFacility> stagingFacilities = stagingFacilityDao.findByRpsuid(rpsuid);
        List<FacilityMeasurement> facilityMeasurements = new ArrayList<>();

        for (StagingFacility stagingFacility : stagingFacilities) {
            facilityMeasurements.addAll(createFacilityMeasurementFromStagingById(stagingFacility.getId()));
        }

        return facilityMeasurements;
    }

    /////////////////////////////
    // 3h. Facility Permits
    //////////////////////////////

    public List<FacilityPermit> createFacilityPermitFromStagingById(String id) throws ApplicationException {
        StagingFacility stagingFacility = stagingFacilityDao.findById(id);
        Facility facility = getFacilityByStagingRecord(stagingFacility);
        PermitType permitType = null;

        if (null == facility) {
            throw new ApplicationException(NO_FACILITY_ERR);
        }

        List<FacilityPermit> facilityPermits = new ArrayList<>();
        List<String> addedFacilityPermitIds = new ArrayList<>();
        List<StagingFacilityPermit> permits = stagingFacilityPermitDao.findByFacility(facility);

        for (StagingFacilityPermit stagingFacilityPermit : permits) {
            FacilityPermit facilityPermit = convertStagingFacilityPermitToFacilityPermit(stagingFacilityPermit);
            FacilityPermit facilityPermitNew = facilityPermitDao.insert(facilityPermit);
            facilityPermits.add(facilityPermitNew);
        }

        return facilityPermits;
    }

    private FacilityPermit convertStagingFacilityPermitToFacilityPermit(StagingFacilityPermit stagingFacilityPermit) {
        FacilityPermit facilityPermit = new FacilityPermit();
        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityPermit.dmlssFacilitySerial, stagingFacilityPermit.siteDodaac);
        facilityPermit.facilityRef = facility.getRef();
        facilityPermit.permitNumber = stagingFacilityPermit.permitNumber;

        PermitType permitType = null;
        if (!StringUtil.isBlankOrNull(stagingFacilityPermit.permitTypeName) && stagingFacilityPermit.permitTypeName.equalsIgnoreCase(DMLSS_PERMT_TYPE_WATER.substring(0, 20))) {
            permitType = lookUpDataManager.getPermitType(DMLSS_PERMT_TYPE_WATER);
        } else {
            if (StringUtil.isBlankOrNull(stagingFacilityPermit.permitTypeName) == false) {
                permitType = lookUpDataManager.getPermitType(stagingFacilityPermit.permitTypeName);
            }
        }

        if (permitType != null) {
            facilityPermit.permitTypeRef = permitType.getRef();
        }

        facilityPermit.issueDate = getDateFromString(stagingFacilityPermit.issueDate);
        facilityPermit.expirationDate = getDateFromString(stagingFacilityPermit.expirationDate);
        if (!StringUtil.isEmptyOrNull(stagingFacilityPermit.regulatoryRequirement)) {
            facilityPermit.regulatoryRequirement = StringUtil.toDisplayCase(stagingFacilityPermit.regulatoryRequirement);
        }

        facilityPermit.holderOrganization = stagingFacilityPermit.permitOrgName;
        if (!StringUtil.isEmptyOrNull(stagingFacilityPermit.purpose)) {
            facilityPermit.purpose = StringUtil.toDisplayCase(stagingFacilityPermit.purpose);
        }

        return facilityPermit;
    }

    public List<FacilityPermit> createFacilityPermitFromStagingByRpsuid(String rpsuid) throws ApplicationException {
        List<StagingFacility> stagingFacilities = stagingFacilityDao.findByRpsuid(rpsuid);
        List<FacilityPermit> facilityPermits = new ArrayList<>();

        for (StagingFacility stagingFacility : stagingFacilities) {
            facilityPermits.addAll(createFacilityPermitFromStagingById(stagingFacility.getId()));
        }

        return facilityPermits;
    }

    public List<StagingFacilityPermit> insertStagingFacilityPermits(List<StagingFacilityPermit> stagingFacilityPermitList) {
        List<StagingFacilityPermit> stagingFacilityPermitList1 = new ArrayList<>();

        for (StagingFacilityPermit stagingFacilityPermit : stagingFacilityPermitList) {
            StagingFacilityPermit stagingFacilityPermit1 = insertStagingFacilityPermit(stagingFacilityPermit);
            stagingFacilityPermitList1.add(stagingFacilityPermit1);
        }
        return stagingFacilityPermitList1;
    }

    public StagingFacilityPermit insertStagingFacilityPermit(StagingFacilityPermit stagingFacilityPermit) {
        return stagingFacilityPermitDao.insert(stagingFacilityPermit);
    }


    public List<FacilityPermit> createFacilityPermitFromStagingList(List<StagingFacilityPermit> stagingFacilityPermits) {
        List<FacilityPermit> facilityPermits = new ArrayList<>();

        stagingFacilityPermits.forEach(sfa -> {
            try {
                FacilityPermit facilityPermit = convertStagingFacilityPermitToFacilityPermit(sfa);
                facilityPermitDao.insert(facilityPermit);
                facilityPermits.add(facilityPermit);
            } catch (Exception e) {
                logFacilityIngestError("Facility Permit", "Permit Number", sfa.permitNumber, e);
            }
        });

        return facilityPermits;
    }

    /////////////////////////////
    // 3i. Facility Attachments
    //////////////////////////////


    public List<Attachment> createFacilityAttachmentsFromStagingList(List<StagingFacilityAttachment> stagingFacilityAttachments) {

        List<Attachment> facilities = new ArrayList<>();
        for (StagingFacilityAttachment stagingFacilityAttachment : stagingFacilityAttachments) {
            Attachment facilityUpdated = addFacilityAttachmentFromStaging(stagingFacilityAttachment);
            facilities.add(facilityUpdated);
        }
        return facilities;
    }

    public Attachment addFacilityAttachmentFromStaging(StagingFacilityAttachment stagingFacilityAttachment) {

        Facility facility = facilityDao.findBySerialAndDodaac(stagingFacilityAttachment.dmlssFacilitySerial, stagingFacilityAttachment.siteDodaac);

        // If facility Not found, see if you can find by RPUID.
        if (facility == null) {
            facility = facilityDao.findByUID(stagingFacilityAttachment.facilityRpuid);
        }

        if (facility == null) {
            return null;
        }

        Attachment attachment = new Attachment();

        attachment.description = "This was imported from the DMLSS Database";
        attachment.section = "";

        attachment.fileRef = new FileRef();
        if (stagingFacilityAttachment.fileManager != null) {
            attachment.fileRef.id = stagingFacilityAttachment.fileManager.getId();
            attachment.fileRef.fileId = stagingFacilityAttachment.fileManager.getId();
            attachment.fileRef.filePath = stagingFacilityAttachment.fileManager.filePath;
            attachment.fileRef.fileSize = stagingFacilityAttachment.fileManager.fileSize;
            attachment.fileRef.uploadedBy = stagingFacilityAttachment.fileManager.uploadedBy;
            attachment.fileRef.uploadedByName = stagingFacilityAttachment.fileManager.uploadedBy;
            attachment.fileRef.uploadedFileName = stagingFacilityAttachment.fileName;
            attachment.fileRef.uploadDateTime = stagingFacilityAttachment.fileDate;
        } else {
            attachment.fileRef.uploadDateTime = stagingFacilityAttachment.fileDate;
            attachment.fileRef.uploadedFileName = stagingFacilityAttachment.fileName;
            attachment.fileRef.id = stagingFacilityAttachment.fileSerial;
            attachment.fileRef.fileId = stagingFacilityAttachment.fileSerial;
            if (!StringUtil.isBlankOrNull(stagingFacilityAttachment.fileSize)) {
                attachment.fileRef.fileSize = Long.parseLong(stagingFacilityAttachment.fileSize);
            }
            attachment.fileRef.filePath = stagingFacilityAttachment.filePath;
        }

        facilityManager.saveAttachment(facility.getId(), attachment);
        return attachment;
    }

    public List<StagingFacilityAttachment> insertStagingFacilityAttachments(List<StagingFacilityAttachment> stagingFacilityAttachmentList) {
        List<StagingFacilityAttachment> stagingFacilityAttachmentList1 = new ArrayList<>();

        for (StagingFacilityAttachment stagingFacilityAttachment : stagingFacilityAttachmentList) {
            StagingFacilityAttachment stagingFacilityAttachment1 = insertStagingFacilityAttachment(stagingFacilityAttachment);
            stagingFacilityAttachmentList1.add(stagingFacilityAttachment1);
        }
        return stagingFacilityAttachmentList1;
    }

    public StagingFacilityAttachment insertStagingFacilityAttachment(StagingFacilityAttachment stagingFacilityAttachment) {
        return stagingFacilityAttachmentDao.insert(stagingFacilityAttachment);
    }

    public List<StagingFacilityAttachment> getStagingFacilityAttachments(String siteDodaac, String dmlssFacilitySerial) {
        return stagingFacilityAttachmentDao.findByFacility(siteDodaac, dmlssFacilitySerial);
    }


    ////////////////////////////
    // 4. Helper Methods
    ////////////////////////////

    private Integer getIntegerFromString(String integerStr) {
        Integer retVal;

        if (!StringUtil.isEmptyOrNull(integerStr)) {
            retVal = Integer.valueOf(integerStr);
        } else {
            retVal = 0;
        }

        return retVal;
    }

    private Double getDoubleFromString(String doubleStr) {
        Double retVal;


        if (!StringUtil.isEmptyOrNull(doubleStr)) {
            retVal = Double.valueOf(doubleStr);
        } else {
            retVal = 0.0;
        }

        return retVal;
    }

    private Date getDateFromString(String dateStr) {
        Date retVal = null;

        if (!StringUtil.isEmptyOrNull(dateStr)) {
            retVal = EDateFormat.DMLSS.parse(dateStr, null);
        }

        return retVal;
    }

    private boolean getBooleanFromIndicator(String indicator) {
        boolean retVal = false;

        if (!StringUtil.isEmptyOrNull(indicator)) {
            retVal = (indicator.equals("Y")) ? true : false;
        }

        return retVal;
    }

    public void deleteStagingFacilityByFacility(String dodaac, String facilitySerial, EFacilityMigrationContent facilityMigrationContent) {
        if (facilityMigrationContent.includesFacilityData) {
            stagingFacilityDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityAllocationDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityConfigurationDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityFunctionDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityOccupancyDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityNoteDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityPermitDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
            stagingFacilityReviewDao.deleteManyByDodaacFacility(dodaac, facilitySerial);
        }

        if (facilityMigrationContent.includesFacilityAttachments){
            stagingFacilityAttachmentDao.deleteManyByDodaac(dodaac, facilitySerial);
        }
    }
    public void deleteDataBeforeload(String dodaac, String facilitySerial, EFacilityMigrationContent facilityMigrationContent) {
        deleteStagingFacilityByFacility(dodaac, facilitySerial, facilityMigrationContent);
        facilityManager.deleteFacilityByDodaac(dodaac, facilityMigrationContent, facilitySerial);
    }
}
