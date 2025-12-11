package logicole.servers.realproperty.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.filemanager.FileManager;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementType;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;
import logicole.common.datamodels.realproperty.rpim.RpimInstallation;
import logicole.common.datamodels.realproperty.rpim.RpimSite;
import logicole.common.datamodels.realproperty.staging.StagingFacility;
import logicole.common.datamodels.realproperty.staging.StagingFacilityAttachment;
import logicole.common.datamodels.realproperty.staging.StagingInstallation;
import logicole.common.datamodels.realproperty.staging.StagingSite;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.servers.realproperty.dao.InstallationDao;
import logicole.servers.realproperty.dao.SiteDao;
import logicole.servers.realproperty.dao.facility.*;
import logicole.servers.realproperty.dao.lookupdata.CommandClaimantDao;
import logicole.servers.realproperty.dao.lookupdata.installation.*;
import logicole.servers.realproperty.dao.rpim.RpimInstallationDao;
import logicole.servers.realproperty.dao.rpim.RpimSiteDao;
import logicole.servers.realproperty.dao.staging.*;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class DataloadManagerTest {

    private static final String ERR_STRING = "#ERR#";
    private static final String ACT_STRING = "ACT";
    private static final String RPIM_DATE_STRING = "2000-10-10";
    private static final String DATE_STRING = "10/10/2000";

    @InjectMocks
    @Spy
    private DataloadManager dataloadManager;
    @Mock
    private FacilityManager facilityManager;
    @Mock
    private LookUpDataManager lookUpDataManager;
    @Mock
    private InstallationDao installationDao;
    @Mock
    private SiteDao siteDao;
    @Mock
    private RpimInstallationDao rpimInstallationDao;
    @Mock
    private RpimSiteDao rpimSiteDao;
    @Mock
    private StagingInstallationDao stagingInstallationDao;
    @Mock
    private StagingSiteDao stagingSiteDao;
    @Mock
    private InstallationOperationalStatusDao installationOperationalStatusDao;
    @Mock
    private ReportingComponentDao reportingComponentDao;
    @Mock
    private CommandClaimantDao commandClaimantDao;
    @Mock
    private SiteOperationalStatusDao siteOperationalStatusDao;
    @Mock
    private EpaRegionDao epaRegionDao;
    @Mock
    private GsaRegionDao gsaRegionDao;
    @Mock
    private MetroStatisticalAreaDao metroStatisticalAreaDao;
    @Mock
    private FacilityDao facilityDao;
    @Mock
    private StagingFacilityDao stagingFacilityDao;
    @Mock
    private StagingFacilityAllocationDao stagingFacilityAllocationDao;
    @Mock
    private StagingFacilityConfigurationDao stagingFacilityConfigurationDao;
    @Mock
    private StagingFacilityFunctionDao stagingFacilityFunctionDao;
    @Mock
    private StagingFacilityReviewDao stagingFacilityReviewDao;
    @Mock
    private StagingFacilityOccupancyDao stagingFacilityOccupancyDao;
    @Mock
    private StagingFacilityPermitDao stagingFacilityPermitDao;
    @Mock
    private Installation installation;
    @Mock
    private Site site;
    @Mock
    private RpimInstallation rpimInstallation;
    @Mock
    private RpimSite rpimSite;
    @Mock
    private Facility facility;
    @Mock
    private StagingInstallation stagingInstallation;
    @Mock
    private StagingSite stagingSite;
    @Mock
    private ILogger logger;
    @Mock
    private Organization organization;
    @Mock
    private StagingFacility stagingFacility;
    @Mock
    private FacilityAllocationDao facilityAllocationDao;
    @Mock
    private FacilityConfigurationDao facilityConfigurationDao;
    @Mock
    private FacilityFunctionDao facilityFunctionDao;
    @Mock
    private FacilityReviewDao facilityReviewDao;
    @Mock
    private FacilityOccupancyDao facilityOccupancyDao;
    @Mock
    private FacilityPermitDao facilityPermitDao;

    private List<StagingInstallation> stagingInstallations;
    private List<StagingSite> stagingSites;

    @Before
    public void setUp() throws Exception {
        installation = new Installation();
        installation.setId(ObjectId.get().toHexString());
        site = new Site();
        site.setId(ObjectId.get().toHexString());

        rpimInstallation = new RpimInstallation();
        rpimInstallation.setId(ObjectId.get().toHexString());
        rpimInstallation.installationCode = "1";
        rpimSite = new RpimSite();
        rpimSite.setId(ObjectId.get().toHexString());
        rpimSite.realPropertySiteUniqueIdentifier = "1";

        stagingInstallation = new StagingInstallation();
        stagingInstallation.setId(ObjectId.get().toHexString());
        stagingInstallation.siteDodaac = "W33DME";
        stagingInstallations = new ArrayList<>();
        stagingInstallations.add(stagingInstallation);

        stagingSite = new StagingSite();
        stagingSite.setId(ObjectId.get().toHexString());
        stagingSite.siteDodaac = "W33DME";
        stagingSites = new ArrayList<>();
        stagingSites.add(stagingSite);

        facility = new Facility();
        facility.setId(ObjectId.get().toHexString());

        organization = new Organization();
        organization.setId(ObjectId.get().toHexString());
        organization.nodeIdentifier = "1";
        organization.setName("name");

        stagingFacility = new StagingFacility();
        stagingFacility.dmlssFacilitySerial = "1";
        stagingFacility.rpsuid = "1";
        stagingFacility.facilityRpuid = "1";
        stagingFacility.originalCost = "10";
        stagingFacility.plantReplacementValue = "20";
        stagingFacility.rpaUtilization = "100";
        stagingFacility.yearBuilt = DATE_STRING;
        stagingFacility.acquisitionDate = DATE_STRING;
        stagingFacility.rpaPlacedInServiceDate = DATE_STRING;
        stagingFacility.estimateUsefulQty = "1";
        stagingFacility.floorsAboveGround = "1";
        stagingFacility.floorsBelowGround = "0";
        stagingFacility.handicappedAccessible = "Y";
        stagingFacility.cipPhaseIndicator = "Y";
        stagingFacility.annualOperatingCost = "100";
        stagingFacility.recordInActiveInd = "Y";
        stagingFacility.equivalencyDate = DATE_STRING;
        stagingFacility.equivalencyReqIndicator = "Y";
        stagingFacility.statementConditionReq = "N";
        stagingFacility.statementConditionReqDate = DATE_STRING;
    }

    @After
    public void tearDown() throws Exception {

    }

    @Test
    public void buildInstallationFromStagingTest() throws ApplicationException {
        String installationCode = "1";

        rpimInstallation.installationCloseDate = RPIM_DATE_STRING;
        rpimInstallation.installationCreationDate = RPIM_DATE_STRING;
        rpimInstallation.installationVirtualIndicator = "Y";
        rpimInstallation.installationOperationalStatusCode = "1";
        rpimInstallation.installationReportingComponentCode = "1";
        when(rpimInstallationDao.findByRpuid(installationCode)).thenReturn(rpimInstallation);
        when(stagingInstallationDao.getStagingInstallationsByCode(installationCode)).thenReturn(stagingInstallations);
        when(installationDao.getInstallationByCode(installationCode)).thenReturn(installation);
        InstallationOperationalStatus os = new InstallationOperationalStatus();
        os._id = ObjectId.get();
        when(installationOperationalStatusDao.findByCode(any(String.class))).thenReturn(os);
        ReportingComponent rc = new ReportingComponent();
        rc._id = ObjectId.get();
        when(reportingComponentDao.findByCode(any(String.class))).thenReturn(rc);
        when(installationDao.update(installation)).thenReturn(installation);

        Installation newInstall = dataloadManager.createInstallationFromStagingRecord(installationCode, organization);

        verify(installationDao).update(installation);
        assertEquals(newInstall.isVirtualInstallation, true);
        assertEquals(newInstall.code, rpimInstallation.installationCode);
        assertEquals(newInstall.siteDodaac.size(), 1);
        assertNotNull(newInstall.operationalStatusRef);
        assertNotNull(newInstall.reportingComponentRef);
        assertNotNull(newInstall.closedDate);
        assertNotNull(newInstall.createdDate);
    }

    @Test
    public void buildInstallationFromStagingNoRpirInstallationTest() throws ApplicationException {
        when(rpimInstallationDao.findByRpuid(any(String.class))).thenReturn(null);

        Installation installation = dataloadManager.createInstallationFromStagingRecord("1", organization);

        assertNull(installation);
    }

    @Test
    public void buildInstallationFromStagingNotVirtualTest() throws ApplicationException {
        String installationCode = "1";

        rpimInstallation.installationCloseDate = RPIM_DATE_STRING;
        rpimInstallation.installationCreationDate = RPIM_DATE_STRING;
        rpimInstallation.installationVirtualIndicator = "N";
        when(rpimInstallationDao.findByRpuid(installationCode)).thenReturn(rpimInstallation);
        when(stagingInstallationDao.getStagingInstallationsByCode(installationCode)).thenReturn(stagingInstallations);
        when(installationDao.getInstallationByCode(installationCode)).thenReturn(installation);
        when(installationDao.update(installation)).thenReturn(installation);
        InstallationOperationalStatus status = new InstallationOperationalStatus();
        when(installationOperationalStatusDao.findByCode(ACT_STRING)).thenReturn(status);

        Installation newInstall = dataloadManager.createInstallationFromStagingRecord(installationCode, organization);

        verify(installationDao).update(installation);
        assertEquals(newInstall.isVirtualInstallation, false);
        assertEquals(newInstall.code, rpimInstallation.installationCode);
        verify(installationOperationalStatusDao).findByCode(ACT_STRING);
    }

    @Test
    public void buildInstallationFromStagingNoInstallationTest() throws ApplicationException {
        String installationCode = "1";

        rpimInstallation.installationCloseDate = RPIM_DATE_STRING;
        rpimInstallation.installationCreationDate = RPIM_DATE_STRING;
        rpimInstallation.installationVirtualIndicator = "Y";
        rpimInstallation.installationOperationalStatusCode = ERR_STRING;
        rpimInstallation.installationReportingComponentCode = ERR_STRING;

        when(installationDao.getInstallationByCode(installationCode)).thenReturn(null);
        when(rpimInstallationDao.findByRpuid(installationCode)).thenReturn(rpimInstallation);
        when(stagingInstallationDao.getStagingInstallationsByCode(installationCode)).thenReturn(stagingInstallations);
        when(installationOperationalStatusDao.findByCode(ERR_STRING)).thenReturn(null);
        InstallationOperationalStatus status = new InstallationOperationalStatus();
        when(installationOperationalStatusDao.findByCode(ACT_STRING)).thenReturn(status);

        when(reportingComponentDao.findByCode(ERR_STRING)).thenReturn(null);
        when(installationDao.insert(any(Installation.class))).thenReturn(installation);

        dataloadManager.createInstallationFromStagingRecord(installationCode, new Organization());

        verify(installationDao).getInstallationByCode(installationCode);
        verify(rpimInstallationDao).findByRpuid(installationCode);
        verify(stagingInstallationDao).getStagingInstallationsByCode(installationCode);
        verify(installationOperationalStatusDao).findByCode(ERR_STRING);
        verify(installationOperationalStatusDao).findByCode(ACT_STRING);

        verify(reportingComponentDao).findByCode(ERR_STRING);
        verify(installationDao, times(1)).insert(any(Installation.class));
    }

    @Test
    public void buildSiteFromStagingTest() throws ApplicationException {
        rpimSite.leasedSiteIndicator = "Y";
        rpimSite.sitePrimaryIndicator = "Y";
        rpimSite.siteCloseDate = RPIM_DATE_STRING;
        rpimSite.siteCreationDate = RPIM_DATE_STRING;
        rpimSite.siteReleaseDate = RPIM_DATE_STRING;
        rpimSite.epaRegionCode = "1";
        rpimSite.gsaRegionCode = "1";
        rpimSite.metroStatisticalAreaCode = "1";
        rpimSite.siteCommandClaimantCode = "1";
        rpimSite.siteOperationalStatusCode = "1";
        rpimSite.siteReportingComponentCode = "1";
        rpimSite.siteLandTotalAreaQuantity = "0";

        when(rpimSiteDao.findByRpSiteId(any(String.class))).thenReturn(rpimSite);
        when(stagingSiteDao.getStagingSitesByUid(anyString())).thenReturn(stagingSites);
        when(siteDao.getSiteByUID(any(String.class))).thenReturn(site);
        CommandClaimant cc = new CommandClaimant();
        cc._id = ObjectId.get();
        when(commandClaimantDao.findByCode(any(String.class))).thenReturn(cc);
        SiteOperationalStatus sos = new SiteOperationalStatus();
        sos._id = ObjectId.get();
        when(siteOperationalStatusDao.findByCode(any(String.class))).thenReturn(sos);
        ReportingComponent rc = new ReportingComponent();
        rc._id = ObjectId.get();
        when(reportingComponentDao.findByCode(any(String.class))).thenReturn(rc);
        EpaRegion er = new EpaRegion();
        er._id = ObjectId.get();
        when(epaRegionDao.findByCode(any(String.class))).thenReturn(er);
        GsaRegion gr = new GsaRegion();
        gr._id = ObjectId.get();
        when(gsaRegionDao.findByCode(any(String.class))).thenReturn(gr);
        MetroStatisticalArea msa = new MetroStatisticalArea();
        msa._id = ObjectId.get();
        when(metroStatisticalAreaDao.findByCode(any(String.class))).thenReturn(msa);
        when(siteDao.update(any(Site.class))).thenReturn(site);

        Site newSite = dataloadManager.createSiteFromStagingRecord(ObjectId.get().toHexString(), organization);

        verify(siteDao, times(1)).update(site);
        assertEquals(newSite.isLeased, true);
        assertEquals(newSite.isPrimary, true);
        assertEquals(newSite.rpsuid, rpimSite.realPropertySiteUniqueIdentifier);
        assertNotNull(newSite.closedDate);
        assertNotNull(newSite.createdDate);
        assertNotNull(newSite.releaseDate);
        assertNotNull(newSite.commandClaimantRef);
        assertNotNull(newSite.reportingComponentRef);
        assertNotNull(newSite.commandClaimantRef);
        assertNotNull(newSite.epaRegionRef);
        assertNotNull(newSite.gsaRegionRef);
        assertNotNull(newSite.metroStatisticalAreaRef);
        assertEquals(newSite.siteDodaac.size(), 1);
    }

    @Test
    public void buildSiteFromStagingNoRpirSiteTest() throws ApplicationException {
        when(rpimSiteDao.findByRpSiteId(any(String.class))).thenReturn(null);

        Site site = dataloadManager.createSiteFromStagingRecord("1", organization);

        assertNull(site);
    }

    @Test
    public void buildSiteFromStagingNullTest() throws ApplicationException {
        rpimSite.leasedSiteIndicator = "Y";
        rpimSite.sitePrimaryIndicator = "Y";
        rpimSite.siteCloseDate = ERR_STRING;
        rpimSite.siteCreationDate = ERR_STRING;
        rpimSite.siteReleaseDate = ERR_STRING;
        rpimSite.epaRegionCode = "";
        rpimSite.gsaRegionCode = "";
        rpimSite.metroStatisticalAreaCode = "";
        rpimSite.siteCommandClaimantCode = "";
        rpimSite.siteOperationalStatusCode = "";
        rpimSite.siteReportingComponentCode = "";

        when(rpimSiteDao.findByRpSiteId(any(String.class))).thenReturn(rpimSite);
        when(stagingSiteDao.getStagingSitesByUid(anyString())).thenReturn(stagingSites);
        when(siteDao.getSiteByUID(any(String.class))).thenReturn(site);
        when(commandClaimantDao.findByCode(any(String.class))).thenReturn(null);
        when(siteOperationalStatusDao.findByCode(any(String.class))).thenReturn(null);
        when(reportingComponentDao.findByCode(any(String.class))).thenReturn(null);
        when(epaRegionDao.findByCode(any(String.class))).thenReturn(null);
        when(gsaRegionDao.findByCode(any(String.class))).thenReturn(null);
        when(metroStatisticalAreaDao.findByCode(any(String.class))).thenReturn(null);
        when(siteDao.update(any(Site.class))).thenReturn(site);

        Site newSite = dataloadManager.createSiteFromStagingRecord("1", null);

        verify(siteDao, times(1)).update(site);
        assertEquals(newSite.isLeased, true);
        assertEquals(newSite.isPrimary, true);
        assertEquals(newSite.rpsuid, rpimSite.realPropertySiteUniqueIdentifier);
        assertNull(newSite.closedDate);
        assertNull(newSite.createdDate);
        assertNull(newSite.releaseDate);
        assertNull(newSite.commandClaimantRef);
        assertNull(newSite.reportingComponentRef);
        assertNull(newSite.commandClaimantRef);
        assertNull(newSite.epaRegionRef);
        assertNull(newSite.gsaRegionRef);
        assertNull(newSite.metroStatisticalAreaRef);
        assertNull(newSite.managedByNodeRef);
    }

    @Test
    public void buildSiteFromStagingIndicatorTest() throws ApplicationException {
        rpimSite.leasedSiteIndicator = "N";
        rpimSite.sitePrimaryIndicator = "N";
        rpimSite.siteCloseDate = RPIM_DATE_STRING;
        rpimSite.siteCreationDate = RPIM_DATE_STRING;
        rpimSite.siteReleaseDate = RPIM_DATE_STRING;

        when(rpimSiteDao.findByRpSiteId(any(String.class))).thenReturn(rpimSite);
        when(stagingSiteDao.getStagingSitesByUid(anyString())).thenReturn(stagingSites);
        when(siteDao.getSiteByUID(any(String.class))).thenReturn(site);
        when(siteDao.update(any(Site.class))).thenReturn(site);

        Site newSite = dataloadManager.createSiteFromStagingRecord("1", new Organization());

        verify(siteDao, times(1)).update(site);
        assertEquals(newSite.isLeased, false);
        assertEquals(newSite.isPrimary, false);
        assertEquals(newSite.rpsuid, rpimSite.realPropertySiteUniqueIdentifier);
    }

    @Test
    public void buildSiteFromStagingNoSiteTest() throws ApplicationException {
        rpimSite.leasedSiteIndicator = "Y";
        rpimSite.sitePrimaryIndicator = "Y";
        rpimSite.siteCloseDate = RPIM_DATE_STRING;
        rpimSite.siteCreationDate = RPIM_DATE_STRING;
        rpimSite.siteReleaseDate = RPIM_DATE_STRING;

        when(rpimSiteDao.findByRpSiteId(any(String.class))).thenReturn(rpimSite);
        when(stagingSiteDao.getStagingSitesByUid(any(String.class))).thenReturn(stagingSites);
        when(siteDao.getSiteByUID(any(String.class))).thenReturn(null);
        when(siteDao.insert(any(Site.class))).thenReturn(site);

        Site newSite = dataloadManager.createSiteFromStagingRecord("1", organization);

        verify(siteDao, times(1)).insert(any(Site.class));
    }


    @Test
    public void buildFacilityFromStagingNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();
        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.dmlssFacilitySerial = "1";
        stagingFacility.rpsuid = "1";
        stagingFacility.siteDodaac = "W33DME";
        stagingFacility.originalCost = "";
        stagingFacility.plantReplacementValue = "";
        stagingFacility.rpaUtilization = "";
        stagingFacility.yearBuilt = DATE_STRING;
        stagingFacility.acquisitionDate = DATE_STRING;
        stagingFacility.rpaPlacedInServiceDate = DATE_STRING;
        stagingFacility.estimateUsefulQty = "";
        stagingFacility.floorsAboveGround = "";
        stagingFacility.floorsBelowGround = "";
        stagingFacility.handicappedAccessible = "";
        stagingFacility.cipPhaseIndicator = "";
        stagingFacility.annualOperatingCost = "";
        stagingFacility.recordInActiveInd = "";
        stagingFacility.equivalencyDate = DATE_STRING;
        stagingFacility.equivalencyReqIndicator = "";
        stagingFacility.statementConditionReq = "";
        stagingFacility.statementConditionReqDate = ERR_STRING;

        when(stagingFacilityDao.findById(id)).thenReturn(stagingFacility);
        when(facilityDao.findBySerialAndDodaac(anyInt(), anyString())).thenReturn(null);
        when(siteDao.getSiteByUID(anyString())).thenReturn(null);
        when(lookUpDataManager.getFacilityType(any())).thenReturn(null);
        when(lookUpDataManager.getConditionCode(any())).thenReturn(null);
        when(lookUpDataManager.getCategoryCodeByService(any(), any())).thenReturn(null);
        when(lookUpDataManager.getConstructionType(any())).thenReturn(null);
        when(lookUpDataManager.getRpaTypeByCode(any())).thenReturn(null);
        when(lookUpDataManager.getRpaInterestTypeCode(any())).thenReturn(null);
        when(lookUpDataManager.getRpaOperationalStatusCode(any())).thenReturn(null);
        when(lookUpDataManager.getCommandClaimantCode(any())).thenReturn(null);
        when(lookUpDataManager.getFunctionalCapabilityCode(any())).thenReturn(null);
        when(lookUpDataManager.getHistoricStatusCode(any())).thenReturn(null);
        when(lookUpDataManager.getConstructionMaterialCode(any())).thenReturn(null);
        when(lookUpDataManager.getRpaSustainabilityCode(any())).thenReturn(null);
        when(lookUpDataManager.getAdaComplianceCode(any())).thenReturn(null);
        when(lookUpDataManager.getOrganizationCode(any())).thenReturn(null);
        when(lookUpDataManager.getMainAccountCode(any(), any())).thenReturn(null);
        when(lookUpDataManager.getRecordType(any())).thenReturn(null);
        when(facilityDao.insert(any(Facility.class))).thenReturn(facility);

        Facility newFac = dataloadManager.createFacilityFromStagingById(id);
        verify(facilityDao).findBySerialAndDodaac(anyInt(), anyString());
        verify(facilityDao).insert(any(Facility.class));
    }

    @Test(expected = ApplicationException.class)
    public void buildFacilityFromStagingErrorTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        dataloadManager.createFacilityFromStagingById(id);
    }

    //    @Test
