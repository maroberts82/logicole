package logicole.gateway.services.realproperty;

import io.swagger.annotations.Api;
import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimantRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;
import logicole.common.datamodels.space.RoomSummary;
import logicole.common.datamodels.space.Zone;
import logicole.gateway.rest.ExternalRestApi;

import javax.enterprise.context.ApplicationScoped;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.QueryParam;
import java.util.List;

@Api(tags = {"RealPropertyLookup"})
@ApplicationScoped
@Path("/facility")
public class RealPropertyLookupRestApi extends ExternalRestApi<RealPropertyLookupService> {

    @GET
    @Path("/getEpaRegionCodes")
    public List<EpaRegion> getEpaRegionCodes() {
        return service.getEpaRegionCodes();
    }

    @GET
    @Path("/getGsaRegionCodes")
    public List<GsaRegion> getGsaRegionCodes() {
        return service.getGsaRegionCodes();
    }

    @GET
    @Path("/getCommandClaimantCodes")
    public List<CommandClaimant> getCommandClaimantCodes() {
        return service.getCommandClaimantCodes();
    }

    @GET
    @Path("/getCommandClaimantRefs")
    public List<CommandClaimantRef> getCommandClaimantRefs() {
        return service.getCommandClaimantRefs();
    }

    @GET
    @Path("/getMetroStatisticalAreas")
    public List<MetroStatisticalArea> getMetroStatisticalAreas() {
        return service.getMetroStatisticalAreas();
    }

    @GET
    @Path("/getReportingComponents")
    public List<ReportingComponent> getReportingComponents() {
        return service.getReportingComponents();
    }

    @GET
    @Path("/getInstallationOperationalStatusCodes")
    public List<InstallationOperationalStatus> getInstallationOperationalStatusCodes() {
        return service.getInstallationOperationalStatusCodes();
    }

    @GET
    @Path("/getSiteOperationalStatusCodes")
    public List<SiteOperationalStatus> getSiteOperationalStatusCodes() {
        return service.getSiteOperationalStatusCodes();
    }

    @GET
    @Path("/getFacCodes")
    public List<FacCode> getFacCodes() {
        return service.getFacCodes();
    }

    @GET
    @Path("/getAdaComplianceCodes")
    public List<AdaCompliance> getAdaComplianceCodes() {
        return service.getAdaComplianceCodes();
    }

    @GET
    @Path("/getAdaComplianceRefs")
    public List<AdaComplianceRef> getAdaComplianceRefs() {
        return service.getAdaComplianceRefs();
    }

    @GET
    @Path("/getAddressStreetPostDirectionCodes")
    public List<AddressStreetPostDirection> getAddressStreetPostDirectionCodes() {
        return service.getAddressStreetPostDirectionCodes();
    }

    @GET
    @Path("/getAddressStreetTypeCodes")
    public List<AddressStreetType> getAddressStreetTypeCodes() {
        return service.getAddressStreetTypeCodes();
    }

    @GET
    @Path("/getAddressTypeCodes")
    public List<AddressType> getAddressTypeCodes() {
        return service.getAddressTypeCodes();
    }

    @GET
    @Path("/getAllAssetReviewType")
    public List<AssetReviewType> getAllAssetReviewType() {
        return service.getAllAssetReviewType();
    }

    @GET
    @Path("/getConstructionMaterialCodes")
    public List<ConstructionMaterial> getConstructionMaterialCodes() {
        return service.getConstructionMaterialCodes();
    }

    @GET
    @Path("/getConstructionMaterialRefs")
    public List<ConstructionMaterialRef> getConstructionMaterialRefs() {
        return service.getConstructionMaterialRefs();
    }

    @GET
    @Path("/getFunctionalCapabilityCodes")
    public List<FunctionalCapability> getFunctionalCapabilityCodes() {
        return service.getFunctionalCapabilityCodes();
    }

    @GET
    @Path("/getFunctionalCapabilityRefs")
    public List<FunctionalCapabilityRef> getFunctionalCapabilityRefs() {
        return service.getFunctionalCapabilityRefs();
    }

    @GET
    @Path("/getHistoricStatusCodes")
    public List<HistoricStatus> getHistoricStatusCodes() {
        return service.getHistoricStatusCodes();
    }

