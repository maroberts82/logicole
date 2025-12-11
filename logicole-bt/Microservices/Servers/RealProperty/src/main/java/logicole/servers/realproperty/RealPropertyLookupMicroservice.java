package logicole.servers.realproperty;

import logicole.apis.realproperty.IRealPropertyLookupMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;
import logicole.common.servers.servers.Microservice;
import logicole.servers.realproperty.business.LookUpDataManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class RealPropertyLookupMicroservice extends Microservice implements IRealPropertyLookupMicroserviceApi {
    @Inject
    private LookUpDataManager lookUpDataManager;

    public RealPropertyLookupMicroservice() {
        super("Real Property Lookup");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = lookUpDataManager;
    }

    @Override
    public List<EpaRegion> getEpaRegionCodes() {
        return lookUpDataManager.getEpaRegionCodes();
    }

    @Override
    public List<GsaRegion> getGsaRegionCodes() {
        return lookUpDataManager.getGsaRegionCodes();
    }

    @Override
    public List<CommandClaimant> getCommandClaimantCodes() {
        return lookUpDataManager.getCommandClaimantCodes();
    }

    @Override
    public List<MetroStatisticalArea> getMetroStatisticalAreas() {
        return lookUpDataManager.getMetroStatisticalAreas();
    }

    @Override
    public List<ReportingComponent> getReportingComponents() {
        return lookUpDataManager.getReportingComponents();
    }

    @Override
    public List<InstallationOperationalStatus> getInstallationOperationalStatusCodes() {
        return lookUpDataManager.getInstallationOperationalStatusCodes();
    }

    @Override
    public List<SiteOperationalStatus> getSiteOperationalStatusCodes() {
        return lookUpDataManager.getSiteOperationalStatusCodes();
    }

    @Override
    public List<FacCode> getFacCodes() {
        return lookUpDataManager.getFacCodes();
    }

    @Override
    public List<MainAccountCode> getMainAccountCodes() {
        return lookUpDataManager.getMainAccountCodes();
    }

    @Override
    public List<OrganizationCode> getOrganizationCodes() {
        return lookUpDataManager.getOrganizationCodes();
    }

    @Override
    public List<PermitType> getPermitTypes() {
        return lookUpDataManager.getPermitTypes();
    }

    @Override
    public List<CategoryCode> getCategoryCodes() {
        return lookUpDataManager.getCategoryCodes();
    }

    @Override
    public CategoryCode getCategoryCodeById(@QueryParam("categoryCodeId") String categoryCodeId) {
        return lookUpDataManager.getCategoryCodeById(categoryCodeId);
    }

    @Override
    public List<CategoryCode> getCategoryCodesByIds(List<String> categoryCodeIds) {
        return lookUpDataManager.getCategoryCodesByIds(categoryCodeIds);
    }

    // RPIR Managed Facility Tables

    @Override
    public List<AdaCompliance> getAdaComplianceCodes() {
        return lookUpDataManager.getAdaComplianceCodes();
    }

    @Override
    public List<AddressStreetPostDirection> getAddressStreetPostDirectionCodes() {
        return lookUpDataManager.getAddressStreetPostDirectionCodes();
    }

    @Override
    public List<AddressStreetType> getAddressStreetTypeCodes() {
        return lookUpDataManager.getAddressStreetTypeCodes();
    }

    @Override
    public List<AddressType> getAddressTypeCodes() {
        return lookUpDataManager.getAddressTypeCodes();
    }

    @Override
    public List<ConstructionMaterial> getConstructionMaterialCodes() {
        return lookUpDataManager.getConstructionMaterialCodes();
    }

    @Override
    public List<FunctionalCapability> getFunctionalCapabilityCodes() {
        return lookUpDataManager.getFunctionalCapabilityCodes();
    }

    @Override
    public List<HistoricStatus> getHistoricStatusCodes() {
        return lookUpDataManager.getHistoricStatusCodes();
    }

    @Override
    public List<ReimbursableAgreementSupport> getReimbursableAgreementSupportCodes() {
        return lookUpDataManager.getReimbursableAgreementSupportCodes();
    }

    @Override
    public List<RpaInterestType> getRpaInterestTypeCodes() {
        return lookUpDataManager.getRpaInterestTypeCodes();
    }

    @Override
    public List<RpaOperationalStatus> getRpaOperationalStatusCodes() {
        return lookUpDataManager.getRpaOperationalStatusCodes();
    }

    @Override
    public List<RpaSustainability> getRpaSustainabilityCodes() {
        return lookUpDataManager.getRpaSustainabilityCodes();
    }

    @Override
    public List<RpaType> getRpaTypeCodes() {
        return lookUpDataManager.getRpaTypeCodes();
    }

    // DHA Service Managed Tables

    @Override
    public List<ConditionCode> getConditionCodes() {
        return lookUpDataManager.getConditionCodes();
    }

    @Override
    public List<ConstructionType> getConstructionTypes() {
        return lookUpDataManager.getConstructionTypes();
    }

    @Override
    public List<MeasurementUnits> getMeasurementUnits() {
        return lookUpDataManager.getMeasurementUnits();
    }

    @Override
    public List<NfpaConstructionType> getNfpaConstructionTypes() {
        return lookUpDataManager.getNfpaConstructionTypes();
    }

    @Override
    public List<OccupancyType> getOccupancyTypes() {
        return lookUpDataManager.getOccupancyTypes();
    }

    @Override
    public List<RecordType> getRecordTypes() {
        return lookUpDataManager.getRecordTypes();
    }

    @Override
    public List<FacilityType> getFacilityTypes() {
        return lookUpDataManager.getFacilityTypes();
    }

    @Override
    public List<MeasurementType> getMeasurementTypes() {
        return lookUpDataManager.getMeasurementTypes();
    }

    @Override
    public List<AssetReviewType> getAllAssetReviewType() {
        return lookUpDataManager.getAllAssetReviewType();
    }

    @Override
    public InstallationOperationalStatus updateInstallationOperationalStatus(InstallationOperationalStatus status) {
        return lookUpDataManager.updateInstallationOperationalStatus(status);
    }

    @Override
    public AssetReviewType getAssetReviewTypeById(String assetReviewTypeId) {
        return lookUpDataManager.getAssetReviewTypeById(assetReviewTypeId);
    }

    @Override
    public AssetReviewType getAssetReviewTypeByCode(String code) {
        return lookUpDataManager.getAssetReviewTypeByCode(code);
    }

    @Override
    public AssetReviewType updateAssetReviewType(AssetReviewType assetReviewType) {
        return lookUpDataManager.updateAssetReviewType(assetReviewType);
    }

    @Override
    public AssetReviewType createAssetReviewType(AssetReviewType assetReviewType) {
        return lookUpDataManager.createAssetReviewType(assetReviewType);
    }

    @Override
    public boolean deleteAssetReviewType(String assetReviewTypeId) {
        return lookUpDataManager.deleteAssetReviewType(assetReviewTypeId);
    }

    @Override
    public CategoryCode getCategoryCodeByCodeAndAgency(String code, String agency) {
        return lookUpDataManager.getCategoryCodeByCodeAndAgency(code, agency);
    }

    @Override
    public CategoryCode updateCategoryCode(CategoryCode categoryCode) {
        return lookUpDataManager.updateCategoryCode(categoryCode);
    }

    @Override
    public CategoryCode createCategoryCode(CategoryCode categoryCode) {
        return lookUpDataManager.createCategoryCode(categoryCode);
    }

    @Override
    public boolean deleteCategoryCode(String categoryCodeId) {
        return lookUpDataManager.deleteCategoryCode(categoryCodeId);
    }

    @Override
    public CommandClaimant getCommandClaimantById(String commandClaimantId) {
        return lookUpDataManager.getCommandClaimantById(commandClaimantId);
    }

    @Override
    public CommandClaimant getCommandClaimantByCode(String code) {
        return lookUpDataManager.getCommandClaimantByCode(code);
    }

    @Override
    public CommandClaimant updateCommandClaimant(CommandClaimant commandClaimant) {
        return lookUpDataManager.updateCommandClaimant(commandClaimant);
    }

    @Override
    public CommandClaimant createCommandClaimant(CommandClaimant commandClaimant) {
        return lookUpDataManager.createCommandClaimant(commandClaimant);
    }

    @Override
    public CategoryCode getCategoryCodeByCode(String categoryCode, String categoryCodeServiceAgency) {
        return lookUpDataManager.getCategoryCodeByService(categoryCode, categoryCodeServiceAgency);
    }

    @Override
    public boolean deleteCommandClaimant(String commandClaimantId) {
        return lookUpDataManager.deleteCommandClaimant(commandClaimantId);
    }

    @Override
    public ConstructionMaterial getConstructionMaterialById(String constructionMaterialId) {
        return lookUpDataManager.getConstructionMaterialById(constructionMaterialId);
    }

    @Override
    public ConstructionMaterial getConstructionMaterialByCode(String code) {
        return lookUpDataManager.getConstructionMaterialByCode(code);
    }

    @Override
    public ConstructionMaterial updateConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        return lookUpDataManager.updateConstructionMaterialCode(constructionMaterial);
    }

    @Override
    public ConstructionMaterial createConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        return lookUpDataManager.createConstructionMaterialCode(constructionMaterial);
    }

    @Override
    public boolean deleteConstructionMaterialCode(String constructionMaterialId) {
        return lookUpDataManager.deleteConstructionMaterialCode(constructionMaterialId);
    }

    @Override
    public FacCode getFacCodeById(String facCodeId) {
        return lookUpDataManager.getFacCodeById(facCodeId);
    }

    @Override
    public FacCode getFacCodeByCode(String code) {
        return lookUpDataManager.getFacCodeByCode(code);
    }

    @Override
    public FacCode updateFacCode(FacCode facCode) {
        return lookUpDataManager.updateFacCode(facCode);
    }

    @Override
    public FacCode createFacCode(FacCode facCode) {
        return lookUpDataManager.createFacCode(facCode);
    }

    @Override
    public boolean deleteFacCode(String facCodeId) {
        return lookUpDataManager.deleteFacCode(facCodeId);
    }

    @Override
    public ReimbursableAgreementSupport getReimbursableAgreementSupportById(String reimbursableAgreementSupportId) {
        return lookUpDataManager.getReimbursableAgreementSupportById(reimbursableAgreementSupportId);
    }

    @Override
    public ReimbursableAgreementSupport getReimbursableAgreementSupportByCode(String code) {
        return lookUpDataManager.getReimbursableAgreementSupportByCode(code);
    }

    @Override
    public ReimbursableAgreementSupport updateReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        return lookUpDataManager.updateReimbursableAgreementSupport(reimbursableAgreementSupport);
    }

    @Override
    public ReimbursableAgreementSupport createReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        return lookUpDataManager.createReimbursableAgreementSupport(reimbursableAgreementSupport);
    }

    @Override
    public boolean deleteReimbursableAgreementSupport(String reimbursableAgreementSupportId) {
        return lookUpDataManager.deleteReimbursableAgreementSupport(reimbursableAgreementSupportId);
    }

    @Override
    public RpaInterestType getRpaInterestTypeById(String rpaInterestTypeId) {
        return lookUpDataManager.getRpaInterestTypeById(rpaInterestTypeId);
    }

    @Override
    public RpaInterestType getRpaInterestTypeByCode(String code) {
        return lookUpDataManager.getRpaInterestTypeByCode(code);
    }

    @Override
    public RpaInterestType updateRpaInterestType(RpaInterestType rpaInterestType) {
        return lookUpDataManager.updateRpaInterestType(rpaInterestType);
    }

    @Override
    public RpaInterestType createRpaInterestType(RpaInterestType rpaInterestType) {
        return lookUpDataManager.createRpaInterestType(rpaInterestType);
    }

    @Override
    public boolean deleteRpaInterestType(String rpaInterestTypeId) {
        return lookUpDataManager.deleteRpaInterestType(rpaInterestTypeId);
    }

    @Override
    public RpaOperationalStatus getRpaOperationalStatusById(String rpaOperationalStatusId) {
        return lookUpDataManager.getRpaOperationalStatusById(rpaOperationalStatusId);
    }

    @Override
    public RpaOperationalStatus getRpaOperationalStatusByCode(String code) {
        return lookUpDataManager.getRpaOperationalStatusByCode(code);
    }

    @Override
    public RpaOperationalStatus updateRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        return lookUpDataManager.updateRpaOperationalStatus(rpaOperationalStatus);
    }

    @Override
    public RpaOperationalStatus createRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        return lookUpDataManager.createRpaOperationalStatus(rpaOperationalStatus);
    }

    @Override
    public boolean deleteRpaOperationalStatus(String rpaOperationalStatusId) {
        return lookUpDataManager.deleteRpaOperationalStatus(rpaOperationalStatusId);
    }

    @Override
    public RpaSustainability getRpaSustainabilityById(String rpaSustainabilityId) {
        return lookUpDataManager.getRpaSustainabilityById(rpaSustainabilityId);
    }

    @Override
    public RpaSustainability getRpaSustainabilityByCode(String code) {
        return lookUpDataManager.getRpaSustainabilityByCode(code);
    }

    @Override
    public RpaSustainability updateRpaSustainability(RpaSustainability rpaSustainability) {
        return lookUpDataManager.updateRpaSustainability(rpaSustainability);
    }

    @Override
    public RpaSustainability createRpaSustainability(RpaSustainability rpaSustainability) {
        return lookUpDataManager.createRpaSustainability(rpaSustainability);
    }

    @Override
    public boolean deleteRpaSustainability(String rpaSustainabilityId) {
        return lookUpDataManager.deleteRpaSustainability(rpaSustainabilityId);
    }

    @Override
    public RpaType getRpaTypeById(String rpaTypeId) {
        return lookUpDataManager.getRpaTypeById(rpaTypeId);
    }

    @Override
    public RpaType getRpaTypeByCode(String code) {
        return lookUpDataManager.getRpaTypeByCode(code);
    }

    @Override
    public RpaType updateRpaType(RpaType rpaType) {
        return lookUpDataManager.updateRpaType(rpaType);
    }

    @Override
    public RpaType createRpaType(RpaType rpaType) {
        return lookUpDataManager.createRpaType(rpaType);
    }

    @Override
    public boolean deleteRpaType(String rpaTypeId) {
        return lookUpDataManager.deleteRpaType(rpaTypeId);
    }

    @Override
    public List<DmisId> getAllDmis() {
        return lookUpDataManager.getAllDmis();
    }

    @Override
    public DmisId getDmisById(String id) {
        return lookUpDataManager.getDmisById(id);
    }

    @Override
    public DmisId getDmisByDmisId(String code) {
        return lookUpDataManager.getDmisByDmisId(code);
    }

    @Override
    public DmisId createDmis(DmisId dmisId) {
        return lookUpDataManager.createDmis(dmisId);
    }

    @Override
    public DmisId saveDmis(DmisId dmisId) {
        return lookUpDataManager.saveDmis(dmisId);
    }

    @Override
    public boolean deleteDmis(String id) {
        return lookUpDataManager.deleteDmis(id);
    }

    @Override
    public List<GrantAuthorityType> getGrantAuthorityTypeCodes() {
        return lookUpDataManager.getGrantAuthorityTypeCodes();
    }

    @Override
    public List<GrantCapitalLeaseCriteria> getGrantCapitalLeaseCriteriaCodes() {
        return lookUpDataManager.getGrantCapitalLeaseCriteriaCodes();
    }

    @Override
    public List<InstrumentType> getInstrumentTypes() {
        return lookUpDataManager.getInstrumentTypes();
    }

    @Override
    public List<GrantStatus> getGrantStatusCodes() {
        return lookUpDataManager.getGrantStatusCodes();
    }

    @Override
    public List<FacilityOrgFunction> getFacilityOrgFunctions() {
        return lookUpDataManager.getFacilityOrgFunctions();
    }

    @Override
    public FacilityAttribute getFacilityAttributeByCode(String code){
        return lookUpDataManager.getFacilityAttributeByCode(code);
    }
    @Override
    public FacilityAttribute getFacilityAttributeById(String id){
        return lookUpDataManager.getFacilityAttributeById(id);
    }

    @Override
    public List<FacilityAttribute> getFacilityAttributes() {
        return lookUpDataManager.getFacilityAttributes();
    }

    @Override
    public FacilityAttribute saveFacilityAttribute(FacilityAttribute facilityAttribute) {
        return lookUpDataManager.saveFacilityAttribute(facilityAttribute);
    }
    @Override
    public FacilityAttribute createFacilityAttribute(FacilityAttribute requirementWorkMethod){
        return lookUpDataManager.createFacilityAttribute(requirementWorkMethod);
    }
    @Override
    public boolean deleteFacilityAttribute(String id){
        return lookUpDataManager.deleteFacilityAttribute(id);
    }

}
