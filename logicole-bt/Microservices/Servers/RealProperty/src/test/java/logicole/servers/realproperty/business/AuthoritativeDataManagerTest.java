package logicole.servers.realproperty.business;


import logicole.common.datamodels.realproperty.rpim.*;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.realproperty.dao.lookupdata.facility.RpimAssetReviewTypeDao;
import logicole.servers.realproperty.dao.rpim.*;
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

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class AuthoritativeDataManagerTest {
    @Spy
    @InjectMocks
    protected AuthoritativeDataManager dataManager;
    @Mock
    protected RpimAsset rpimAsset;
    @Mock
    protected RpimAssetDao rpimAssetDao;
    @Mock
    protected RpimInstallation rpimInstallation;
    @Mock
    protected RpimInstallationDao rpimInstallationDao;
    @Mock
    protected RpimSite rpimSite;
    @Mock
    protected RpimSiteDao rpimSiteDao;
    @Mock
    protected RpimAcquisition rpimAcquisition;
    @Mock
    protected RpimAcquisitionDao rpimAcquisitionDao;
    @Mock
    protected RpimAllocation rpimAllocation;
    @Mock
    protected RpimAllocationDao rpimAllocationDao;
    @Mock
    protected RpimAssetReview rpimAssetReview;
    @Mock
    protected RpimAssetReviewDao rpimAssetReviewDao;
    @Mock
    protected RpimConfiguration rpimConfiguration;
    @Mock
    protected RpimConfigurationDao rpimConfigurationDao;
    @Mock
    protected RpimFacility rpimFacility;
    @Mock
    protected RpimFacilityDao rpimFacilityDao;

    // RPIM data

    @Mock
    protected RpimCommandClaimant rpimCommandClaimant;
    @Mock
    protected RpimCommandClaimantDao rpimCommandClaimantDao;
    @Mock
    protected RpimEpaRegion rpimEpaRegion;
    @Mock
    protected RpimEpaRegionDao rpimEpaRegionDao;
    @Mock
    protected RpimGsaRegion rpimGsaRegion;
    @Mock
    protected RpimGsaRegionDao rpimGsaRegionDao;
    @Mock
    protected RpimInstallationOperationalStatus rpimInstallationOperationalStatus;
    @Mock
    protected RpimInstallationOperationalStatusDao rpimInstallationOperationalStatusDao;
    @Mock
    protected RpimMetroStatisticalArea rpimMetroStatisticalArea;
    @Mock
    protected RpimMetroStatisticalAreaDao rpimMetroStatisticalAreaDao;
    @Mock
    protected RpimReportingComponent rpimReportingComponent;
    @Mock
    protected RpimReportingComponentDao rpimReportingComponentDao;
    @Mock
    protected RpimSiteOperationalStatus rpimSiteOperationalStatus;
    @Mock
    protected RpimSiteOperationalStatusDao rpimSiteOperationalStatusDao;
    @Mock
    protected RpimUnitOfMeasureCode rpimUnitOfMeasureCode;
    @Mock
    protected RpimUnitOfMeasureCodeDao rpimUnitOfMeasureCodeDao;
    @Mock
    protected RpimOrganizationCodeDao rpimOrganizationCodeDao;
    @Mock
    protected RpimOrganizationCode rpimOrganizationCode;
    @Mock
    private RpimAssetReviewTypeDao rpimAssetReviewTypeDao;

    private List<RpimCommandClaimant> commandClaimantList = new ArrayList<>();
    private List<RpimEpaRegion> epaRegionList = new ArrayList<>();
    private List<RpimGsaRegion> gsaRegionList = new ArrayList<>();
    private List<RpimInstallationOperationalStatus> installationOperationalStatusList = new ArrayList<>();
    private List<RpimMetroStatisticalArea> metroAreaList = new ArrayList<>();
    private List<RpimReportingComponent> reportingList = new ArrayList<>();
    private List<RpimSiteOperationalStatus> siteOperationalStatusList = new ArrayList<>();
    private List<RpimUnitOfMeasureCode> unitOfMeasureCodeList = new ArrayList<>();
    private List<RpimOrganizationCode> rpimOrganizationCodeList = new ArrayList<>();

    private String objectId = ObjectId.get().toHexString();
    private static final String RPUID = "1";
    private String objectCode = "ABCD";
    private String objectDescription = "description";
    private String commandService = "Air Force";
    private String commandreportingComponentCode = "AF";
    private String operationalTitle = "title";
    private String operationalDefinition = "definition";
    private String measureDescription = "description";
    private String metroStatisticalArea = "area";
    private String metroCity = "city";
    private String metroStateCode = "state";
    private String metroPlaceCode = "place";
    private String objectCodeDefinition = "DoD";
    private String objectTitle = "title";
    private String objectDefinition = "definition";
    public Integer supportPercentage = 50;

    // RPIM Facility Lookup Tables

    @Mock
    private RpimAdaComplianceDao rpimAdaComplianceDao;
    @Mock
    private RpimAddressStreetPostDirectionDao rpimAddressStreetPostDirectionDao;
    @Mock
    private RpimAddressStreetTypeDao rpimAddressStreetTypeDao;
    @Mock
    private RpimConstructionMaterialDao rpimConstructionMaterialDao;
    @Mock
    private RpimFunctionalCapabilityDao rpimFunctionalCapabilityDao;
    @Mock
    private RpimHistoricStatusDao rpimHistoricStatusDao;
    @Mock
    private RpimReimbursableAgreementSupportDao rpimReimbursableAgreementSupportDao;
    @Mock
    private RpimRpaInterestTypeDao rpimRpaInterestTypeDao;
    @Mock
    private RpimRpaOperationalStatusDao rpimRpaOperationalStatusDao;
    @Mock
    private RpimRpaSustainabilityDao rpimRpaSustainabilityDao;
    @Mock
    private RpimRpaTypeDao rpimRpaTypeDao;

    @Mock
    private RpimAdaCompliance rpimAdaCompliance;
    @Mock
    private RpimAddressStreetPostDirection rpimAddressStreetPostDirection;
    @Mock
    private RpimAddressStreetType rpimAddressStreetType;
    @Mock
    private RpimConstructionMaterial rpimConstructionMaterial;
    @Mock
    private RpimFunctionalCapability rpimFunctionalCapability;
    @Mock
    private RpimHistoricStatus rpimHistoricStatus;
    @Mock
    private RpimReimbursableAgreementSupport rpimReimbursableAgreementSupport;
    @Mock
    private RpimRpaInterestType rpimRpaInterestType;
    @Mock
    private RpimRpaOperationalStatus rpimRpaOperationalStatus;
    @Mock
    private RpimRpaSustainability rpimRpaSustainability;
    @Mock
    private RpimRpaType rpimRpaType;

    private List<RpimAllocation> rpimAllocationList = new ArrayList<>();
    private List<RpimAssetReview> rpimAssetReviewList = new ArrayList<>();
    private List<RpimConfiguration> rpimConfigurationList = new ArrayList<>();
    private List<RpimAdaCompliance> rpimAdaComplianceList = new ArrayList<>();
    private List<RpimAddressStreetPostDirection> rpimAddressStreetPostDirectionList = new ArrayList<>();
    private List<RpimAddressStreetType> rpimAddressStreetTypeList = new ArrayList<>();
    private List<RpimConstructionMaterial> rpimConstructionMaterialList = new ArrayList<>();
    private List<RpimFunctionalCapability> rpimFunctionalCapabilityList = new ArrayList<>();
    private List<RpimHistoricStatus> rpimHistoricStatusList = new ArrayList<>();
    private List<RpimReimbursableAgreementSupport> rpimReimbursableAgreementSupportList = new ArrayList<>();
    private List<RpimRpaInterestType> rpimRpaInterestTypeList = new ArrayList<>();
    private List<RpimRpaOperationalStatus> rpimRpaOperationalStatusList = new ArrayList<>();
    private List<RpimRpaSustainability> rpimRpaSustainabilityList = new ArrayList<>();
    private List<RpimRpaType> rpimRpaTypeList = new ArrayList<>();

    @Before
    public void setUp() throws Exception {
        rpimInstallation = new RpimInstallation();
        rpimSite = new RpimSite();
        rpimAsset = new RpimAsset();
        rpimAcquisition = new RpimAcquisition();

        rpimAllocation = new RpimAllocation();
        rpimAllocation.realPropertyUniqueIdentifier = RPUID;
        rpimAllocationList.add(rpimAllocation);

        rpimConfiguration = new RpimConfiguration();
        rpimConfiguration.realPropertyUniqueIdentifier = RPUID;
        rpimConfigurationList.add(rpimConfiguration);

        rpimFacility = new RpimFacility();

        rpimAssetReview = new RpimAssetReview();
        rpimAssetReview.realPropertyUniqueIdentifier = RPUID;
        rpimAssetReviewList.add(rpimAssetReview);

        rpimCommandClaimant = new RpimCommandClaimant();
        rpimCommandClaimant.setId(objectId);
        rpimCommandClaimant.code = objectCode;
        rpimCommandClaimant.description = objectDescription;
        rpimCommandClaimant.service = commandService;
        rpimCommandClaimant.reportingComponentCode = commandreportingComponentCode;
        this.commandClaimantList.add(rpimCommandClaimant);
        rpimEpaRegion = new RpimEpaRegion();
        rpimEpaRegion.setId(objectId);
        rpimEpaRegion.code = objectCode;
        rpimEpaRegion.description = objectDescription;
        this.epaRegionList.add(rpimEpaRegion);
        rpimGsaRegion = new RpimGsaRegion();
        rpimGsaRegion.setId(objectId);
        rpimGsaRegion.code = objectCode;
        rpimGsaRegion.description = objectDescription;
        this.gsaRegionList.add(rpimGsaRegion);
        rpimInstallationOperationalStatus = new RpimInstallationOperationalStatus();
        rpimInstallationOperationalStatus.setId(objectId);
        rpimInstallationOperationalStatus.code = objectCode;
        rpimInstallationOperationalStatus.description = operationalDefinition;
        this.installationOperationalStatusList.add(rpimInstallationOperationalStatus);
        rpimMetroStatisticalArea = new RpimMetroStatisticalArea();
        rpimMetroStatisticalArea.setId(objectId);
        rpimMetroStatisticalArea.code = objectCode;
        rpimMetroStatisticalArea.description = objectDescription;
        rpimMetroStatisticalArea.statisticalArea = metroStatisticalArea;
        rpimMetroStatisticalArea.principalCityName = metroCity;
        rpimMetroStatisticalArea.fipsPlaceCode = metroPlaceCode;
        rpimMetroStatisticalArea.fipsStateCode = metroStateCode;
        this.metroAreaList.add(rpimMetroStatisticalArea);

        rpimReportingComponent = new RpimReportingComponent();
        rpimReportingComponent.setId(objectId);
        rpimReportingComponent.code = objectCode;
        rpimReportingComponent.description = objectDescription;
        this.reportingList.add(rpimReportingComponent);

        rpimSiteOperationalStatus = new RpimSiteOperationalStatus();
        rpimSiteOperationalStatus.setId(objectId);
        rpimSiteOperationalStatus.code = objectCode;
        rpimSiteOperationalStatus.title = operationalTitle;
        rpimSiteOperationalStatus.definition = operationalDefinition;
        this.siteOperationalStatusList.add(rpimSiteOperationalStatus);

        rpimUnitOfMeasureCode = new RpimUnitOfMeasureCode();
        rpimUnitOfMeasureCode.setId(objectId);
        rpimUnitOfMeasureCode.code = objectCode;
        rpimUnitOfMeasureCode.description = measureDescription;
        this.unitOfMeasureCodeList.add(rpimUnitOfMeasureCode);

        rpimOrganizationCode = new RpimOrganizationCode();
        rpimOrganizationCode.setId(objectId);
        rpimOrganizationCode.code = objectCode;
        rpimOrganizationCode.codeTitle = objectDescription;
        rpimOrganizationCode.codeDefinition = objectCodeDefinition;
        this.rpimOrganizationCodeList.add(rpimOrganizationCode);

        // RPIM Facility Lookup Tables

        rpimAdaCompliance = new RpimAdaCompliance();
        rpimAdaCompliance.setId(objectId);
        rpimAdaCompliance.code = objectCode;
        rpimAdaCompliance.description = objectDescription;
        this.rpimAdaComplianceList.add(rpimAdaCompliance);

        rpimAddressStreetPostDirection = new RpimAddressStreetPostDirection();
        rpimAddressStreetPostDirection.setId(objectId);
        rpimAddressStreetPostDirection.code = objectCode;
        rpimAddressStreetPostDirection.title = operationalTitle;
        this.rpimAddressStreetPostDirectionList.add(rpimAddressStreetPostDirection);

        rpimAddressStreetType = new RpimAddressStreetType();
        rpimAddressStreetType.setId(objectId);
        rpimAddressStreetType.code = objectCode;
        rpimAddressStreetType.title = operationalTitle;
        this.rpimAddressStreetTypeList.add(rpimAddressStreetType);

        rpimConstructionMaterial = new RpimConstructionMaterial();
        rpimConstructionMaterial.setId(objectId);
        rpimConstructionMaterial.code = objectCode;
        rpimConstructionMaterial.title = operationalTitle;
        rpimConstructionMaterial.description = objectDescription;
        this.rpimConstructionMaterialList.add(rpimConstructionMaterial);

        rpimFunctionalCapability = new RpimFunctionalCapability();
        rpimFunctionalCapability.setId(objectId);
        rpimFunctionalCapability.code = objectCode;
        rpimFunctionalCapability.definition = objectDefinition;
        this.rpimFunctionalCapabilityList.add(rpimFunctionalCapability);

        rpimHistoricStatus = new RpimHistoricStatus();
        rpimHistoricStatus.setId(objectId);
        rpimHistoricStatus.code = objectCode;
        rpimHistoricStatus.title = operationalTitle;
        rpimHistoricStatus.definition = objectDefinition;
        this.rpimHistoricStatusList.add(rpimHistoricStatus);

        rpimReimbursableAgreementSupport = new RpimReimbursableAgreementSupport();
        rpimReimbursableAgreementSupport.setId(objectId);
        rpimReimbursableAgreementSupport.code = objectCode;
        rpimReimbursableAgreementSupport.description = objectDescription;
        rpimReimbursableAgreementSupport.supportPercentage = supportPercentage.toString();
        this.rpimReimbursableAgreementSupportList.add(rpimReimbursableAgreementSupport);

        rpimRpaInterestType = new RpimRpaInterestType();
        rpimRpaInterestType.setId(objectId);
        rpimRpaInterestType.code = objectCode;
        rpimRpaInterestType.title = operationalTitle;
        rpimRpaInterestType.definition = objectDefinition;
        this.rpimRpaInterestTypeList.add(rpimRpaInterestType);

        rpimRpaOperationalStatus = new RpimRpaOperationalStatus();
        rpimRpaOperationalStatus.setId(objectId);
        rpimRpaOperationalStatus.code = objectCode;
        rpimRpaOperationalStatus.title = operationalTitle;
        rpimRpaOperationalStatus.definition = objectDefinition;
        this.rpimRpaOperationalStatusList.add(rpimRpaOperationalStatus);

        rpimRpaSustainability = new RpimRpaSustainability();
        rpimRpaSustainability.setId(objectId);
        rpimRpaSustainability.code = objectCode;
        rpimRpaSustainability.title = operationalTitle;
        rpimRpaSustainability.definition = objectDefinition;
        this.rpimRpaSustainabilityList.add(rpimRpaSustainability);

        rpimRpaType = new RpimRpaType();
        rpimRpaType.setId(objectId);
        rpimRpaType.code = objectCode;
        rpimRpaType.title = operationalTitle;
        this.rpimRpaTypeList.add(rpimRpaType);
    }

    @After
    public void tearDown() throws Exception {
        // Perform any needed tearDown
    }

    @Test
    public void getRpirAsset() throws ApplicationException {
        String rpuid = "1";
        doReturn(rpimAsset).when(rpimAssetDao).findByRpuid(any(String.class));
        dataManager.getRpimAsset(rpuid);
    }

    @Test
    public void getRpirInstallation() throws ApplicationException {
        String installationCode = "1";
        doReturn(rpimInstallation).when(rpimInstallationDao).findByRpuid(any(String.class));
        dataManager.getRpimInstallation(installationCode);
    }

    @Test
    public void getRpirSite() throws ApplicationException {
        String siteUid = "1";
        doReturn(rpimSite).when(rpimSiteDao).findByRpSiteId(any(String.class));
        dataManager.getRpimSite(siteUid);
    }

    @Test
    public void getRpirAcquisition() {
        String realPropertyUniqueIdentifier = "1";
        doReturn(rpimAcquisition).when(rpimAcquisitionDao).findByRpuid(any(String.class));
        dataManager.getRpimAcquisition(realPropertyUniqueIdentifier);
    }

    @Test
    public void getRpirAllocation() {
        when(rpimAllocationDao.findByRpuid(RPUID)).thenReturn(rpimAllocationList);
        List<RpimAllocation> allocList = dataManager.getRpimAllocation(RPUID);
        verify(rpimAllocationDao).findByRpuid(RPUID);
    }

    @Test
    public void getRpirAssetReviewTest() {
        when(rpimAssetReviewDao.findByRpuId(RPUID)).thenReturn(rpimAssetReviewList);
        List<RpimAssetReview> reviews = dataManager.getRpimAssetReview(RPUID);
        verify(rpimAssetReviewDao).findByRpuId(RPUID);
    }

    @Test
    public void getRpirConfiguration() {
        when(rpimConfigurationDao.findByRpuid(RPUID)).thenReturn(rpimConfigurationList);
        List<RpimConfiguration> configs = dataManager.getRpimConfiguration(RPUID);
        verify(rpimConfigurationDao).findByRpuid(RPUID);
    }

    @Test
    public void getRpirFacility() {
        String realPropertyUniqueIdentifier = "1";
        doReturn(rpimFacility).when(rpimFacilityDao).findByRpuid(any(String.class));
        dataManager.getRpimFacility(realPropertyUniqueIdentifier);
    }

    @Test
    public void testRpimCommandClaimantCodes() {
        when(rpimCommandClaimantDao.findAll()).thenReturn(commandClaimantList);
        dataManager.getRpimCommandClaimantCodes();

        assertEquals(1, commandClaimantList.size());
        assertEquals(objectId, commandClaimantList.get(0).getId());
        assertEquals(objectCode, commandClaimantList.get(0).code);
        assertEquals(objectDescription, commandClaimantList.get(0).description);
        assertEquals(commandService, commandClaimantList.get(0).service);
        assertEquals(commandreportingComponentCode, commandClaimantList.get(0).reportingComponentCode);
    }

    @Test
    public void testRpimEPARegionCodes() {
        when(rpimEpaRegionDao.findAll()).thenReturn(epaRegionList);
        dataManager.getRpimEpaRegionCodes();

        assertEquals(1, epaRegionList.size());
        assertEquals(objectId, epaRegionList.get(0).getId());
        assertEquals(objectCode, epaRegionList.get(0).code);
        assertEquals(objectDescription, epaRegionList.get(0).description);
    }

    @Test
    public void testRpimGSARegionCodes() {
        when(rpimGsaRegionDao.findAll()).thenReturn(gsaRegionList);
        dataManager.getRpimGsaRegionCodes();

        assertEquals(1, gsaRegionList.size());
        assertEquals(objectId, gsaRegionList.get(0).getId());
        assertEquals(objectCode, gsaRegionList.get(0).code);
        assertEquals(objectDescription, gsaRegionList.get(0).description);
    }

    @Test
    public void testRpimInstallationOperationalStatus() {
        when(rpimInstallationOperationalStatusDao.findAll()).thenReturn(installationOperationalStatusList);
        dataManager.getRpimInstallationOperationalStatusCodes();

        assertEquals(1, installationOperationalStatusList.size());
        assertEquals(objectId, installationOperationalStatusList.get(0).getId());
        assertEquals(objectCode, installationOperationalStatusList.get(0).code);
        assertEquals(operationalDefinition, installationOperationalStatusList.get(0).description);
    }

    @Test
    public void testRpimMetroStatisticalArea() {
        when(rpimMetroStatisticalAreaDao.findAll()).thenReturn(metroAreaList);
        dataManager.getRpimMetroStatisticalAreas();

        assertEquals(1, metroAreaList.size());
        assertEquals(objectId, metroAreaList.get(0).getId());
        assertEquals(objectCode, metroAreaList.get(0).code);
        assertEquals(objectDescription, metroAreaList.get(0).description);
        assertEquals(metroStatisticalArea, metroAreaList.get(0).statisticalArea);
        assertEquals(metroCity, metroAreaList.get(0).principalCityName);
        assertEquals(metroPlaceCode, metroAreaList.get(0).fipsPlaceCode);
        assertEquals(metroStateCode, metroAreaList.get(0).fipsStateCode);
    }

    @Test
    public void testRpimReportingComponent() {
        when(rpimReportingComponentDao.findAll()).thenReturn(reportingList);
        dataManager.getRpimReportingComponents();

        assertEquals(1, reportingList.size());
        assertEquals(objectId, reportingList.get(0).getId());
        assertEquals(objectCode, reportingList.get(0).code);
        assertEquals(objectDescription, reportingList.get(0).description);
    }

    @Test
    public void testRpimSiteOperationalStatus() {
        when(rpimSiteOperationalStatusDao.findAll()).thenReturn(siteOperationalStatusList);
        dataManager.getRpimSiteOperationalStatusCodes();

        assertEquals(1, siteOperationalStatusList.size());
        assertEquals(objectId, siteOperationalStatusList.get(0).getId());
        assertEquals(objectCode, siteOperationalStatusList.get(0).code);
        assertEquals(operationalTitle, siteOperationalStatusList.get(0).title);
        assertEquals(operationalDefinition, siteOperationalStatusList.get(0).definition);
    }

    @Test
    public void testRpimUnitOfMeasureCodes() {
        when(rpimUnitOfMeasureCodeDao.findAll()).thenReturn(unitOfMeasureCodeList);
        dataManager.getRpimUnitOfMeasureCodes();

        assertEquals(1, unitOfMeasureCodeList.size());
        assertEquals(objectId, unitOfMeasureCodeList.get(0).getId());
        assertEquals(objectCode, unitOfMeasureCodeList.get(0).code);
        assertEquals(measureDescription, unitOfMeasureCodeList.get(0).description);
    }

    // RPIM Facility Lookup Tables

    @Test
    public void testRpimAdaCompliance() {
        when(rpimAdaComplianceDao.findAll()).thenReturn(rpimAdaComplianceList);
        dataManager.getRpimAdaComplianceCodes();

        assertEquals(1, rpimAdaComplianceList.size());
        assertEquals(objectId, rpimAdaComplianceList.get(0).getId());
        assertEquals(objectCode, rpimAdaComplianceList.get(0).code);
        assertEquals(objectDescription, rpimAdaComplianceList.get(0).description);
    }

    @Test
    public void testRpimAddressStreetPostDirection() {
        when(rpimAddressStreetPostDirectionDao.findAll()).thenReturn(rpimAddressStreetPostDirectionList);
        dataManager.getRpimAddressStreetPostDirectionCodes();

        assertEquals(1, rpimAddressStreetPostDirectionList.size());
        assertEquals(objectId, rpimAddressStreetPostDirectionList.get(0).getId());
        assertEquals(objectCode, rpimAddressStreetPostDirectionList.get(0).code);
        assertEquals(objectTitle, rpimAddressStreetPostDirectionList.get(0).title);
    }

    @Test
    public void testRpimAddressStreetType() {
        when(rpimAddressStreetTypeDao.findAll()).thenReturn(rpimAddressStreetTypeList);
        dataManager.getRpimAddressStreetTypeCodes();

        assertEquals(1, rpimAddressStreetTypeList.size());
        assertEquals(objectId, rpimAddressStreetTypeList.get(0).getId());
        assertEquals(objectCode, rpimAddressStreetTypeList.get(0).code);
        assertEquals(objectTitle, rpimAddressStreetTypeList.get(0).title);
    }

    @Test
    public void testRpimConstructionMaterial() {
        when(rpimConstructionMaterialDao.findAll()).thenReturn(rpimConstructionMaterialList);
        dataManager.getRpimConstructionMaterialCodes();

        assertEquals(1, rpimConstructionMaterialList.size());
        assertEquals(objectId, rpimConstructionMaterialList.get(0).getId());
        assertEquals(objectCode, rpimConstructionMaterialList.get(0).code);
        assertEquals(objectTitle, rpimConstructionMaterialList.get(0).title);
        assertEquals(objectDescription, rpimConstructionMaterialList.get(0).description);
    }

    @Test
    public void testRpimFunctionalCapability() {
        when(rpimFunctionalCapabilityDao.findAll()).thenReturn(rpimFunctionalCapabilityList);
        dataManager.getRpimFunctionalCapabilityCodes();

        assertEquals(1, rpimFunctionalCapabilityList.size());
        assertEquals(objectId, rpimFunctionalCapabilityList.get(0).getId());
        assertEquals(objectCode, rpimFunctionalCapabilityList.get(0).code);
        assertEquals(objectDefinition, rpimFunctionalCapabilityList.get(0).definition);
    }

    @Test
    public void testRpimHistoricStatus() {
        when(rpimHistoricStatusDao.findAll()).thenReturn(rpimHistoricStatusList);
        dataManager.getRpimHistoricStatusCodes();

        assertEquals(1, rpimHistoricStatusList.size());
        assertEquals(objectId, rpimHistoricStatusList.get(0).getId());
        assertEquals(objectCode, rpimHistoricStatusList.get(0).code);
        assertEquals(objectTitle, rpimHistoricStatusList.get(0).title);
        assertEquals(objectDefinition, rpimHistoricStatusList.get(0).definition);
    }

    @Test
    public void testRpimReimbursableAgreementSupport() {
        when(rpimReimbursableAgreementSupportDao.findAll()).thenReturn(rpimReimbursableAgreementSupportList);
        dataManager.getRpimReimbursableAgreementSupportCodes();

        assertEquals(1, rpimReimbursableAgreementSupportList.size());
        assertEquals(objectId, rpimReimbursableAgreementSupportList.get(0).getId());
        assertEquals(objectCode, rpimReimbursableAgreementSupportList.get(0).code);
        assertEquals(objectDescription, rpimReimbursableAgreementSupportList.get(0).description);
    }

    @Test
    public void testRpimRpaInterestType() {
        when(rpimRpaInterestTypeDao.findAll()).thenReturn(rpimRpaInterestTypeList);
        dataManager.getRpimRpaInterestTypeCodes();

        assertEquals(1, rpimRpaInterestTypeList.size());
        assertEquals(objectId, rpimRpaInterestTypeList.get(0).getId());
        assertEquals(objectCode, rpimRpaInterestTypeList.get(0).code);
        assertEquals(objectTitle, rpimRpaInterestTypeList.get(0).title);
        assertEquals(objectDefinition, rpimRpaInterestTypeList.get(0).definition);
    }

    @Test
    public void testRpimRpaOperationalStatus() {
        when(rpimRpaOperationalStatusDao.findAll()).thenReturn(rpimRpaOperationalStatusList);
        dataManager.getRpimRpaOperationalStatusCodes();

        assertEquals(1, rpimRpaOperationalStatusList.size());
        assertEquals(objectId, rpimRpaOperationalStatusList.get(0).getId());
        assertEquals(objectCode, rpimRpaOperationalStatusList.get(0).code);
        assertEquals(objectTitle, rpimRpaOperationalStatusList.get(0).title);
        assertEquals(objectDefinition, rpimRpaOperationalStatusList.get(0).definition);
    }

    @Test
    public void testRpimRpaSustainability() {
        when(rpimRpaSustainabilityDao.findAll()).thenReturn(rpimRpaSustainabilityList);
        dataManager.getRpimRpaSustainabilityCodes();

        assertEquals(1, rpimRpaSustainabilityList.size());
        assertEquals(objectId, rpimRpaSustainabilityList.get(0).getId());
        assertEquals(objectCode, rpimRpaSustainabilityList.get(0).code);
        assertEquals(objectTitle, rpimRpaSustainabilityList.get(0).title);
        assertEquals(objectDefinition, rpimRpaSustainabilityList.get(0).definition);
    }

    @Test
    public void testRpimRpaType() {
        when(rpimRpaTypeDao.findAll()).thenReturn(rpimRpaTypeList);
        dataManager.getRpimRpaTypeCodes();

        assertEquals(1, rpimRpaTypeList.size());
        assertEquals(objectId, rpimRpaTypeList.get(0).getId());
        assertEquals(objectCode, rpimRpaTypeList.get(0).code);
        assertEquals(objectTitle, rpimRpaTypeList.get(0).title);
    }

    @Test
    public void testRpimOrganizationCodes() {
        when(rpimOrganizationCodeDao.findAll()).thenReturn(rpimOrganizationCodeList);
        dataManager.getRpimOrganizationCodes();

        assertEquals(1, rpimOrganizationCodeList.size());
        assertEquals(objectId, rpimOrganizationCodeList.get(0).getId());
        assertEquals(objectCode, rpimOrganizationCodeList.get(0).code);
        assertEquals(objectDescription, rpimOrganizationCodeList.get(0).codeTitle);
        assertEquals(objectCodeDefinition, rpimOrganizationCodeList.get(0).codeDefinition);
    }


    @Test
    public void getAllRpimAssetReviewTypeTest() {
        dataManager.getAllRpimAssetReviewType();
        verify(rpimAssetReviewTypeDao).findAll();
    }

    @Test
    public void setBaseDaoTest() {
        dataManager.setBaseDao();
    }
}
