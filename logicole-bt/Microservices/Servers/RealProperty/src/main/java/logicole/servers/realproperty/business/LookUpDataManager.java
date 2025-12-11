package logicole.servers.realproperty.business;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.facility.AdaCompliance;
import logicole.common.datamodels.realproperty.lookupdata.facility.AssetReviewType;
import logicole.common.datamodels.realproperty.lookupdata.facility.CategoryCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConditionCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionMaterial;
import logicole.common.datamodels.realproperty.lookupdata.facility.ConstructionType;
import logicole.common.datamodels.realproperty.lookupdata.facility.DmisId;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityAttribute;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityOrgFunction;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityType;
import logicole.common.datamodels.realproperty.lookupdata.facility.FunctionalCapability;
import logicole.common.datamodels.realproperty.lookupdata.facility.GrantAuthorityType;
import logicole.common.datamodels.realproperty.lookupdata.facility.GrantCapitalLeaseCriteria;
import logicole.common.datamodels.realproperty.lookupdata.facility.GrantStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.HistoricStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.InstrumentType;
import logicole.common.datamodels.realproperty.lookupdata.facility.MainAccountCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementType;
import logicole.common.datamodels.realproperty.lookupdata.facility.MeasurementUnits;
import logicole.common.datamodels.realproperty.lookupdata.facility.NfpaConstructionType;
import logicole.common.datamodels.realproperty.lookupdata.facility.OccupancyType;
import logicole.common.datamodels.realproperty.lookupdata.facility.OrganizationCode;
import logicole.common.datamodels.realproperty.lookupdata.facility.PermitType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RecordType;
import logicole.common.datamodels.realproperty.lookupdata.facility.ReimbursableAgreementSupport;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaInterestType;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaSustainability;
import logicole.common.datamodels.realproperty.lookupdata.facility.RpaType;
import logicole.common.datamodels.realproperty.lookupdata.installation.EpaRegion;
import logicole.common.datamodels.realproperty.lookupdata.installation.GsaRegion;
import logicole.common.datamodels.realproperty.lookupdata.installation.InstallationOperationalStatus;
import logicole.common.datamodels.realproperty.lookupdata.installation.MetroStatisticalArea;
import logicole.common.datamodels.realproperty.lookupdata.installation.ReportingComponent;
import logicole.common.datamodels.realproperty.lookupdata.installation.SiteOperationalStatus;
import logicole.common.datamodels.realproperty.staging.StagingReviewMapping;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.realproperty.dao.address.AddressStreetPostDirectionDao;
import logicole.servers.realproperty.dao.address.AddressStreetTypeDao;
import logicole.servers.realproperty.dao.address.AddressTypeDao;
import logicole.servers.realproperty.dao.lookupdata.CommandClaimantDao;
import logicole.servers.realproperty.dao.lookupdata.MainAccountCodeDao;
import logicole.servers.realproperty.dao.lookupdata.MeasurementTypeDao;
import logicole.servers.realproperty.dao.lookupdata.OrganizationCodeDao;
import logicole.servers.realproperty.dao.lookupdata.PermitTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.AdaComplianceDao;
import logicole.servers.realproperty.dao.lookupdata.facility.AssetReviewTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.CategoryCodeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.ConditionCodeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.ConstructionMaterialDao;
import logicole.servers.realproperty.dao.lookupdata.facility.ConstructionTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.DmisIdDao;
import logicole.servers.realproperty.dao.lookupdata.facility.FacCodeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.FacilityAttributeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.FacilityOrgFunctionDao;
import logicole.servers.realproperty.dao.lookupdata.facility.FacilityTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.FunctionalCapabilityDao;
import logicole.servers.realproperty.dao.lookupdata.facility.GrantAuthorityTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.GrantCapitalLeaseCriteriaDao;
import logicole.servers.realproperty.dao.lookupdata.facility.GrantStatusDao;
import logicole.servers.realproperty.dao.lookupdata.facility.HistoricStatusDao;
import logicole.servers.realproperty.dao.lookupdata.facility.InstrumentTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.MeasurementUnitsDao;
import logicole.servers.realproperty.dao.lookupdata.facility.NfpaConstructionTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.OccupancyTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.RecordTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.ReimbursableAgreementSupportDao;
import logicole.servers.realproperty.dao.lookupdata.facility.RpaInterestTypeDao;
import logicole.servers.realproperty.dao.lookupdata.facility.RpaOperationalStatusDao;
import logicole.servers.realproperty.dao.lookupdata.facility.RpaSustainabilityDao;
import logicole.servers.realproperty.dao.lookupdata.facility.RpaTypeDao;
import logicole.servers.realproperty.dao.lookupdata.installation.EpaRegionDao;
import logicole.servers.realproperty.dao.lookupdata.installation.GsaRegionDao;
import logicole.servers.realproperty.dao.lookupdata.installation.InstallationOperationalStatusDao;
import logicole.servers.realproperty.dao.lookupdata.installation.MetroStatisticalAreaDao;
import logicole.servers.realproperty.dao.lookupdata.installation.ReportingComponentDao;
import logicole.servers.realproperty.dao.lookupdata.installation.SiteOperationalStatusDao;
import logicole.servers.realproperty.dao.staging.StagingReviewMappingDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class LookUpDataManager extends BaseManager {

    @Inject
    private EpaRegionDao epaRegionDao;
    @Inject
    private GsaRegionDao gsaRegionDao;
    @Inject
    private CommandClaimantDao commandClaimantDao;
    @Inject
    private MetroStatisticalAreaDao metroStatisticalAreaDao;
    @Inject
    private ReportingComponentDao reportingComponentDao;
    @Inject
    private InstallationOperationalStatusDao installationOperationalStatusDao;
    @Inject
    private SiteOperationalStatusDao siteOperationalStatusDao;
    @Inject
    private MainAccountCodeDao mainAccountCodeDao;
    @Inject
    private OrganizationCodeDao organizationCodeDao;
    @Inject
    private PermitTypeDao permitTypeDao;
    @Inject
    private FacCodeDao facCodeDao;
    @Inject
    private CategoryCodeDao categoryCodeDao;

    // RPIR Managed Facility Tables
    @Inject
    private AdaComplianceDao adaComplianceDao;
    @Inject
    private AddressStreetPostDirectionDao addressStreetPostDirectionDao;
    @Inject
    private AddressStreetTypeDao addressStreetTypeDao;
    @Inject
    private AddressTypeDao addressTypeDao;
    @Inject
    private ConstructionMaterialDao constructionMaterialDao;
    @Inject
    private FunctionalCapabilityDao functionalCapabilityDao;
    @Inject
    private HistoricStatusDao historicStatusDao;
    @Inject
    private ReimbursableAgreementSupportDao reimbursableAgreementSupportDao;
    @Inject
    private RpaInterestTypeDao rpaInterestTypeDao;
    @Inject
    private RpaOperationalStatusDao rpaOperationalStatusDao;
    @Inject
    private RpaSustainabilityDao rpaSustainabilityDao;
    @Inject
    private RpaTypeDao rpaTypeDao;
    @Inject
    private ConditionCodeDao conditionCodeDao;
    @Inject
    private ConstructionTypeDao constructionTypeDao;
    @Inject
    private MeasurementUnitsDao measurementUnitsDao;
    @Inject
    private NfpaConstructionTypeDao nfpaConstructionTypeDao;
    @Inject
    private OccupancyTypeDao occupancyTypeDao;
    @Inject
    private AssetReviewTypeDao assetReviewTypeDao;
    @Inject
    private StagingReviewMappingDao stagingReviewMappingDao;

    // Facility-related Tables
    @Inject
    private RecordTypeDao recordTypeDao;
    @Inject
    private FacilityTypeDao facilityTypeDao;
    @Inject
    private MeasurementTypeDao measurementTypeDao;

    @Inject
    private DmisIdDao dmisIdDao;

    @Inject
    private GrantAuthorityTypeDao grantAuthorityTypeDao;
    @Inject
    private GrantCapitalLeaseCriteriaDao grantCapitalLeaseCriteriaDao;
    @Inject
    private InstrumentTypeDao instrumentTypeDao;
    @Inject
    private GrantStatusDao grantStatusDao;
    @Inject
    private FacilityOrgFunctionDao facilityOrgFunctionDao;
    @Inject
    private FacilityAttributeDao facilityAttributeDao;


    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = reportingComponentDao;
    }

    public List<EpaRegion> getEpaRegionCodes() {
        return epaRegionDao.findAll();
    }

    public List<GsaRegion> getGsaRegionCodes() {
        return gsaRegionDao.findAll();
    }

    public List<CommandClaimant> getCommandClaimantCodes() {
        return commandClaimantDao.findAll();
    }

    public CommandClaimant getCommandClaimantCode(String code) {
        return commandClaimantDao.findByCode(code);
    }

    public List<MetroStatisticalArea> getMetroStatisticalAreas() {
        return metroStatisticalAreaDao.findAll();
    }

    public List<ReportingComponent> getReportingComponents() {
        return reportingComponentDao.findAll();
    }

    public List<InstallationOperationalStatus> getInstallationOperationalStatusCodes() {
        return installationOperationalStatusDao.findAll();
    }

    public List<SiteOperationalStatus> getSiteOperationalStatusCodes() {
        return siteOperationalStatusDao.findAll();
    }

    public List<FacCode> getFacCodes() {
        return facCodeDao.findAll();
    }

    public List<CategoryCode> getCategoryCodes() {
        return categoryCodeDao.findAll();
    }

    public CategoryCode getCategoryCodeById(String categoryCodeId) {
        return categoryCodeDao.findById(categoryCodeId);
    }

    public List<CategoryCode> getCategoryCodesByIds(List<String> categoryCodeIds) {
        return categoryCodeDao.findByIds(categoryCodeIds);
    }

    public CategoryCode getCategoryCodeByService(String code, String serviceAgency) {
        return categoryCodeDao.findByCodeAndAgency(code, serviceAgency);
    }

    public List<MainAccountCode> getMainAccountCodes() {
        return mainAccountCodeDao.findAll();
    }

    public MainAccountCode getMainAccountCode(String code, String name) {
        MainAccountCode mainAccountCode = mainAccountCodeDao.findByCodeAndName(code, name);
        if (mainAccountCode == null){
            mainAccountCode = mainAccountCodeDao.findByCode(code);
        }

        return mainAccountCode;
    }

    public List<OrganizationCode> getOrganizationCodes() {
        return organizationCodeDao.findAll();
    }

    public OrganizationCode getOrganizationCode(String code) {
        return organizationCodeDao.findByCode(code);
    }

    public List<PermitType> getPermitTypes() {
        return permitTypeDao.findAll();
    }

    public PermitType getPermitType(String name) {
        return permitTypeDao.findByName(StringUtil.toDisplayCase(name));
    }

    public InstallationOperationalStatus updateInstallationOperationalStatus(InstallationOperationalStatus status) {
        InstallationOperationalStatus installationOperationalStatus = installationOperationalStatusDao.findById(status.getId());
        installationOperationalStatus.code = status.code;
        installationOperationalStatus.title = status.title;
        installationOperationalStatus.definition = status.definition;
        return installationOperationalStatusDao.update(installationOperationalStatus);
    }

    // RPIR Managed Facility Tables

    public List<AdaCompliance> getAdaComplianceCodes() {
        return adaComplianceDao.findAll();
    }

    public AdaCompliance getAdaComplianceCode(String code) {
        return adaComplianceDao.findByCode(code);
    }

    public List<AddressStreetPostDirection> getAddressStreetPostDirectionCodes() {
        return addressStreetPostDirectionDao.findAll();
    }

    public List<AddressStreetType> getAddressStreetTypeCodes() {
        return addressStreetTypeDao.findAll();
    }

    public List<AddressType> getAddressTypeCodes() {
        return addressTypeDao.findAll();
    }

    public List<ConstructionMaterial> getConstructionMaterialCodes() {
        return constructionMaterialDao.findAll();
    }

    public ConstructionMaterial getConstructionMaterialCode(String code) {
        return constructionMaterialDao.findByCode(code);
    }

    public List<FunctionalCapability> getFunctionalCapabilityCodes() {
        return functionalCapabilityDao.findAll();
    }

    public FunctionalCapability getFunctionalCapabilityCode(String code) {
        return functionalCapabilityDao.findByCode(code);
    }

    public List<HistoricStatus> getHistoricStatusCodes() {
        return historicStatusDao.findAll();
    }

    public HistoricStatus getHistoricStatusCode(String code) {
        return historicStatusDao.findByCode(code);
    }

    public ReimbursableAgreementSupport getReimbursableAgreementSupportCode(String code) {
        return reimbursableAgreementSupportDao.findByCode(code);
    }

    public List<ReimbursableAgreementSupport> getReimbursableAgreementSupportCodes() {
        return reimbursableAgreementSupportDao.findAll();
    }

    public List<RpaOperationalStatus> getRpaOperationalStatusCodes() {
        return rpaOperationalStatusDao.findAll();
    }

    public List<RpaInterestType> getRpaInterestTypeCodes() {
        return rpaInterestTypeDao.findAll();
    }

    public RpaInterestType getRpaInterestTypeCode(String code) {
        return rpaInterestTypeDao.findByCode(code);
    }

    public RpaOperationalStatus getRpaOperationalStatusCode(String code) {
        return rpaOperationalStatusDao.findByCode(code);
    }

    public List<RpaSustainability> getRpaSustainabilityCodes() {
        return rpaSustainabilityDao.findAll();
    }

    public RpaSustainability getRpaSustainabilityCode(String code) {
        return rpaSustainabilityDao.findByCode(code);
    }

    public List<RpaType> getRpaTypeCodes() {
        return rpaTypeDao.findAll();
    }

    // DHA-Service Managed tables

    public List<ConditionCode> getConditionCodes() {
        return conditionCodeDao.findAll();
    }

    public ConditionCode getConditionCode(String code) {
        return conditionCodeDao.findByCode(code);
    }

    public List<ConstructionType> getConstructionTypes() {
        return constructionTypeDao.findAll();
    }

    public ConstructionType getConstructionType(String type) {
        return constructionTypeDao.findByType(type);
    }

    public List<MeasurementUnits> getMeasurementUnits() {
        return measurementUnitsDao.findAll();
    }

    public List<NfpaConstructionType> getNfpaConstructionTypes() {
        return nfpaConstructionTypeDao.findAll();
    }

    public NfpaConstructionType getNfpaConstructionType(String name) {
        return nfpaConstructionTypeDao.findByName(name);
    }

    public List<OccupancyType> getOccupancyTypes() {
        return occupancyTypeDao.findAll();
    }

    public OccupancyType getOccupancyType(String type) {
        return occupancyTypeDao.findByType(type);
    }

    public List<RecordType> getRecordTypes() {
        return recordTypeDao.findAll();
    }

    public RecordType getRecordType(String code) {
        return recordTypeDao.findByCode(code);
    }

    public List<FacilityType> getFacilityTypes() {
        return facilityTypeDao.findAll();
    }

    public FacilityType getFacilityType(String name) {
        return facilityTypeDao.findByName(name);
    }

    public List<MeasurementType> getMeasurementTypes() {
        return measurementTypeDao.findAll();
    }

    public MeasurementType getMeasurementType(String name) {
        return measurementTypeDao.findByName(name);
    }

    public List<AssetReviewType> getAllAssetReviewType() {
        return assetReviewTypeDao.findAll();
    }

    public AssetReviewType getAssetReviewType(String code) {
        return assetReviewTypeDao.findByCode(code);
    }

    public AssetReviewType getAssetReviewTypeByDesc(String description) {
        return assetReviewTypeDao.findByDescription(description);
    }

    public StagingReviewMapping getAssetReviewMappingByDesc(String description) {
        if (StringUtil.isEmptyOrNull(description))
            return null;

        return stagingReviewMappingDao.findByDescription(description.trim());
    }

    public List<DmisId> getAllDmisIds() {
        return dmisIdDao.findAll();
    }

    public AssetReviewType getAssetReviewTypeById(String id) {
        return assetReviewTypeDao.findById(id);
    }

    public AssetReviewType getAssetReviewTypeByCode(String code) {
        return assetReviewTypeDao.findByCodeIgnoreCase(code);
    }

    public AssetReviewType updateAssetReviewType(AssetReviewType reviewType) {
        return assetReviewTypeDao.update(reviewType);
    }

    public AssetReviewType createAssetReviewType(AssetReviewType reviewType) {
        return assetReviewTypeDao.insert(reviewType);
    }

    public boolean deleteAssetReviewType(String assetReviewTypeId) {
        assetReviewTypeDao.deleteById(assetReviewTypeId);
        return true;
    }

    public CategoryCode getCategoryCodeByCodeAndAgency(String code, String agency) {
        return categoryCodeDao.findByCodeAndAgencyIgnoreCase(code, agency);
    }

    public CategoryCode updateCategoryCode(CategoryCode categoryCode) {
        return categoryCodeDao.update(categoryCode);
    }

    public CategoryCode createCategoryCode(CategoryCode categoryCode) {
        return categoryCodeDao.insert(categoryCode);
    }

    public boolean deleteCategoryCode(String categoryCodeId) {
        categoryCodeDao.deleteById(categoryCodeId);
        return true;
    }

    public CommandClaimant getCommandClaimantById(String id) {
        return commandClaimantDao.findById(id);
    }

    public CommandClaimant getCommandClaimantByCode(String code) {
        return commandClaimantDao.findByCodeIgnoreCase(code);
    }

    public CommandClaimant updateCommandClaimant(CommandClaimant commandClaimant) {
        return commandClaimantDao.update(commandClaimant);
    }

    public CommandClaimant createCommandClaimant(CommandClaimant commandClaimant) {
        return commandClaimantDao.insert(commandClaimant);
    }

    public boolean deleteCommandClaimant(String commandClaimantId) {
        commandClaimantDao.deleteById(commandClaimantId);
        return true;
    }

    public ConstructionMaterial getConstructionMaterialById(String id) {
        return constructionMaterialDao.findById(id);
    }

    public ConstructionMaterial getConstructionMaterialByCode(String code) {
        return constructionMaterialDao.findByCodeIgnoreCase(code);
    }

    public ConstructionMaterial updateConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        return constructionMaterialDao.update(constructionMaterial);
    }

    public ConstructionMaterial createConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        return constructionMaterialDao.insert(constructionMaterial);
    }

    public boolean deleteConstructionMaterialCode(String constructionMaterialId) {
        constructionMaterialDao.deleteById(constructionMaterialId);
        return true;
    }

    public FacCode getFacCodeById(String id) {
        return facCodeDao.findById(id);
    }

    public FacCode getFacCodeByCode(String code) {
        return facCodeDao.findByCodeIgnoreCase(code);
    }

    public FacCode updateFacCode(FacCode facCode) {
        return facCodeDao.update(facCode);
    }

    public FacCode createFacCode(FacCode facCode) {
        return facCodeDao.insert(facCode);
    }

    public boolean deleteFacCode(String facCodeId) {
        facCodeDao.deleteById(facCodeId);
        return true;
    }

    public ReimbursableAgreementSupport getReimbursableAgreementSupportById(String id) {
        return reimbursableAgreementSupportDao.findById(id);
    }

    public ReimbursableAgreementSupport getReimbursableAgreementSupportByCode(String code) {
        return reimbursableAgreementSupportDao.findByCodeIgnoreCase(code);
    }

    public ReimbursableAgreementSupport updateReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        return reimbursableAgreementSupportDao.update(reimbursableAgreementSupport);
    }

    public ReimbursableAgreementSupport createReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        return reimbursableAgreementSupportDao.insert(reimbursableAgreementSupport);
    }

    public boolean deleteReimbursableAgreementSupport(String reimbursableAgreementSupportId) {
        reimbursableAgreementSupportDao.deleteById(reimbursableAgreementSupportId);
        return true;
    }

    public RpaInterestType getRpaInterestTypeById(String id) {
        return rpaInterestTypeDao.findById(id);
    }

    public RpaInterestType getRpaInterestTypeByCode(String code) {
        return rpaInterestTypeDao.findByCodeIgnoreCase(code);
    }

    public RpaInterestType updateRpaInterestType(RpaInterestType rpaInterestType) {
        return rpaInterestTypeDao.update(rpaInterestType);
    }

    public RpaInterestType createRpaInterestType(RpaInterestType rpaInterestType) {
        return rpaInterestTypeDao.insert(rpaInterestType);
    }

    public boolean deleteRpaInterestType(String rpaInterestTypeId) {
        rpaInterestTypeDao.deleteById(rpaInterestTypeId);
        return true;
    }

    public RpaOperationalStatus getRpaOperationalStatusById(String id) {
        return rpaOperationalStatusDao.findById(id);
    }

    public RpaOperationalStatus getRpaOperationalStatusByCode(String code) {
        return rpaOperationalStatusDao.findByCodeIgnoreCase(code);
    }

    public RpaOperationalStatus updateRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        return rpaOperationalStatusDao.update(rpaOperationalStatus);
    }

    public RpaOperationalStatus createRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        return rpaOperationalStatusDao.insert(rpaOperationalStatus);
    }

    public boolean deleteRpaOperationalStatus(String rpaOperationalStatusId) {
        rpaOperationalStatusDao.deleteById(rpaOperationalStatusId);
        return true;
    }

    public RpaSustainability getRpaSustainabilityById(String id) {
        return rpaSustainabilityDao.findById(id);
    }

    public RpaSustainability getRpaSustainabilityByCode(String code) {
        return rpaSustainabilityDao.findByCodeIgnoreCase(code);
    }

    public RpaSustainability updateRpaSustainability(RpaSustainability rpaSustainability) {
        return rpaSustainabilityDao.update(rpaSustainability);
    }

    public RpaSustainability createRpaSustainability(RpaSustainability rpaSustainability) {
        return rpaSustainabilityDao.insert(rpaSustainability);
    }

    public boolean deleteRpaSustainability(String rpaSustainabilityId) {
        rpaSustainabilityDao.deleteById(rpaSustainabilityId);
        return true;
    }

    public RpaType getRpaTypeById(String id) {
        return rpaTypeDao.findById(id);
    }

    public RpaType getRpaTypeByCode(String code) {
        return rpaTypeDao.findByCodeIgnoreCase(code);
    }

    public RpaType updateRpaType(RpaType rpaType) {
        return rpaTypeDao.update(rpaType);
    }

    public RpaType createRpaType(RpaType rpaType) {
        return rpaTypeDao.insert(rpaType);
    }

    public boolean deleteRpaType(String rpaTypeId) {
        rpaTypeDao.deleteById(rpaTypeId);
        return true;
    }

    public List<DmisId> getAllDmis() {
        return dmisIdDao.findAll();
    }

    public DmisId getDmisById(String id) {
        return dmisIdDao.findById(id);
    }

    public DmisId getDmisByDmisId(String dmisId) {
        if (StringUtil.isEmptyOrNull(dmisId))
            return null;
        return dmisIdDao.findByUniqueField("dmisId", dmisId);
    }

    public DmisId createDmis(DmisId dmisId) {
        return dmisIdDao.insert(dmisId);
    }

    public DmisId saveDmis(DmisId dmisId) {
        return dmisIdDao.update(dmisId);
    }

    public boolean deleteDmis(String id) {
        dmisIdDao.deleteById(id);
        return true;
    }

    public List<GrantAuthorityType> getGrantAuthorityTypeCodes() {
        return grantAuthorityTypeDao.findAll();
    }

    public List<GrantCapitalLeaseCriteria> getGrantCapitalLeaseCriteriaCodes() {
        return grantCapitalLeaseCriteriaDao.findAll();
    }

    public List<InstrumentType> getInstrumentTypes() {
        return instrumentTypeDao.findAll();
    }

    public List<GrantStatus> getGrantStatusCodes() {
        return grantStatusDao.findAll();
    }

    public List<FacilityOrgFunction> getFacilityOrgFunctions() {
        return facilityOrgFunctionDao.findAll();
    }

    public List<FacilityAttribute> getFacilityAttributes() {
        return facilityAttributeDao.findAll();
    }

    public FacilityAttribute getFacilityAttributeByCode(String code){
        return facilityAttributeDao.findByCode(code);
    }

    public FacilityAttribute getFacilityAttributeById(String id){
        return facilityAttributeDao.findById(id);
    }

    public FacilityAttribute saveFacilityAttribute(FacilityAttribute facilityAttribute) {
        return facilityAttributeDao.update(facilityAttribute);
    }

    public FacilityAttribute createFacilityAttribute(FacilityAttribute facilityAttribute){
        return facilityAttributeDao.insert(facilityAttribute);
    }

    public boolean deleteFacilityAttribute(String id){
        facilityAttributeDao.deleteById(id);
        return true;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        String refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;

        switch (refObjectName) {
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = facilityOrgFunctionDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} FacilityOrgFunction(s)", refObjectName, id, count);

                count = facilityAttributeDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} FacilityAttribute(s)", refObjectName, id, count);

                count = dmisIdDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} DmilId(s)", refObjectName, id, count);

                break;
            default:
                logger.warn("no {} case found for switch to update Facility data reference", refObjectName);
                break;
        }
    }

}