//    public void buildFacilitiesFromSiteUidTest() throws ApplicationException {
//        String rpsuid = "1";
//        List<StagingFacility> stagingFacilities = new ArrayList<>();
//        StagingFacility s1 = new StagingFacility();
//        s1.id = "1";
//        StagingFacility s2 = new StagingFacility();
//        s2.id = "2";
//        stagingFacilities.add(s1);
//        stagingFacilities.add(s2);
//
//        doReturn(stagingFacilities).when(stagingFacilityDao).findByRpsuid("1");
//        doReturn(new Facility()).when(dataloadManager).createFacilityFromStagingById(anyString());
//
//        List<Facility> facilities = dataloadManager.buildFacilitiesFromSiteUid(rpsuid);
//        verify(dataloadManager, times(2)).createFacilityFromStagingById(anyString());
//
//        List<FacilityAllocation> allocationList = dataloadManager.createFacilityAllocationFromStagingByRpsuid(rpsuid);
//        List<FacilityConfiguration> configurationList = dataloadManager.createFacilityConfigurationFromStagingByRpsuid(rpsuid);
//        List<FacilityFunction> facilityFunctionList = dataloadManager.createFacilityFunctionFromStagingByRpsuid(rpsuid);
//        List<FacilityMeasurement> facilityMeasurementList = dataloadManager.createFacilityMeasurementFromStagingByRpsuid(rpsuid);
//        List<FacilityOccupancy> facilityOccupancyList = dataloadManager.createFacilityOccupncyFromStagingByRpsuid(rpsuid);
//        List<FacilityReview> facilityReviewList = dataloadManager.createFacilityReviewFromStagingByRpsuid(rpsuid);
//
//
//        assertEquals(facilities.size(), 2);
//    }


    @Test(expected = ApplicationException.class)
    public void buildFacilityConfigurationFromFacilityNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        dataloadManager.createFacilityConfigurationFromStagingById(id);
    }

    @Test
    public void buildFacilityConfigurationFromStagingTest() throws ApplicationException {
        String rpsuid = "1";
        List<StagingFacility> stagingFacilities = new ArrayList<>();
        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.setId(ObjectId.get().toHexString());
        stagingFacilities.add(stagingFacility);

        when(stagingFacilityDao.findByRpsuid(rpsuid)).thenReturn(stagingFacilities);
        doReturn(new ArrayList<FacilityConfiguration>()).when(dataloadManager).createFacilityConfigurationFromStagingById(anyString());

        List<FacilityConfiguration> facilityConfigurations = dataloadManager.createFacilityConfigurationFromStagingByRpsuid(rpsuid);

        verify(dataloadManager, times(1)).createFacilityConfigurationFromStagingById(anyString());
    }


    @Test(expected = ApplicationException.class)
    public void buildFacilityFunctionFromFacilityNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        dataloadManager.createFacilityFunctionFromStagingById(id);
    }

    @Test(expected = ApplicationException.class)
    public void buildFacilityReviewFromFacilityNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        dataloadManager.createFacilityReviewFromStagingById(id);
    }

    @Test
    public void buildFacilityReviewFromFromStagingTest() throws ApplicationException {
        String rpsuid = "1";
        List<StagingFacility> stagingFacilities = new ArrayList<>();
        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.setId(ObjectId.get().toHexString());
        stagingFacilities.add(stagingFacility);

        when(stagingFacilityDao.findByRpsuid(rpsuid)).thenReturn(stagingFacilities);
        doReturn(new ArrayList<FacilityReview>()).when(dataloadManager).createFacilityReviewFromStagingById(anyString());

        List<FacilityReview> facilityReviews = dataloadManager.createFacilityReviewFromStagingByRpsuid(rpsuid);

        verify(dataloadManager, times(1)).createFacilityReviewFromStagingById(anyString());
    }

    @Test(expected = ApplicationException.class)
    public void buildFacilityOccupancyFromFacilityNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        dataloadManager.createFacilityOccupancyFromStagingById(id);
    }

    @Test
    public void buildFacilityMeasurementFromFacilityTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();
        String code = "1";
        String serviceAgency = "DA";

        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.categoryCode = code;
        stagingFacility.categoryCodeServiceAgency = serviceAgency;
        stagingFacility.measurementPrimaryAreaValue = "1.0";
        stagingFacility.primaryAreaValue = "1.0";
        stagingFacility.measurementSecondAreaValue = "1.0";
        stagingFacility.measurementThirdAreaValue = "1.0";
        stagingFacility.facilityRpuid = "1";

        CategoryCode categoryCode = new CategoryCode();
        categoryCode.primaryUomCode = "SF";
        categoryCode.uom1Code = "BX";
        categoryCode.uom2Code = "BD";
        categoryCode.uom3Code = "BL";

        when(stagingFacilityDao.findById(id)).thenReturn(stagingFacility);
        when(facilityDao.findByUID(anyString())).thenReturn(facility);
        when(lookUpDataManager.getCategoryCodeByService(code, serviceAgency)).thenReturn(categoryCode);
        MeasurementType mt = new MeasurementType();
        mt._id = ObjectId.get();
        when(lookUpDataManager.getMeasurementType(anyString())).thenReturn(mt);
        doReturn(new FacilityMeasurement()).when(facilityManager).addFacilityMeasurement(any(FacilityMeasurement.class));

        List<FacilityMeasurement> facilityMeasurements = dataloadManager.createFacilityMeasurementFromStagingById(id);

        verify(facilityManager, times(4)).addFacilityMeasurement(any(FacilityMeasurement.class));
        assertEquals(facilityMeasurements.size(), 4);
    }

    @Test
    public void buildFacilityMeasurementFromFacilityZeroTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();
        String code = "1";
        String serviceAgency = "DA";

        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.categoryCode = code;
        stagingFacility.categoryCodeServiceAgency = serviceAgency;
        stagingFacility.measurementPrimaryAreaValue = "1.0";
        stagingFacility.primaryAreaValue = "0.0";
        stagingFacility.measurementSecondAreaValue = "0.0";
        stagingFacility.measurementThirdAreaValue = "0.0";
        stagingFacility.facilityRpuid = "1";

        CategoryCode categoryCode = new CategoryCode();
        categoryCode.primaryUomCode = "SF";
        categoryCode.uom1Code = "BX";
        categoryCode.uom2Code = "BD";
        categoryCode.uom3Code = "BL";

        when(stagingFacilityDao.findById(id)).thenReturn(stagingFacility);
        when(facilityDao.findByUID(anyString())).thenReturn(facility);
        when(lookUpDataManager.getCategoryCodeByService(code, serviceAgency)).thenReturn(categoryCode);
        MeasurementType mt = new MeasurementType();
        mt._id = ObjectId.get();
        when(lookUpDataManager.getMeasurementType(anyString())).thenReturn(mt);
        doReturn(new FacilityMeasurement()).when(facilityManager).addFacilityMeasurement(any(FacilityMeasurement.class));

        List<FacilityMeasurement> facilityMeasurements = dataloadManager.createFacilityMeasurementFromStagingById(id);

        verify(facilityManager, times(1)).addFacilityMeasurement(any(FacilityMeasurement.class));
        assertEquals(facilityMeasurements.size(), 1);
    }

    @Test
    public void buildFacilityMeasurementFromFacilitySameUOMTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();
        String code = "1";
        String serviceAgency = "DA";

        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.categoryCode = code;
        stagingFacility.categoryCodeServiceAgency = serviceAgency;
        stagingFacility.measurementPrimaryAreaValue = "1.0";
        stagingFacility.primaryAreaValue = "1.0";
        stagingFacility.measurementSecondAreaValue = "1.0";
        stagingFacility.measurementThirdAreaValue = "1.0";
        stagingFacility.facilityRpuid = "1";

        CategoryCode categoryCode = new CategoryCode();
        categoryCode.primaryUomCode = "SF";
        categoryCode.uom1Code = "SF";
        categoryCode.uom2Code = "SF";
        categoryCode.uom3Code = "SF";

        when(stagingFacilityDao.findById(id)).thenReturn(stagingFacility);
        doReturn(facility).when(dataloadManager).getFacilityByStagingRecord(stagingFacility);
        when(lookUpDataManager.getMeasurementType(anyString())).thenReturn(new MeasurementType());
        when(lookUpDataManager.getCategoryCodeByService(code, serviceAgency)).thenReturn(categoryCode);
        doReturn(new FacilityMeasurement()).when(facilityManager).addFacilityMeasurement(any(FacilityMeasurement.class));

        dataloadManager.createFacilityMeasurementFromStagingById(id);

        verify(stagingFacilityDao).findById(id);
        verify(dataloadManager).getFacilityByStagingRecord(stagingFacility);
        verify(lookUpDataManager, times(2)).getMeasurementType(anyString());
        verify(lookUpDataManager).getCategoryCodeByService(code, serviceAgency);
        verify(facilityManager).addFacilityMeasurement(any(FacilityMeasurement.class));
        verify(facilityManager, times(1)).addFacilityMeasurement(any(FacilityMeasurement.class));
    }

    @Test
    public void buildFacilityMeasurementFromFacilityEmptyTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();
        String code = "1";
        String serviceAgency = "DA";

        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.categoryCode = code;
        stagingFacility.categoryCodeServiceAgency = serviceAgency;
        stagingFacility.measurementPrimaryAreaValue = "1.0";
        stagingFacility.primaryAreaValue = "";
        stagingFacility.measurementSecondAreaValue = "";
        stagingFacility.measurementThirdAreaValue = "";
        stagingFacility.facilityRpuid = "1";

        CategoryCode categoryCode = new CategoryCode();
        categoryCode.primaryUomCode = "SF";
        categoryCode.uom1Code = "";
        categoryCode.uom2Code = "";
        categoryCode.uom3Code = "";

        when(stagingFacilityDao.findById(id)).thenReturn(stagingFacility);
        doReturn(facility).when(dataloadManager).getFacilityByStagingRecord(stagingFacility);
        when(lookUpDataManager.getMeasurementType(anyString())).thenReturn(new MeasurementType());
        when(lookUpDataManager.getCategoryCodeByService(code, serviceAgency)).thenReturn(categoryCode);

        dataloadManager.createFacilityMeasurementFromStagingById(id);

        verify(stagingFacilityDao).findById(id);
        verify(dataloadManager).getFacilityByStagingRecord(stagingFacility);
        verify(lookUpDataManager, times(2)).getMeasurementType(anyString());
        verify(lookUpDataManager).getCategoryCodeByService(code, serviceAgency);
        verify(facilityManager, times(1)).addFacilityMeasurement(any(FacilityMeasurement.class));
    }

    @Test
    public void buildFacilityMeasurementFromFacilityNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();
        String code = "1";
        String serviceAgency = "DA";

        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.categoryCode = code;
        stagingFacility.categoryCodeServiceAgency = serviceAgency;
        stagingFacility.measurementPrimaryAreaValue = "1.0";
        stagingFacility.facilityRpuid = "1";

        CategoryCode categoryCode = new CategoryCode();
        categoryCode.primaryUomCode = "SF";
        categoryCode.uom1Code = "BX";
        categoryCode.uom2Code = "BD";
        categoryCode.uom3Code = "BL";

        when(stagingFacilityDao.findById(id)).thenReturn(stagingFacility);
        when(facilityDao.findByUID(anyString())).thenReturn(facility);
        when(lookUpDataManager.getCategoryCodeByService(code, serviceAgency)).thenReturn(categoryCode);
        MeasurementType mt = new MeasurementType();
        mt._id = ObjectId.get();
        when(lookUpDataManager.getMeasurementType(anyString())).thenReturn(mt);

        List<FacilityMeasurement> facilityMeasurements = dataloadManager.createFacilityMeasurementFromStagingById(id);

        verify(facilityManager, times(1)).addFacilityMeasurement(any(FacilityMeasurement.class));
        assertEquals(facilityMeasurements.size(), 1);
    }

    @Test(expected = ApplicationException.class)
    public void buildFacilityMeasurementFromFacilityErrorTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        List<FacilityMeasurement> facilityMeasurements = dataloadManager.createFacilityMeasurementFromStagingById(id);
    }

    @Test
    public void buildFacilityMeasurementFromStagingTest() throws ApplicationException {
        String rpsuid = "1";
        List<StagingFacility> stagingFacilities = new ArrayList<>();
        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.setId(ObjectId.get().toHexString());
        stagingFacilities.add(stagingFacility);

        when(stagingFacilityDao.findByRpsuid(rpsuid)).thenReturn(stagingFacilities);
        doReturn(new ArrayList<FacilityMeasurement>()).when(dataloadManager).createFacilityMeasurementFromStagingById(anyString());

        List<FacilityMeasurement> facilityMeasurements = dataloadManager.createFacilityMeasurementFromStagingByRpsuid(rpsuid);

        verify(dataloadManager, times(1)).createFacilityMeasurementFromStagingById(anyString());
    }

    @Test(expected = ApplicationException.class)
    public void buildFacilityPermitFromFacilityNullTest() throws ApplicationException {
        String id = ObjectId.get().toHexString();

        when(stagingFacilityDao.findById(id)).thenReturn(null);

        dataloadManager.createFacilityPermitFromStagingById(id);
    }

    @Test
    public void buildFacilityPermitFromFromStagingTest() throws ApplicationException {
        String rpsuid = "1";
        List<StagingFacility> stagingFacilities = new ArrayList<>();
        StagingFacility stagingFacility = new StagingFacility();
        stagingFacility.setId(ObjectId.get().toHexString());
        stagingFacilities.add(stagingFacility);

        when(stagingFacilityDao.findByRpsuid(rpsuid)).thenReturn(stagingFacilities);
        doReturn(new ArrayList<FacilityPermit>()).when(dataloadManager).createFacilityPermitFromStagingById(anyString());

        List<FacilityPermit> facilityPermits = dataloadManager.createFacilityPermitFromStagingByRpsuid(rpsuid);

        verify(dataloadManager, times(1)).createFacilityPermitFromStagingById(anyString());
    }

    @Test
    public void addFacilityAttachmentFromStagingTest1() {
        // Test case where StagingFacilityAttachment DOES include a FileManager
        String facilitySerial = "99";
        String siteDodaac = "ZZZ";
        String stagingFileSerial = "YYY";
        String stagingFileId = "60902260dfbf4e0a16309227";

        StagingFacilityAttachment stagingAttachment = new StagingFacilityAttachment();
        stagingAttachment.dmlssFacilitySerial = facilitySerial;
        stagingAttachment.siteDodaac = siteDodaac;
        stagingAttachment.fileManager = new FileManager();
        stagingAttachment.fileManager.setId(stagingFileId);
        stagingAttachment.fileSerial = stagingFileSerial;

        Facility testFacility = new Facility();
        testFacility.setId("6090234a9de18b32a277be78");

        Attachment dummyAttachmentForSave = new Attachment();

        when(facilityDao.findBySerialAndDodaac(anyString(), anyString())).thenReturn(testFacility);
        when(facilityManager.saveAttachment(anyString(), any(Attachment.class))).thenReturn(dummyAttachmentForSave);

        Attachment attachment = dataloadManager.addFacilityAttachmentFromStaging(stagingAttachment);

        assertNotNull(attachment.fileRef);
        assertNotNull(attachment.fileRef.id);
        assertNotNull(attachment.fileRef.fileId);
        assertEquals(stagingFileId, attachment.fileRef.id);
        assertEquals(
                attachment.fileRef.id,
                attachment.fileRef.fileId);
    }

    @Test
    public void addFacilityAttachmentFromStagingTest2() {
        // Test case where StagingFacilityAttachment DOES NOT include a FileManager and does NOT include fileSize
        String facilitySerial = "99";
        String siteDodaac = "ZZZ";
        String stagingFileSerial = "YYY";

        StagingFacilityAttachment stagingAttachment = new StagingFacilityAttachment();
        stagingAttachment.dmlssFacilitySerial = facilitySerial;
        stagingAttachment.siteDodaac = siteDodaac;
        stagingAttachment.fileSerial = stagingFileSerial;

        Facility testFacility = new Facility();
        testFacility.setId("6090234a9de18b32a277be78");

        Attachment dummyAttachmentForSave = new Attachment();

        when(facilityDao.findBySerialAndDodaac(anyString(), anyString())).thenReturn(testFacility);
        when(facilityManager.saveAttachment(anyString(), any(Attachment.class))).thenReturn(dummyAttachmentForSave);

        Attachment attachment = dataloadManager.addFacilityAttachmentFromStaging(stagingAttachment);

        assertNotNull(attachment.fileRef);
        assertNotNull(attachment.fileRef.id);
        assertNotNull(attachment.fileRef.fileId);
        assertEquals(stagingFileSerial, attachment.fileRef.id);
        assertEquals(
                attachment.fileRef.id,
                attachment.fileRef.fileId);
    }

    @Test
    public void addFacilityAttachmentFromStagingTest3() {
        // Test case where StagingFacilityAttachment DOES NOT include a FileManager and DOES include fileSize
        String facilitySerial = "99";
        String siteDodaac = "ZZZ";
        String stagingFileSerial = "YYY";
        String stagingFileSize = "50";
        Long stagingFileSizeLong = Long.parseLong(stagingFileSize);

        StagingFacilityAttachment stagingAttachment = new StagingFacilityAttachment();
        stagingAttachment.dmlssFacilitySerial = facilitySerial;
        stagingAttachment.siteDodaac = siteDodaac;
        stagingAttachment.fileSerial = stagingFileSerial;
        stagingAttachment.fileSize = stagingFileSize;

        Facility testFacility = new Facility();
        testFacility.setId("6090234a9de18b32a277be78");

        Attachment dummyAttachmentForSave = new Attachment();

        when(facilityDao.findBySerialAndDodaac(anyString(), anyString())).thenReturn(testFacility);
        when(facilityManager.saveAttachment(anyString(), any(Attachment.class))).thenReturn(dummyAttachmentForSave);

        Attachment attachment = dataloadManager.addFacilityAttachmentFromStaging(stagingAttachment);

        assertNotNull(attachment.fileRef);
        assertNotNull(attachment.fileRef.id);
        assertNotNull(attachment.fileRef.fileId);
        assertEquals(stagingFileSerial, attachment.fileRef.id);
        assertEquals(
                attachment.fileRef.id,
                attachment.fileRef.fileId);
        assertEquals(stagingFileSizeLong, attachment.fileRef.fileSize);
    }


}