    @GET
    @Path("/getHistoricStatusRefs")
    public List<HistoricStatusRef> getHistoricStatusRefs() {
        return service.getHistoricStatusRefs();
    }

    @GET
    @Path("/getReimbursableAgreementSupportCodes")
    public List<ReimbursableAgreementSupport> getReimbursableAgreementSupportCodes() {
        return service.getReimbursableAgreementSupportCodes();
    }

    @GET
    @Path("/getReimbursableAgreementSupportCodeRefs")
    public List<ReimbursableAgreementSupportRef> getReimbursableAgreementSupportCodeRefs() {
        return service.getReimbursableAgreementSupportCodeRefs();
    }

    @GET
    @Path("/getRpaInterestTypeCodes")
    public List<RpaInterestType> getRpaInterestTypeCodes() {
        return service.getRpaInterestTypeCodes();
    }

    @GET
    @Path("/getRpaInterestTypeRefs")
    public List<RpaInterestTypeRef> getRpaInterestTypeRefs() {
        return service.getRpaInterestTypeRefs();
    }

    @GET
    @Path("/getRpaOperationalStatusCodes")
    public List<RpaOperationalStatus> getRpaOperationalStatusCodes() {
        return service.getRpaOperationalStatusCodes();
    }

    @GET
    @Path("/getRpaOperationalStatusRefs")
    public List<RpaOperationalStatusRef> getRpaOperationalStatusRefs() {
        return service.getRpaOperationalStatusRefs();
    }

    @GET
    @Path("/getRpaSustainabilityCodes")
    public List<RpaSustainability> getRpaSustainabilityCodes() {
        return service.getRpaSustainabilityCodes();
    }

    @GET
    @Path("/getRpaSustainabilityRefs")
    public List<RpaSustainabilityRef> getRpaSustainabilityRefs() {
        return service.getRpaSustainabilityRefs();
    }

    @GET
    @Path("/getRpaTypeCodes")
    public List<RpaType> getRpaTypeCodes() {
        return service.getRpaTypeCodes();
    }

    @GET
    @Path("/getRpaTypeCodeRefs")
    public List<RpaTypeRef> getRpaTypeCodeRefs() {
        return service.getRpaTypeCodeRefs();
    }

    @GET
    @Path("/getConditionCodes")
    public List<ConditionCode> getConditionCodes() {
        return service.getConditionCodes();
    }

    @GET
    @Path("/getConditionCodeRefs")
    public List<ConditionCodeRef> getConditionCodeRefs() {
        return service.getConditionCodeRefs();
    }

    @GET
    @Path("/getConstructionTypes")
    public List<ConstructionType> getConstructionTypes() {
        return service.getConstructionTypes();
    }

    @GET
    @Path("/getConstructionTypeRefs")
    public List<ConstructionTypeRef> getConstructionTypeRefs() {
        return service.getConstructionTypeRefs();
    }

    @GET
    @Path("/getMeasurementUnits")
    public List<MeasurementUnits> getMeasurementUnits() {
        return service.getMeasurementUnits();
    }

    @GET
    @Path("/getNfpaConstructionTypes")
    public List<NfpaConstructionType> getNfpaConstructionTypes() {
        return service.getNfpaConstructionTypes();
    }

    @GET
    @Path("/getNfpaConstructionTypeRefs")
    public List<NfpaConstructionTypeRef> getNfpaConstructionTypeRefs() {
        return service.getNfpaConstructionTypeRefs();
    }

    @GET
    @Path("/getOccupancyTypes")
    public List<OccupancyType> getOccupancyTypes() {
        return service.getOccupancyTypes();
    }

    @GET
    @Path("/getOccupancyTypeRefs")
    public List<OccupancyTypeRef> getOccupancyTypeRefs() {
        return service.getOccupancyTypeRefs();
    }

    @GET
    @Path("/getRecordTypes")
    public List<RecordType> getRecordTypes() {
        return service.getRecordTypes();
    }

    @GET
    @Path("/getRecordTypeRefs")
    public List<RecordTypeRef> getRecordTypeRefs() {
        return service.getRecordTypeRefs();
    }

