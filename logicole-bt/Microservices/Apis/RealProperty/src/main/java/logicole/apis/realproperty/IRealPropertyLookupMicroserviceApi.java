package logicole.apis.realproperty;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.realproperty.address.AddressStreetPostDirection;
import logicole.common.datamodels.realproperty.address.AddressStreetType;
import logicole.common.datamodels.realproperty.address.AddressType;
import logicole.common.datamodels.realproperty.lookupdata.CommandClaimant;
import logicole.common.datamodels.realproperty.lookupdata.facility.*;
import logicole.common.datamodels.realproperty.lookupdata.installation.*;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/lookup")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IRealPropertyLookupMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getEpaRegionCodes")
    List<EpaRegion> getEpaRegionCodes();

    @GET
    @Path("/getGsaRegionCodes")
    List<GsaRegion> getGsaRegionCodes();

    @GET
    @Path("/getCommandClaimantCodes")
    List<CommandClaimant> getCommandClaimantCodes();

    @GET
    @Path("/getMetroStatisticalAreas")
    List<MetroStatisticalArea> getMetroStatisticalAreas();

    @GET
    @Path("/getReportingComponents")
    List<ReportingComponent> getReportingComponents();

    @GET
    @Path("/getInstallationOperationalStatusCodes")
    List<InstallationOperationalStatus> getInstallationOperationalStatusCodes();

    @GET
    @Path("/getSiteOperationalStatusCodes")
    List<SiteOperationalStatus> getSiteOperationalStatusCodes();

    @GET
    @Path("/getFacCodes")
    List<FacCode> getFacCodes();

    @GET
    @Path("/getMainAccountCodes")
    List<MainAccountCode> getMainAccountCodes();

    @GET
    @Path("/getOrganizationCodes")
    List<OrganizationCode> getOrganizationCodes();

    @GET
    @Path("/getPermitTypes")
    List<PermitType> getPermitTypes();

    @GET
    @Path("/getCategoryCodes")
    List<CategoryCode> getCategoryCodes();

    @GET
    @Path("/getCategoryCodeById")
    CategoryCode getCategoryCodeById(@QueryParam("categoryCodeId") String categoryCodeId);

    @POST
    @Path("/getCategoryCodesByIds")
    List<CategoryCode> getCategoryCodesByIds(List<String> categoryCodeIds);

    @POST
    @Path("/updateInstallationOperationalStatus")
    InstallationOperationalStatus updateInstallationOperationalStatus(InstallationOperationalStatus status);

    // RPIR Managed Facility Tables

    @GET
    @Path("/getAdaComplianceCodes")
    List<AdaCompliance> getAdaComplianceCodes();

    @GET
    @Path("/getAddressStreetPostDirectionCodes")
    List<AddressStreetPostDirection> getAddressStreetPostDirectionCodes();

    @GET
    @Path("/getAddressStreetTypeCodes")
    List<AddressStreetType> getAddressStreetTypeCodes();

    @GET
    @Path("/getAddressTypeCodes")
    List<AddressType> getAddressTypeCodes();

    @GET
    @Path("/getConstructionMaterialCodes")
    List<ConstructionMaterial> getConstructionMaterialCodes();

    @GET
    @Path("/getFunctionalCapabilityCodes")
    List<FunctionalCapability> getFunctionalCapabilityCodes();

    @GET
    @Path("/getHistoricStatusCodes")
    List<HistoricStatus> getHistoricStatusCodes();

    @GET
    @Path("/getReimbursableAgreementSupportCodes")
    List<ReimbursableAgreementSupport> getReimbursableAgreementSupportCodes();

    @GET
    @Path("/getRpaInterestTypeCodes")
    List<RpaInterestType> getRpaInterestTypeCodes();

    @GET
    @Path("/getRpaOperationalStatusCodes")
    List<RpaOperationalStatus> getRpaOperationalStatusCodes();

    @GET
    @Path("/getRpaSustainabilityCodes")
    List<RpaSustainability> getRpaSustainabilityCodes();

    @GET
    @Path("/getRpaTypeCodes")
    List<RpaType> getRpaTypeCodes();

    // DHA-Service Managed Tables

    @GET
    @Path("/getConditionCodes")
    List<ConditionCode> getConditionCodes();

    @GET
    @Path("/getConstructionTypes")
    List<ConstructionType> getConstructionTypes();

    @GET
    @Path("/getMeasurementUnits")
    List<MeasurementUnits> getMeasurementUnits();

    @GET
    @Path("/getNfpaConstructionTypes")
    List<NfpaConstructionType> getNfpaConstructionTypes();

    @GET
    @Path("/getOccupancyTypes")
    List<OccupancyType> getOccupancyTypes();

    @GET
    @Path("/getRecordTypes")
    List<RecordType> getRecordTypes();

    @GET
    @Path("/getFacilityTypes")
    List<FacilityType> getFacilityTypes();

    @GET
    @Path("/getMeasurementTypes")
    List<MeasurementType> getMeasurementTypes();

    @GET
    @Path("/getAllAssetReviewType")
    List<AssetReviewType> getAllAssetReviewType();

    @GET
    @Path("/getCategoryCodeByCode")
    CategoryCode getCategoryCodeByCode(@QueryParam("categoryCode") String categoryCode, @QueryParam("categoryCodeServiceAgency") String categoryCodeServiceAgency);

    @GET
    @Path("/getAssetReviewTypeById")
    AssetReviewType getAssetReviewTypeById(@QueryParam("assetReviewTypeId") String assetReviewTypeId);

    @GET
    @Path("/getAssetReviewTypeByCode")
    AssetReviewType getAssetReviewTypeByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateAssetReviewType")
    AssetReviewType updateAssetReviewType(AssetReviewType assetReviewType);

    @POST
    @Path("/createAssetReviewType")
    AssetReviewType createAssetReviewType(AssetReviewType assetReviewType);

    @GET
    @Path("/deleteAssetReviewType")
    boolean deleteAssetReviewType(@QueryParam("assetReviewTypeId") String assetReviewTypeId);

    @GET
    @Path("/getCategoryCodeByCodeAndAgency")
    CategoryCode getCategoryCodeByCodeAndAgency(@QueryParam("code") String code, @QueryParam("agency") String agency);

    @POST
    @Path("/updateCategoryCode")
    CategoryCode updateCategoryCode(CategoryCode categoryCode);

    @POST
    @Path("/createCategoryCode")
    CategoryCode createCategoryCode(CategoryCode categoryCode);

    @GET
    @Path("/deleteCategoryCode")
    boolean deleteCategoryCode(@QueryParam("categoryCodeId") String categoryCodeId);

    @GET
    @Path("/getCommandClaimantById")
    CommandClaimant getCommandClaimantById(@QueryParam("commandClaimantId") String commandClaimantId);

    @GET
    @Path("/getCommandClaimantByCode")
    CommandClaimant getCommandClaimantByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateCommandClaimant")
    CommandClaimant updateCommandClaimant(CommandClaimant commandClaimant);

    @POST
    @Path("/createCommandClaimant")
    CommandClaimant createCommandClaimant(CommandClaimant commandClaimant);

    @GET
    @Path("/deleteCommandClaimant")
    boolean deleteCommandClaimant(@QueryParam("commandClaimantId") String commandClaimantId);

    @GET
    @Path("/getConstructionMaterialById")
    ConstructionMaterial getConstructionMaterialById(@QueryParam("constructionMaterialId") String constructionMaterialId);

    @GET
    @Path("/getConstructionMaterialByCode")
    ConstructionMaterial getConstructionMaterialByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateConstructionMaterialCode")
    ConstructionMaterial updateConstructionMaterialCode(ConstructionMaterial constructionMaterial);

    @POST
    @Path("/createConstructionMaterialCode")
    ConstructionMaterial createConstructionMaterialCode(ConstructionMaterial constructionMaterial);

    @GET
    @Path("/deleteConstructionMaterialCodeById")
    boolean deleteConstructionMaterialCode(@QueryParam("constructionMaterialId") String constructionMaterialId);

    @GET
    @Path("/getFacCodeById")
    FacCode getFacCodeById(@QueryParam("facCodeId") String facCodeId);

    @GET
    @Path("/getFacCodeByCode")
    FacCode getFacCodeByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateFacCode")
    FacCode updateFacCode(FacCode facCode);

    @POST
    @Path("/createFacCode")
    FacCode createFacCode(FacCode facCode);

    @GET
    @Path("/deleteFacCode")
    boolean deleteFacCode(@QueryParam("facCodeId") String facCodeId);

    @GET
    @Path("/getReimbursableAgreementSupportById")
    ReimbursableAgreementSupport getReimbursableAgreementSupportById(@QueryParam("reimbursableAgreementSupportId") String reimbursableAgreementSupportId);

    @GET
    @Path("/getReimbursableAgreementSupportByCode")
    ReimbursableAgreementSupport getReimbursableAgreementSupportByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateReimbursableAgreementSupport")
    ReimbursableAgreementSupport updateReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport);

    @POST
    @Path("/createReimbursableAgreementSupport")
    ReimbursableAgreementSupport createReimbursableAgreementSupport(ReimbursableAgreementSupport reimbursableAgreementSupport);

    @GET
    @Path("/deleteReimbursableAgreementSupport")
    boolean deleteReimbursableAgreementSupport(@QueryParam("reimbursableAgreementSupportId") String reimbursableAgreementSupportId);

    @GET
    @Path("/getRpaInterestTypeById")
    RpaInterestType getRpaInterestTypeById(@QueryParam("rpaInterestTypeId") String rpaInterestTypeId);

    @GET
    @Path("/getRpaInterestTypeByCode")
    RpaInterestType getRpaInterestTypeByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateRpaInterestType")
    RpaInterestType updateRpaInterestType(RpaInterestType rpaInterestType);

    @POST
    @Path("/createRpaInterestType")
    RpaInterestType createRpaInterestType(RpaInterestType rpaInterestType);

    @GET
    @Path("/deleteRpaInterestType")
    boolean deleteRpaInterestType(@QueryParam("rpaInterestTypeId") String rpaInterestTypeId);

    @GET
    @Path("/getRpaOperationalStatusById")
    RpaOperationalStatus getRpaOperationalStatusById(@QueryParam("rpaOperationalStatusId") String rpaOperationalStatusId);

    @GET
    @Path("/getRpaOperationalStatusByCode")
    RpaOperationalStatus getRpaOperationalStatusByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateRpaOperationalStatus")
    RpaOperationalStatus updateRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus);

    @POST
    @Path("/createRpaOperationalStatus")
    RpaOperationalStatus createRpaOperationalStatus(RpaOperationalStatus rpaOperationalStatus);

    @GET
    @Path("/deleteRpaOperationalStatus")
    boolean deleteRpaOperationalStatus(@QueryParam("rpaOperationalStatusId") String rpaOperationalStatusId);

    @GET
    @Path("/getRpaSustainabilityById")
    RpaSustainability getRpaSustainabilityById(@QueryParam("rpaSustainabilityId") String rpaSustainabilityId);

    @GET
    @Path("/getRpaSustainabilityByCode")
    RpaSustainability getRpaSustainabilityByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateRpaSustainability")
    RpaSustainability updateRpaSustainability(RpaSustainability rpaSustainability);

    @POST
    @Path("/createRpaSustainability")
    RpaSustainability createRpaSustainability(RpaSustainability rpaSustainability);

    @GET
    @Path("/deleteRpaSustainability")
    boolean deleteRpaSustainability(@QueryParam("rpaSustainabilityId") String rpaSustainabilityId);

    @GET
    @Path("/getRpaTypeById")
    RpaType getRpaTypeById(@QueryParam("rpaTypeId") String rpaTypeId);

    @GET
    @Path("/getRpaTypeByCode")
    RpaType getRpaTypeByCode(@QueryParam("code") String code);

    @POST
    @Path("/updateRpaType")
    RpaType updateRpaType(RpaType rpaType);

    @POST
    @Path("/createRpaType")
    RpaType createRpaType(RpaType rpaType);

    @GET
    @Path("/deleteRpaType")
    boolean deleteRpaType(@QueryParam("rpaTypeId") String rpaTypeId);

    @GET
    @Path("/getAllDmis")
    List<DmisId> getAllDmis();

    @GET
    @Path("/getDmisById")
    DmisId getDmisById(@QueryParam("id") String id);

    @GET
    @Path("/getDmisByDmisId")
    DmisId getDmisByDmisId(@QueryParam("dmisId") String dmisId);

    @POST
    @Path("/createDmis")
    DmisId createDmis(DmisId dmisId);

    @POST
    @Path("/saveDmis")
    DmisId saveDmis(DmisId dmisId);

    @GET
    @Path("/deleteDmis")
    boolean deleteDmis(@QueryParam("id") String id);

    @GET
    @Path("/getInstrumentTypes")
    List<InstrumentType> getInstrumentTypes();

    @GET
    @Path("/getGrantAuthorityTypeCodes")
    List<GrantAuthorityType> getGrantAuthorityTypeCodes();

    @GET
    @Path("/getGrantCapitalLeaseCriteriaCodes")
    List<GrantCapitalLeaseCriteria> getGrantCapitalLeaseCriteriaCodes();

    @GET
    @Path("/getGrantStatusCodes")
    List<GrantStatus> getGrantStatusCodes();

    @GET
    @Path("/getFacilityOrgFunctions")
    List<FacilityOrgFunction> getFacilityOrgFunctions();

    @GET
    @Path("/getFacilityAttributeByCode")
    FacilityAttribute getFacilityAttributeByCode(@QueryParam("code") String code);

    @GET
    @Path("/getFacilityAttributeById")
    FacilityAttribute getFacilityAttributeById(@QueryParam("Id") String id);

    @GET
    @Path("/getFacilityAttributes")
    List<FacilityAttribute> getFacilityAttributes();

    @POST
    @Path("/saveFacilityAttribute")
    FacilityAttribute saveFacilityAttribute(FacilityAttribute facilityAttribute) ;

    @POST
    @Path("/createFacilityAttribute")
    FacilityAttribute createFacilityAttribute(FacilityAttribute facilityAttribute);

    @GET
    @Path("/deleteFacilityAttribute")
    boolean deleteFacilityAttribute(@QueryParam("FacilityAttributeId") String id);

}
