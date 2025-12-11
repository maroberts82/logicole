package logicole.servers.realproperty.business;

import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;
import logicole.common.datamodels.realproperty.staging.StagingReviewMapping;
import logicole.servers.realproperty.dao.address.AddressStreetPostDirectionDao;
import logicole.servers.realproperty.dao.address.AddressStreetTypeDao;
import logicole.servers.realproperty.dao.address.AddressTypeDao;
import logicole.servers.realproperty.dao.lookupdata.*;
import logicole.servers.realproperty.dao.lookupdata.facility.*;
import logicole.servers.realproperty.dao.lookupdata.installation.*;
import logicole.servers.realproperty.dao.staging.StagingReviewMappingDao;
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
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class LookUpDataManagerTest {

    @Spy
    @InjectMocks
    private LookUpDataManager managerSpy;

    @Mock
    private CommandClaimantDao commandClaimantDao;
    @Mock
    private AssetReviewTypeDao assetReviewTypeDao;
    @Mock
    private StagingReviewMappingDao stagingReviewMappingDao;
    @Mock
    private RpimAssetReviewTypeDao rpimAssetReviewTypeDao;
    @Mock
    private EpaRegionDao epaRegionDao;
    @Mock
    private GsaRegionDao gsaRegionDao;
    @Mock
    private InstallationOperationalStatusDao installationOperationalStatusDao;
    @Mock
    private MetroStatisticalAreaDao metroStatisticalAreaDao;
    @Mock
    private ReportingComponentDao reportingComponentDao;
    @Mock
    private SiteOperationalStatusDao siteOperationalStatusDao;

    @Mock
    private FacCodeDao facCodeDao;
    @Mock
    private CategoryCodeDao categoryCodeDao;
    @Mock
    private CommandClaimant commandClaimant;
    @Mock
    private EpaRegion epaRegion;
    @Mock
    private GsaRegion gsaRegion;
    @Mock
    private InstallationOperationalStatus installationOperationalStatus;
    @Mock
    private MetroStatisticalArea metroStatisticalArea;
    @Mock
    private ReportingComponent reportingComponent;
    @Mock
    private SiteOperationalStatus siteOperationalStatus;
    @Mock
    private MainAccountCode mainAccountCode;
    @Mock
    private OrganizationCode organizationCode;
    @Mock
    private MainAccountCodeDao mainAccountCodeDao;
    @Mock
    private OrganizationCodeDao organizationCodeDao;
    @Mock
    private PermitType permitType;
    @Mock
    private PermitTypeDao permitTypeDao;
    @Mock
    private FacCode facCode;
    @Mock
    private CategoryCode categoryCode;

    // RPIR Managed Facility Tables

    @Mock
    private AdaComplianceDao adaComplianceDao;
    @Mock
    private AddressStreetPostDirectionDao addressStreetPostDirectionDao;
    @Mock
    private AddressStreetTypeDao addressStreetTypeDao;
    @Mock
    private AddressTypeDao addressTypeDao;
    @Mock
    private ConstructionMaterialDao constructionMaterialDao;
    @Mock
    private FunctionalCapabilityDao functionalCapabilityDao;
    @Mock
    private HistoricStatusDao historicStatusDao;
    @Mock
    private ReimbursableAgreementSupportDao reimbursableAgreementSupportDao;
    @Mock
    private RpaInterestTypeDao rpaInterestTypeDao;
    @Mock
    private RpaOperationalStatusDao rpaOperationalStatusDao;
    @Mock
    private RpaSustainabilityDao rpaSustainabilityDao;
    @Mock
    private RpaTypeDao rpaTypeDao;

    @Mock
    private AdaCompliance adaCompliance;
    @Mock
    private AddressStreetPostDirection addressStreetPostDirection;
    @Mock
    private AddressStreetType addressStreetType;
    @Mock
    private AddressType addressType;
    @Mock
    private ConstructionMaterial constructionMaterial;
    @Mock
    private FunctionalCapability functionalCapability;
    @Mock
    private HistoricStatus historicStatus;
    @Mock
    private ReimbursableAgreementSupport reimbursableAgreementSupport;
    @Mock
    private RpaInterestType rpaInterestType;
    @Mock
    private RpaOperationalStatus rpaOperationalStatus;
    @Mock
    private RpaSustainability rpaSustainability;
    @Mock
    private RpaType rpaType;

    // DHA-Service Managed tables

    @Mock
    private ConditionCodeDao conditionCodeDao;
    @Mock
    private ConstructionTypeDao constructionTypeDao;
    @Mock
    private MeasurementUnitsDao measurementUnitsDao;
    @Mock
    private NfpaConstructionTypeDao nfpaConstructionTypeDao;
    @Mock
    private OccupancyTypeDao occupancyTypeDao;

    @Mock
    private ConditionCode conditionCode;
    @Mock
    private ConstructionType constructionType;
    @Mock
    private MeasurementUnits measurementUnits;
    @Mock
    private NfpaConstructionType nfpaConstructionType;
    @Mock
    private OccupancyType occupancyType;

    @Mock
    private RecordTypeDao recordTypeDao;
    @Mock
    private RecordType recordType;
    @Mock
    private FacilityTypeDao facilityTypeDao;
    @Mock
    private FacilityType facilityType;
    @Mock
    private MeasurementTypeDao measurementTypeDao;
    @Mock
    private MeasurementType measurementType;
    @Mock
    private AssetReviewType assetReviewType;


    private List<CommandClaimant> commandClaimantList = new ArrayList<>();
    private List<EpaRegion> epaRegionList = new ArrayList<>();
    private List<GsaRegion> gsaRegionList = new ArrayList<>();
    private List<InstallationOperationalStatus> installationOperationalStatusList = new ArrayList<>();
    private List<MetroStatisticalArea> metroAreaList = new ArrayList<>();
    private List<ReportingComponent> reportingList = new ArrayList<>();
    private List<SiteOperationalStatus> siteOperationalStatusList = new ArrayList<>();
    private List<FacCode> facCodeList = new ArrayList<>();
    private List<CategoryCode> categoryCodeList = new ArrayList<>();

    private List<MainAccountCode> mainAccountCodeList = new ArrayList<>();
    private List<OrganizationCode> organizationCodeList = new ArrayList<>();
    private List<PermitType> permitTypeList = new ArrayList<>();


    // RPIR Managed Facility Tables

    private List<AdaCompliance> adaComplianceList = new ArrayList<>();
    private List<AddressStreetPostDirection> addressStreetPostDirectionList = new ArrayList<>();
    private List<AddressStreetType> addressStreetTypeList = new ArrayList<>();
    private List<AddressType> addressTypeList = new ArrayList<>();
    private List<ConstructionMaterial> constructionMaterialList = new ArrayList<>();
    private List<FunctionalCapability> functionalCapabilityList = new ArrayList<>();
    private List<HistoricStatus> historicStatusList = new ArrayList<>();
    private List<ReimbursableAgreementSupport> reimbursableAgreementSupportList = new ArrayList<>();
    private List<RpaInterestType> rpaInterestTypeList = new ArrayList<>();
    private List<RpaOperationalStatus> rpaOperationalStatusList = new ArrayList<>();
    private List<RpaSustainability> rpaSustainabilityList = new ArrayList<>();
    private List<RpaType> rpaTypeList = new ArrayList<>();

    // DHA-Service Managed Tables

    private List<ConditionCode> conditionCodeList = new ArrayList<>();
    private List<ConstructionType> constructionTypeList = new ArrayList<>();
    private List<MeasurementUnits> measurementUnitsList = new ArrayList<>();
    private List<NfpaConstructionType> nfpaConstructionTypeList = new ArrayList<>();
    private List<OccupancyType> occupancyTypeList = new ArrayList<>();

    // Facility-related Tables

    private List<RecordType> recordTypeList = new ArrayList<>();
    private List<FacilityType> facilityTypeList = new ArrayList<>();
    private List<MeasurementType> measurementTypeList = new ArrayList<>();

    private String objectId = ObjectId.get().toHexString();
    private String objectCode = "Abcd";
    private String objectCodeComponent = "DoD";
    private String objectDescription = "Test";
    private String objectTitle = "Title";
    private String objectDefinition = "Definition";

    @Before
    public void setUp() throws Exception {
        commandClaimant = new CommandClaimant();
        commandClaimant.setId(objectId);
        commandClaimant.code = objectCode;
        this.commandClaimantList.add(commandClaimant);
        epaRegion = new EpaRegion();
        epaRegion.setId(objectId);
        epaRegion.code = objectCode;
        this.epaRegionList.add(epaRegion);
        gsaRegion = new GsaRegion();
        gsaRegion.setId(objectId);
        gsaRegion.code = objectCode;
        this.gsaRegionList.add(gsaRegion);
        installationOperationalStatus = new InstallationOperationalStatus();
        installationOperationalStatus.setId(objectId);
        installationOperationalStatus.code = objectCode;
        installationOperationalStatus.title = objectTitle;
        installationOperationalStatus.definition = objectDefinition;
        this.installationOperationalStatusList.add(installationOperationalStatus);
        metroStatisticalArea = new MetroStatisticalArea();
        metroStatisticalArea.setId(objectId);
        metroStatisticalArea.code = objectCode;
        this.metroAreaList.add(metroStatisticalArea);
        reportingComponent = new ReportingComponent();
        reportingComponent.setId(objectId);
        reportingComponent.code = objectCode;
        this.reportingList.add(reportingComponent);
        siteOperationalStatus = new SiteOperationalStatus();
        siteOperationalStatus.setId(objectId);
        siteOperationalStatus.code = objectCode;
        this.siteOperationalStatusList.add(siteOperationalStatus);
        facCode = new FacCode();
        facCode.setId(objectId);
        facCode.code = objectCode;
        this.facCodeList.add(facCode);
        categoryCode = new CategoryCode();
        categoryCode.setId(objectId);
        categoryCode.code = objectCode;
        this.categoryCodeList.add(categoryCode);
        mainAccountCode = new MainAccountCode();
        mainAccountCode.setId(objectId);
        mainAccountCode.code = objectCode;
        mainAccountCode.description = objectDescription;
        this.mainAccountCodeList.add(mainAccountCode);

        organizationCode = new OrganizationCode();
        organizationCode.setId(objectId);
        organizationCode.code = objectCode;
        organizationCode.description = objectDescription;
        organizationCode.name = objectCodeComponent;
        this.organizationCodeList.add(organizationCode);

        permitType = new PermitType();
        permitType.setId(objectId);
        permitType.name = objectCode;
        this.permitTypeList.add(permitType);

        // RPIR Managed Facility Tables

        adaCompliance = new AdaCompliance();
        adaCompliance.setId(objectId);
        adaCompliance.code = objectCode;
        this.adaComplianceList.add(adaCompliance);

        addressStreetPostDirection = new AddressStreetPostDirection();
        addressStreetPostDirection.setId(objectId);
        addressStreetPostDirection.code = objectCode;
        this.addressStreetPostDirectionList.add(addressStreetPostDirection);

        addressStreetType = new AddressStreetType();
        addressStreetType.setId(objectId);
        addressStreetType.code = objectCode;
        this.addressStreetTypeList.add(addressStreetType);

        addressType = new AddressType();
        addressType.setId(objectId);
        addressType.code = objectCode;
        this.addressTypeList.add(addressType);

        constructionMaterial = new ConstructionMaterial();
        constructionMaterial.setId(objectId);
        constructionMaterial.code = objectCode;
        this.constructionMaterialList.add(constructionMaterial);

        functionalCapability = new FunctionalCapability();
        functionalCapability.setId(objectId);
        functionalCapability.code = objectCode;
        this.functionalCapabilityList.add(functionalCapability);

        historicStatus = new HistoricStatus();
        historicStatus.setId(objectId);
        historicStatus.code = objectCode;
        this.historicStatusList.add(historicStatus);

        reimbursableAgreementSupport = new ReimbursableAgreementSupport();
        reimbursableAgreementSupport.setId(objectId);
        reimbursableAgreementSupport.code = objectCode;
        this.reimbursableAgreementSupportList.add(reimbursableAgreementSupport);

        rpaInterestType = new RpaInterestType();
        rpaInterestType.setId(objectId);
        rpaInterestType.code = objectCode;
        this.rpaInterestTypeList.add(rpaInterestType);

        rpaOperationalStatus = new RpaOperationalStatus();
        rpaOperationalStatus.setId(objectId);
        rpaOperationalStatus.code = objectCode;
        this.rpaOperationalStatusList.add(rpaOperationalStatus);

        rpaSustainability = new RpaSustainability();
        rpaSustainability.setId(objectId);
        rpaSustainability.code = objectCode;
        this.rpaSustainabilityList.add(rpaSustainability);

        rpaType = new RpaType();
        rpaType.setId(objectId);
        rpaType.code = objectCode;
        this.rpaTypeList.add(rpaType);

        // DHA-Service Managed Tables

        conditionCode = new ConditionCode();
        conditionCode.setId(objectId);
        conditionCode.code = objectCode;
        this.conditionCodeList.add(conditionCode);

        constructionType = new ConstructionType();
        constructionType.setId(objectId);
        constructionType.name = objectCode;
        constructionType.code = objectCode;
        this.constructionTypeList.add(constructionType);

        measurementUnits = new MeasurementUnits();
        measurementUnits.setId(objectId);
        measurementUnits.name = objectCode;
        measurementUnits.code = objectCode;
        this.measurementUnitsList.add(measurementUnits);

        nfpaConstructionType = new NfpaConstructionType();
        nfpaConstructionType.setId(objectId);
        nfpaConstructionType.name = objectCode;
        this.nfpaConstructionTypeList.add(nfpaConstructionType);

        occupancyType = new OccupancyType();
        occupancyType.setId(objectId);
        occupancyType.code = objectCode;
        this.occupancyTypeList.add(occupancyType);

        // Facility-related Tables

        recordType = new RecordType();
        recordType.setId(objectId);
        recordType.code = objectCode;
        recordType.name = objectCode;
        this.recordTypeList.add(recordType);

        facilityType = new FacilityType();
        facilityType.setId(objectId);
        facilityType.name = objectCode;
        this.facilityTypeList.add(facilityType);

        measurementType = new MeasurementType();
        measurementType.setId(objectId);
        measurementType.name = objectCode;
        this.measurementTypeList.add(measurementType);

        assetReviewType = new AssetReviewType();
        assetReviewType.setId(objectId);
        assetReviewType.code = objectCode;
    }

    @After
    public void teardown() throws Exception {
    }

    @Test
    public void getEPARegionCodesTest() {
        when(epaRegionDao.findAll()).thenReturn(null);

        managerSpy.getEpaRegionCodes();

        verify(epaRegionDao).findAll();
    }

    @Test
    public void getGSARegionCodesTest() {
        when(gsaRegionDao.findAll()).thenReturn(null);

        managerSpy.getGsaRegionCodes();

        verify(gsaRegionDao).findAll();
    }

    @Test
    public void getInstallationOperationalStatusCodesTest() {
        when(installationOperationalStatusDao.findAll()).thenReturn(null);

        managerSpy.getInstallationOperationalStatusCodes();

        verify(installationOperationalStatusDao).findAll();
    }

    @Test
    public void getMetroStatisticalAreasTest() {
        when(metroStatisticalAreaDao.findAll()).thenReturn(null);

        managerSpy.getMetroStatisticalAreas();

        verify(metroStatisticalAreaDao).findAll();
    }

    @Test
    public void getReportingComponentsTest() {
        when(reportingComponentDao.findAll()).thenReturn(null);

        managerSpy.getReportingComponents();

        verify(reportingComponentDao).findAll();
    }

    @Test
    public void getSiteOperationalStatusCodesTest() {
        when(siteOperationalStatusDao.findAll()).thenReturn(null);

        managerSpy.getSiteOperationalStatusCodes();

        verify(siteOperationalStatusDao).findAll();
    }

    @Test
    public void getAdaComplianceCodeTest() {
        String agency = "DA";
        when(adaComplianceDao.findByCode(objectCode)).thenReturn(null);

        managerSpy.getAdaComplianceCode(objectCode);

        verify(adaComplianceDao).findByCode(objectCode);
    }

    @Test
    public void getAddressStreetPostDirectionCodesTest() {
        when(addressStreetPostDirectionDao.findAll()).thenReturn(null);

        managerSpy.getAddressStreetPostDirectionCodes();

        verify(addressStreetPostDirectionDao).findAll();
    }

    @Test
    public void getAddressStreetTypeCodesTest() {
        when(addressStreetTypeDao.findAll()).thenReturn(null);

        managerSpy.getAddressStreetTypeCodes();

        verify(addressStreetTypeDao, times(1)).findAll();
    }

    @Test
    public void getAddressTypeCodesTest() {
        when(addressTypeDao.findAll()).thenReturn(null);

        managerSpy.getAddressTypeCodes();

        verify(addressTypeDao).findAll();
    }

    @Test
    public void getFunctionalCapabilityCodeTest() {
        when(functionalCapabilityDao.findByCode(objectCode)).thenReturn(null);

        managerSpy.getFunctionalCapabilityCode(objectCode);

        verify(functionalCapabilityDao).findByCode(objectCode);
    }

    @Test
    public void getHistoricStatusCodeTest() {
        when(historicStatusDao.findByCode(objectCode)).thenReturn(null);

        managerSpy.getHistoricStatusCode(objectCode);

        verify(historicStatusDao).findByCode(objectCode);
    }

    //DHA-Service Managed Tables
    @Test
    public void getConditionCodeTest() {
        when(conditionCodeDao.findByCode(objectCode)).thenReturn(null);

        managerSpy.getConditionCode(objectCode);

        verify(conditionCodeDao).findByCode(objectCode);
    }

    @Test
    public void getConstructionTypeTest() {
        when(constructionTypeDao.findByType(objectCode)).thenReturn(null);

        managerSpy.getConstructionType(objectCode);

        verify(constructionTypeDao).findByType(objectCode);
    }

    @Test
    public void getMeasurementUnitsTest() {
        when(measurementUnitsDao.findAll()).thenReturn(null);

        managerSpy.getMeasurementUnits();

        verify(measurementUnitsDao).findAll();
    }

    @Test
    public void getNfpaConstructionTypeTest() {
        when(nfpaConstructionTypeDao.findByName(objectCode)).thenReturn(null);

        managerSpy.getNfpaConstructionType(objectCode);

        verify(nfpaConstructionTypeDao).findByName(objectCode);
    }

    @Test
    public void getOccupancyTypeTest() {
        when(occupancyTypeDao.findByType(objectCode)).thenReturn(null);

        managerSpy.getOccupancyType(objectCode);

        verify(occupancyTypeDao).findByType(objectCode);
    }

    // Facility-related Tables
    @Test
    public void getRecordTypeTest() {
        when(recordTypeDao.findByCode(objectCode)).thenReturn(null);

        managerSpy.getRecordType(objectCode);

        verify(recordTypeDao).findByCode(objectCode);
    }

    @Test
    public void getFacilityTypeTest() {
        when(facilityTypeDao.findByName(objectCode)).thenReturn(null);

        managerSpy.getFacilityType(objectCode);

        verify(facilityTypeDao).findByName(objectCode);
    }

    @Test
    public void getMeasurementTypeTest() {
        when(measurementTypeDao.findByName(objectCode)).thenReturn(null);

        managerSpy.getMeasurementType(objectCode);

        verify(measurementTypeDao).findByName(objectCode);
    }

    @Test
    public void getMainAccountCodeTest() {
        when(mainAccountCodeDao.findByCode(objectCode)).thenReturn(null);

        MainAccountCode mainAccountCode = managerSpy.getMainAccountCode(objectCode, null);

        verify(mainAccountCodeDao).findByCode(objectCode);
    }

    @Test
    public void getOrganizationCodeTest() {
        when(organizationCodeDao.findByCode(objectCode)).thenReturn(null);

        managerSpy.getOrganizationCode(objectCode);

        verify(organizationCodeDao).findByCode(objectCode);
    }

    @Test
    public void getPermitTypeTest() {
        when(permitTypeDao.findByName(objectCode)).thenReturn(null);

        managerSpy.getPermitType(objectCode);

        verify(permitTypeDao).findByName(objectCode);
    }

    @Test
    public void getUpdateInstallationOperationalStatusTest() {
        when(installationOperationalStatusDao.findById(objectId)).thenReturn(installationOperationalStatus);
        when(installationOperationalStatusDao.update(installationOperationalStatus)).thenReturn(installationOperationalStatus);
        InstallationOperationalStatus operationalStatus = managerSpy.updateInstallationOperationalStatus(installationOperationalStatus);
        verify(installationOperationalStatusDao, times(1)).findById(any(String.class));
        verify(installationOperationalStatusDao, times(1)).update(installationOperationalStatus);
        assertEquals(objectId, operationalStatus.getId());
        assertEquals(objectCode, operationalStatus.code);
        assertEquals(objectTitle, operationalStatus.title);
        assertEquals(objectDefinition, operationalStatus.definition);
    }

    @Test
    public void getAssetReviewMappingByDescTest() {
        when(stagingReviewMappingDao.findByDescription(objectDescription)).thenReturn(null);

        managerSpy.getAssetReviewMappingByDesc(objectDescription);

        verify(stagingReviewMappingDao).findByDescription(objectDescription);
    }

    @Test
    public void getAssetReviewMappingByDescNullTest() {

        StagingReviewMapping returnMapping = managerSpy.getAssetReviewMappingByDesc(null);

        assertNull(returnMapping);
    }

    @Test
    public void assetReviewTypeCRUDTest() {
        when(assetReviewTypeDao.findById(assetReviewType.getId())).thenReturn(assetReviewType);
        managerSpy.getAssetReviewTypeById(assetReviewType.getId());

        when(assetReviewTypeDao.findByCodeIgnoreCase(assetReviewType.code)).thenReturn(assetReviewType);
        managerSpy.getAssetReviewTypeByCode(assetReviewType.code);

        when(assetReviewTypeDao.insert(assetReviewType)).thenReturn(assetReviewType);

        managerSpy.createAssetReviewType(assetReviewType);

        verify(assetReviewTypeDao).insert(assetReviewType);

        managerSpy.updateAssetReviewType(assetReviewType);
        verify(assetReviewTypeDao).update(assetReviewType);

        managerSpy.deleteAssetReviewType(assetReviewType.getId());
    }

    @Test
    public void categoryCodeCRUDTest() {
        when(categoryCodeDao.findById(categoryCode.getId())).thenReturn(categoryCode);
        managerSpy.getCategoryCodeById(categoryCode.getId());

        managerSpy.getCategoryCodeByCodeAndAgency(categoryCode.code, categoryCode.serviceAgencyCode);

        when(categoryCodeDao.insert(categoryCode)).thenReturn(categoryCode);

        managerSpy.createCategoryCode(categoryCode);

        verify(categoryCodeDao).insert(categoryCode);

        FacCode catFacCode = new FacCode();
        catFacCode.setId(ObjectId.get().toHexString());
        catFacCode.code = "catFacCode";
        catFacCode.name = "catFacCodeName";
        FacCodeRef catFacCodeRef = new FacCodeRef();
        categoryCode.facCodeRef = catFacCodeRef;
        categoryCode.facCodeRef.id = ObjectId.get().toHexString();
        categoryCode.facCodeRef.code = "catFacCode";
        categoryCode.facCodeRef.name = "catFacCodeName";

        managerSpy.updateCategoryCode(categoryCode);
        verify(categoryCodeDao).update(categoryCode);

        managerSpy.deleteCategoryCode(categoryCode.getId());
    }

    @Test
    public void commandClaimantCRUDTest() {
        when(commandClaimantDao.findById(commandClaimant.getId())).thenReturn(commandClaimant);
        managerSpy.getCommandClaimantById(commandClaimant.getId());

        when(commandClaimantDao.findByCodeIgnoreCase(commandClaimant.code)).thenReturn(commandClaimant);
        managerSpy.getCommandClaimantByCode(commandClaimant.code);

        when(commandClaimantDao.insert(commandClaimant)).thenReturn(commandClaimant);
        managerSpy.createCommandClaimant(commandClaimant);
        verify(commandClaimantDao).insert(commandClaimant);

        managerSpy.updateCommandClaimant(commandClaimant);
        verify(commandClaimantDao).update(commandClaimant);

        managerSpy.deleteCommandClaimant(commandClaimant.getId());
    }

    @Test
    public void constructionMaterialCRUDTest() {
        when(constructionMaterialDao.findById(constructionMaterial.getId())).thenReturn(constructionMaterial);
        managerSpy.getConstructionMaterialById(constructionMaterial.getId());

        when(constructionMaterialDao.findByCodeIgnoreCase(constructionMaterial.code)).thenReturn(constructionMaterial);
        managerSpy.getConstructionMaterialByCode(constructionMaterial.code);

        when(constructionMaterialDao.insert(constructionMaterial)).thenReturn(constructionMaterial);
        managerSpy.createConstructionMaterialCode(constructionMaterial);
        verify(constructionMaterialDao).insert(constructionMaterial);

        //when(constructionMaterialDao.findById(constructionMaterial.getId())).thenReturn(constructionMaterial);
        managerSpy.updateConstructionMaterialCode(constructionMaterial);
        verify(constructionMaterialDao).update(constructionMaterial);

        managerSpy.deleteConstructionMaterialCode(constructionMaterial.getId());
    }

    @Test
    public void facCodeCRUDTest() {
        when(facCodeDao.findById(facCode.getId())).thenReturn(facCode);
        managerSpy.getFacCodeById(facCode.getId());

        when(facCodeDao.findByCodeIgnoreCase(facCode.code)).thenReturn(facCode);
        managerSpy.getFacCodeByCode(facCode.code);

        when(facCodeDao.insert(facCode)).thenReturn(facCode);
        managerSpy.createFacCode(facCode);
        verify(facCodeDao).insert(facCode);

        managerSpy.updateFacCode(facCode);
        verify(facCodeDao).update(facCode);

        managerSpy.deleteFacCode(facCode.getId());
    }

    @Test
    public void reimbursableAgreementSupportCRUDTest() {
        when(reimbursableAgreementSupportDao.findById(reimbursableAgreementSupport.getId())).thenReturn(reimbursableAgreementSupport);
        managerSpy.getReimbursableAgreementSupportById(reimbursableAgreementSupport.getId());

        when(reimbursableAgreementSupportDao.findByCodeIgnoreCase(reimbursableAgreementSupport.code)).thenReturn(reimbursableAgreementSupport);
        managerSpy.getReimbursableAgreementSupportByCode(reimbursableAgreementSupport.code);

        when(reimbursableAgreementSupportDao.insert(reimbursableAgreementSupport)).thenReturn(reimbursableAgreementSupport);
        managerSpy.createReimbursableAgreementSupport(reimbursableAgreementSupport);
        verify(reimbursableAgreementSupportDao).insert(reimbursableAgreementSupport);

        managerSpy.updateReimbursableAgreementSupport(reimbursableAgreementSupport);
        verify(reimbursableAgreementSupportDao).update(reimbursableAgreementSupport);

        managerSpy.deleteReimbursableAgreementSupport(reimbursableAgreementSupport.getId());
    }

    @Test
    public void rpaInterestTypeCRUDTest() {
        when(rpaInterestTypeDao.findById(rpaInterestType.getId())).thenReturn(rpaInterestType);
        managerSpy.getRpaInterestTypeById(rpaInterestType.getId());

        when(rpaInterestTypeDao.findByCodeIgnoreCase(rpaInterestType.code)).thenReturn(rpaInterestType);
        managerSpy.getRpaInterestTypeByCode(rpaInterestType.code);

        when(rpaInterestTypeDao.insert(rpaInterestType)).thenReturn(rpaInterestType);
        managerSpy.createRpaInterestType(rpaInterestType);
        verify(rpaInterestTypeDao).insert(rpaInterestType);

        managerSpy.updateRpaInterestType(rpaInterestType);
        verify(rpaInterestTypeDao).update(rpaInterestType);

        managerSpy.deleteRpaInterestType(rpaInterestType.getId());
    }

    @Test
    public void rpaOperationalStatusCRUDTest() {
        when(rpaOperationalStatusDao.findById(rpaOperationalStatus.getId())).thenReturn(rpaOperationalStatus);
        managerSpy.getRpaOperationalStatusById(rpaOperationalStatus.getId());

        when(rpaOperationalStatusDao.findByCodeIgnoreCase(rpaOperationalStatus.code)).thenReturn(rpaOperationalStatus);
        managerSpy.getRpaOperationalStatusByCode(rpaOperationalStatus.code);

        when(rpaOperationalStatusDao.insert(rpaOperationalStatus)).thenReturn(rpaOperationalStatus);
        managerSpy.createRpaOperationalStatus(rpaOperationalStatus);
        verify(rpaOperationalStatusDao).insert(rpaOperationalStatus);

        managerSpy.updateRpaOperationalStatus(rpaOperationalStatus);
        verify(rpaOperationalStatusDao).update(rpaOperationalStatus);

        managerSpy.deleteRpaOperationalStatus(rpaOperationalStatus.getId());
    }

    @Test
    public void rpaRpaSustainabilityCRUDTest() {
        when(rpaSustainabilityDao.findById(rpaSustainability.getId())).thenReturn(rpaSustainability);
        managerSpy.getRpaSustainabilityById(rpaSustainability.getId());

        when(rpaSustainabilityDao.findByCodeIgnoreCase(rpaSustainability.code)).thenReturn(rpaSustainability);
        managerSpy.getRpaSustainabilityByCode(rpaSustainability.code);

        when(rpaSustainabilityDao.insert(rpaSustainability)).thenReturn(rpaSustainability);
        managerSpy.createRpaSustainability(rpaSustainability);
        verify(rpaSustainabilityDao).insert(rpaSustainability);

        managerSpy.updateRpaSustainability(rpaSustainability);
        verify(rpaSustainabilityDao).update(rpaSustainability);

        managerSpy.deleteRpaSustainability(rpaSustainability.getId());
    }

    @Test
    public void rpaTypeCRUDTest() {
        when(rpaTypeDao.findById(rpaType.getId())).thenReturn(rpaType);
        managerSpy.getRpaTypeById(rpaType.getId());

        when(rpaTypeDao.findByCodeIgnoreCase(rpaType.code)).thenReturn(rpaType);
        managerSpy.getRpaTypeByCode(rpaType.code);

        when(rpaTypeDao.insert(rpaType)).thenReturn(rpaType);
        managerSpy.createRpaType(rpaType);
        verify(rpaTypeDao).insert(rpaType);

        managerSpy.updateRpaType(rpaType);
        verify(rpaTypeDao).update(rpaType);

        managerSpy.deleteRpaType(rpaType.getId());
    }

}