    @GET
    @Path("/getFacilityTypes")
    public List<FacilityType> getFacilityTypes() {
        return service.getFacilityTypes();
    }

    @GET
    @Path("/getFacilityTypeRefs")
    public List<FacilityTypeRef> getFacilityTypeRefs() {
        return service.getFacilityTypeRefs();
    }

    @GET
    @Path("/getMeasurementTypes")
    public List<MeasurementType> getMeasurementTypes() {
        return service.getMeasurementTypes();
    }

    @GET
    @Path("/getMeasurementTypeRefs")
    public List<MeasurementTypeRef> getMeasurementTypeRefs() {
        return service.getMeasurementTypeRefs();
    }

    @GET
    @Path("/getMainAccountCodes")
    public List<MainAccountCode> getMainAccountCodes() {
        return service.getMainAccountCodes();
    }

    @GET
    @Path("/getMainAccountCodeRefs")
    public List<MainAccountCodeRef> getMainAccountCodeRefs() {
        return service.getMainAccountCodeRefs();
    }

    @GET
    @Path("/getOrganizationCodes")
    public List<OrganizationCode> getOrganizationCodes() {
        return service.getOrganizationCodes();
    }

    @GET
    @Path("/getOrganizationCodeRefs")
    public List<OrganizationCodeRef> getOrganizationCodeRefs() {
        return service.getOrganizationCodeRefs();
    }

    @GET
    @Path("/getPermitTypes")
    public List<PermitType> getPermitTypes() {
        return service.getPermitTypes();
    }

    @GET
    @Path("/getCategoryCodes")
    public List<CategoryCode> getCategoryCodes() {
        return service.getCategoryCodes();
    }

    @GET
    @Path("/getCategoryCodeById")
    public CategoryCode getCategoryCodeById(@QueryParam("categoryCodeId") String categoryCodeId) {
        return service.getCategoryCodeById(categoryCodeId);
    }

    @POST
    @Path("/getCategoryCodesByIds")
    public List<CategoryCode> getCategoryCodesByIds(List<String> categoryCodeIds) {
        return service.getCategoryCodesByIds(categoryCodeIds);
    }

    @POST
    @Path("/updateInstallationOperationalStatus")
    public InstallationOperationalStatus updateInstallationOperationalStatus(InstallationOperationalStatus status) {
        return service.updateInstallationOperationalStatus(status);
    }

    @POST
    @Path("/updateAssetReviewType")
    public AssetReviewType updateAssetReviewType(AssetReviewType assetReviewType) {
        return service.updateAssetReviewType(assetReviewType);
    }
    @POST
    @Path("/createAssetReviewType")
    public AssetReviewType createAssetReviewType(AssetReviewType assetReviewType) {
        return service.createAssetReviewType(assetReviewType);
    }

    @GET
    @Path("/deleteAssetReviewType")
    public boolean deleteAssetReviewType(@QueryParam("assetReviewTypeId") String assetReviewTypeId) {
        return service.deleteAssetReviewType(assetReviewTypeId);
    }

    @POST
    @Path("/updateCategoryCode")
    public CategoryCode updateCategoryCode(CategoryCode categoryCode) {
        return service.updateCategoryCode(categoryCode);
    }
    @POST
    @Path("/createCategoryCode")
    public CategoryCode createCategoryCode(CategoryCode categoryCode) {
        return service.createCategoryCode(categoryCode);
    }

    @GET
    @Path("/deleteCategoryCode")
    public boolean deleteCategoryCode(@QueryParam("categoryCodeId") String categoryCodeId) {
        return service.deleteCategoryCode(categoryCodeId);
    }

    @POST
    @Path("/updateCommandClaimant")
    public CommandClaimant updateCommandClaimant(CommandClaimant commandClaimant) {
        return service.updateCommandClaimant(commandClaimant);
    }
    @POST
    @Path("/createCommandClaimant")
    public CommandClaimant createCommandClaimant(CommandClaimant commandClaimant) {
        return service.createCommandClaimant(commandClaimant);
    }

    @GET
    @Path("/deleteCommandClaimant")
    public boolean deleteCommandClaimant(@QueryParam("commandClaimantId") String commandClaimantId) {
        return service.deleteCommandClaimant(commandClaimantId);
    }

    @POST
    @Path("/updateConstructionMaterialCode")
    public ConstructionMaterial updateConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        return service.updateConstructionMaterialCode(constructionMaterial);
    }
    @POST
    @Path("/createConstructionMaterialCode")
    public ConstructionMaterial createConstructionMaterialCode(ConstructionMaterial constructionMaterial) {
        return service.createConstructionMaterialCode(constructionMaterial);
    }

    @GET
    @Path("/deleteConstructionMaterialCode")
    public boolean deleteConstructionMaterialCode(@QueryParam("constructionMaterialId") String constructionMaterialId) {
        return service.deleteConstructionMaterialCode(constructionMaterialId);
    }

    @POST
    @Path("/updateFacCode")
    public FacCode updateFacCode(FacCode facCode) {
        return service.updateFacCode(facCode);
    }
    @POST
    @Path("/createFacCode")
    public FacCode createFacCode(FacCode facCode) {
        return service.createFacCode(facCode);
    }

    @GET
    @Path("/deleteFacCode")
    public boolean deleteFacCode(@QueryParam("facCodeId") String facCodeId) {
        return service.deleteFacCode(facCodeId);
    }

    @POST
    @Path("/updateReimbursableAgreementSupport")
    public ReimbursableAgreementSupport updateReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        return service.updateReimbursableAgreementSupport(reimbursableAgreementSupport);
    }
    @POST
    @Path("/createReimbursableAgreementSupport")
    public ReimbursableAgreementSupport createReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport) {
        return service.createReimbursableAgreementSupport(reimbursableAgreementSupport);
    }

    @GET
    @Path("/deleteReimbursableAgreementSupport")
    public boolean deleteReimbursableAgreementSupport(@QueryParam("reimbursableAgreementSupportId") String reimbursableAgreementSupportId) {
        return service.deleteReimbursableAgreementSupport(reimbursableAgreementSupportId);
    }

    @POST
    @Path("/updateRpaInterestType")
    public RpaInterestType updateRpaInterestType(RpaInterestType rpaInterestType) {
        return service.updateRpaInterestType(rpaInterestType);
    }
    @POST
    @Path("/createRpaInterestType")
    public RpaInterestType createRpaInterestType(RpaInterestType rpaInterestType) {
        return service.createRpaInterestType(rpaInterestType);
    }

    @GET
    @Path("/deleteRpaInterestType")
    public boolean deleteRpaInterestType(@QueryParam("rpaInterestTypeId") String rpaInterestTypeId) {
        return service.deleteRpaInterestType(rpaInterestTypeId);
    }

    @POST
    @Path("/updateRpaOperationalStatus")
    public RpaOperationalStatus updateRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        return service.updateRpaOperationalStatus(rpaOperationalStatus);
    }
    @POST
    @Path("/createRpaOperationalStatus")
    public RpaOperationalStatus createRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus) {
        return service.createRpaOperationalStatus(rpaOperationalStatus);
    }

    @GET
    @Path("/deleteRpaOperationalStatus")
    public boolean deleteRpaOperationalStatus(@QueryParam("rpaOperationalStatusId") String rpaOperationalStatusId) {
        return service.deleteRpaOperationalStatus(rpaOperationalStatusId);
    }

    @POST
    @Path("/updateRpaSustainability")
    public RpaSustainability updateRpaSustainability(RpaSustainability rpaSustainability) {
        return service.updateRpaSustainability(rpaSustainability);
    }
    @POST
    @Path("/createRpaSustainability")
    public RpaSustainability createRpaSustainability(RpaSustainability rpaSustainability) {
        return service.createRpaSustainability(rpaSustainability);
    }

    @GET
    @Path("/deleteRpaSustainability")
    public boolean deleteRpaSustainability(@QueryParam("rpaSustainabilityId") String rpaSustainabilityId) {
        return service.deleteRpaSustainability(rpaSustainabilityId);
    }

    @POST
    @Path("/updateRpaType")
    public RpaType updateRpaType(RpaType rpaType) {
        return service.updateRpaType(rpaType);
    }

    @POST
    @Path("/createRpaType")
    public RpaType createRpaType(RpaType rpaType) {
        return service.createRpaType(rpaType);
    }

    @GET
    @Path("/deleteRpaType")
    public boolean deleteRpaType(@QueryParam("rpaTypeId") String rpaTypeId) {
        return service.deleteRpaType(rpaTypeId);
    }

    @GET
    @Path("/getAllDmis")
    public List<DmisId> getAllDmis() {
        return service.getAllDmis();
    }

    @GET
    @Path("/getDmisById")
    public DmisId getDmisById(@QueryParam("id") String id) {
        return service.getDmisById(id);
    }

    @GET
    @Path("/getDmisIdRefs")
    public List<DmisIdRef> getDmisIdRefs() {
        return service.getDmisIdRefs();
    }

    @POST
    @Path("/createDmis")
    public DmisId createDmis(DmisId dmisId) {
        return service.createDmis(dmisId);
    }

    @POST
    @Path("/saveDmis")
    public DmisId saveDmis(DmisId dmisId) {
        return service.saveDmis(dmisId);
    }

    @GET
    @Path("/deleteDmis")
    public boolean deleteDmis(@QueryParam("id") String id) {
        return service.deleteDmis(id);
    }

    @GET
    @Path("/getInstrumentTypes")
    public List<InstrumentType> getInstrumentTypes() {
        return service.getInstrumentTypes();
    }

    @GET
    @Path("/getInstrumentTypeRefs")
    public List<InstrumentTypeRef> getInstrumentTypeRefs() {
        return service.getInstrumentTypeRefs();
    }

    @GET
    @Path("/getGrantAuthorityTypeCodes")
    public List<GrantAuthorityType> getGrantAuthorityTypeCodes() {
        return service.getGrantAuthorityTypeCodes();
    }

    @GET
    @Path("/getGrantAuthorityTypeCodeRefs")
    public List<GrantAuthorityTypeRef> getGrantAuthorityTypeCodeRefs() {
        return service.getGrantAuthorityTypeCodeRefs();
    }

    @GET
    @Path("/getGrantCapitalLeaseCriteriaCodes")
    public List<GrantCapitalLeaseCriteria> getGrantCapitalLeaseCriteriaCodes() {
        return service.getGrantCapitalLeaseCriteriaCodes();
    }

    @GET
    @Path("/getGrantCapitalLeaseCriteriaCodeRefs")
    public List<GrantCapitalLeaseCriteriaRef> getGrantCapitalLeaseCriteriaCodeRefs() {
        return service.getGrantCapitalLeaseCriteriaCodeRefs();
    }

    @GET
    @Path("/getGrantStatusCodes")
    public List<GrantStatus> getGrantStatusCodes() {
        return service.getGrantStatusCodes();
    }

    @GET
    @Path("/getGrantStatusCodeRefs")
    public List<GrantStatusRef> getGrantStatusCodeRefs() {
        return service.getGrantStatusCodeRefs();
    }

    @GET
    @Path("/getFacilityOrgFunctions")
    public List<FacilityOrgFunction> getFacilityOrgFunctions() {
        return service.getFacilityOrgFunctions();
    }

    @GET
    @Path("/getFacilityOrgFunctionRefs")
    public List<FacilityOrgFunctionRef> getFacilityOrgFunctionRefs() {
        return service.getFacilityOrgFunctionRefs();
    }

    @GET
    @Path("/getFacilityAttributes")
    public List<FacilityAttribute> getFacilityAttributes() {
        return service.getFacilityAttributes();
    }

    @GET
    @Path("/getFacilityAttributeRefs")
    public List<FacilityAttributeRef> getFacilityAttributeRefs() {
        return service.getFacilityAttributeRefs();
    }

    @POST
    @Path("/createFacilityAttribute")
    public FacilityAttribute createFacilityAttribute(FacilityAttribute facilityAttribute) {
        return service.createFacilityAttribute(facilityAttribute);
    }

    @POST
    @Path("/saveFacilityAttribute")
    public FacilityAttribute saveFacilityAttribute(FacilityAttribute facilityAttribute) {
        return service.saveFacilityAttribute(facilityAttribute);
    }

    @GET
    @Path("/deleteFacilityAttribute")
    public boolean deleteFacilityAttribute(@QueryParam("id") String id) {
        return service.deleteFacilityAttribute(id);
    }

}
