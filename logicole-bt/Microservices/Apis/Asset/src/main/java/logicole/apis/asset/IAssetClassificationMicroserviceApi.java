package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.Accountability;
import logicole.common.datamodels.asset.classification.AssemblyCategory;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.ClassificationRequestDashboardInfo;
import logicole.common.datamodels.asset.classification.Consultant;
import logicole.common.datamodels.asset.classification.FacilitySubsystem;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.classification.FacilitySystem;
import logicole.common.datamodels.asset.classification.FacilitySystemRef;
import logicole.common.datamodels.asset.classification.FederalSupplyClassRef;
import logicole.common.datamodels.asset.classification.Manufacturer;
import logicole.common.datamodels.asset.classification.ManufacturerContact;
import logicole.common.datamodels.asset.classification.ManufacturerRef;
import logicole.common.datamodels.asset.classification.ManufacturerRequest;
import logicole.common.datamodels.asset.classification.Modality;
import logicole.common.datamodels.asset.classification.ModalityDTO;
import logicole.common.datamodels.asset.classification.ModalityRef;
import logicole.common.datamodels.asset.classification.Nomenclature;
import logicole.common.datamodels.asset.classification.NomenclatureClassNameRef;
import logicole.common.datamodels.asset.classification.NomenclatureForDropdown;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.asset.classification.NomenclatureRequest;
import logicole.common.datamodels.asset.classification.RiskLevel;
import logicole.common.datamodels.asset.classification.Specialty;
import logicole.common.datamodels.asset.classification.Vendor;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.UserProfileRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.Consumes;
import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.QueryParam;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Path("/classification")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetClassificationMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getFacilitySystemById")
    FacilitySystem getFacilitySystemById(@QueryParam("id") String id);

    @GET
    @Path("/getAllActiveFacilitySystems")
    List<FacilitySystem> getAllActiveFacilitySystems();

    @GET
    @Path("/getFacilitySubsystemForFacility")
    List<FacilitySubsystem> getFacilitySubsystemForFacilitySystem(@QueryParam("facilitySystemCode") String facilitySystemCode);

    @GET
    @Path("/getFacilitySubsystemById")
    FacilitySubsystem getFacilitySubsystemById(@QueryParam("id") String id);

    @GET
    @Path("/getAssemblyCategoryById")
    AssemblyCategory getAssemblyCategoryById(@QueryParam("id") String id);

    @POST
    @Path("/loadNomenclature")
    void loadNomenclature(Nomenclature nomenclature);

    @GET
    @Path("/deleteNomenclature")
    void deleteNomenclature(@NotNull @QueryParam("nomenclatureId") String nomenclatureId);

    @GET
    @Path("/getAssemblyCategoriesForFacilitySubsystem")
    List<AssemblyCategory> getAssemblyCategoriesForFacilitySubsystem(@QueryParam("facilitySubsystemCode") String facilitySubsystemCode);

    @GET
    @Path("/getConsultantSearchEngine")
    ESearchEngine getConsultantSearchEngine();

    @POST
    @Path("/getConsultantSearchResults")
    SearchResult<Consultant> getConsultantSearchResults(SearchInput searchInput, @QueryParam("elementsList") List<String> elementsList);

    @GET
    @Path("/getRealPropertyEquipmentNomenclatures")
    List<Nomenclature> getRealPropertyEquipmentNomenclatures();

    @POST
    @Path("/getRealPropertyEquipmentNomenclaturesByNodes")
    List<Nomenclature> getRealPropertyEquipmentNomenclaturesByNodes(List<String> nodeIds);

    @GET
    @Path("/getMedicalEquipmentNomenclatures")
    List<Nomenclature> getMedicalEquipmentNomenclatures();

    @POST
    @Path("/getMedicalEquipmentNomenclaturesBySearchInput")
    SearchResult<Nomenclature> getMedicalEquipmentNomenclatures(SearchInput searchInput, @NotNull @QueryParam("currentNodeAncestry") String currentNodeAncestry);

    @POST
    @Path("/getMedicalEquipmentNomenclaturesByNodes")
    List<Nomenclature> getMedicalEquipmentNomenclaturesByNodes(List<String> nodeIds);

    @GET
    @Path("/getModalitySearchEngine")
    ESearchEngine getModalitySearchEngine();

    @POST
    @Path("/getModalitySearchResults")
    SearchResult<Modality> getModalitySearchResults(SearchInput searchInput, @QueryParam("elementsList") List<String> elementsList);

    @GET
    @Path("/getModalityRefByNomenclatureId")
    ModalityRef getModalityRefByNomenclatureId(@QueryParam("nomenclatureId") String nomenclatureId);

    @GET
    @Path("/getModalitiesByAgency")
    List<Modality> getModalitiesByAgency(@QueryParam("agencyId") String agencyId);

    @GET
    @Path("/getNomenclaturesForAssemblyCategory")
    List<Nomenclature> getNomenclaturesForAssemblyCategory(@QueryParam("assemblyCategoryId") String assemblyCategoryId);

    @POST
    @Path("/getNomenclaturesForAssemblyCategoryByNodes")
    List<Nomenclature> getNomenclaturesForAssemblyCategoryByNodes(@QueryParam("assemblyCategoryId") String assemblyCategoryId, List<String> nodeIds);

    @POST
    @Path("/getNomenclaturesByCode")
    List<Nomenclature> getNomenclaturesByCode(@QueryParam("code") String code, List<String> nodeIds);

    @POST
    @Path("/processModalityRefUpdate")
    void processModalityRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/updateUserProfileRef")
    int updateUserProfileRef(UserProfileRef userProfileRef);

    @POST
    @Path("/deleteNomenclatureModalityRef")
    int deleteNomenclatureModalityRef(ModalityRef modalityRef);

    @GET
    @Path("/getNomenclatureById")
    Nomenclature getNomenclatureById(@QueryParam("id") String id);

    @POST
    @Path("/updateNomenclature")
    Nomenclature updateNomenclature(Nomenclature nomenclature);

    @POST
    @Path("/getNomenclatureSearchResults")
    SearchResult<Nomenclature> getNomenclatureSearchResults(SearchInput searchInput, @QueryParam("elementsList") List<String> elementsList);

    @GET
    @Path("/getNomenclatureSearchEngine")
    ESearchEngine getNomenclatureSearchEngine();

    @GET
    @Path("/getNomenclaturesForDropdown")
    List<NomenclatureForDropdown> getNomenclaturesForDropdown();

    @GET
    @Path("/getNomenclatureRequestById")
    NomenclatureRequest getNomenclatureRequestById(@QueryParam("id") String id);

    @POST
    @Path("/removeManufacturerRequestNote")
    ManufacturerRequest removeManufacturerRequestNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNomenclatureRequestNote")
    NomenclatureRequest removeNomenclatureRequestNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveManufacturerRequestNote")
    ManufacturerRequest saveManufacturerRequestNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveNomenclatureRequestNote")
    NomenclatureRequest saveNomenclatureRequestNote(@QueryParam("id") String id, Note note);

    @GET
    @Path("/getNomenclatureRequestByCode")
    NomenclatureRequest getNomenclatureRequestByCode(@QueryParam("code") String code);

    @GET
    @Path("/getNomenclatureRequestByText")
    NomenclatureRequest getNomenclatureRequestByText(@QueryParam("text") String text);

    @GET
    @Path("/rejectManufacturerRequest")
    ManufacturerRequest rejectManufacturerRequest(@QueryParam("id") String id, @QueryParam("reason") String reason);

    @GET
    @Path("/rejectNomenclatureRequest")
    NomenclatureRequest rejectNomenclatureRequest(@QueryParam("id") String id, @QueryParam("reason") String reason);

    @POST
    @Path("/updateNomenclatureRequest")
    NomenclatureRequest updateNomenclatureRequest(NomenclatureRequest nomenclatureRequest);

    @GET
    @Path("/getManufacturerRefsExcludingCurrentRecord")
    List<ManufacturerRef> getManufacturerRefsExcludingCurrentRecord(@QueryParam("id") String id);

    @GET
    @Path("/getAllManufacturerRefs")
    List<ManufacturerRef> getAllManufacturerRefs(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerById")
    Manufacturer getManufacturerById(@QueryParam("id") String id);

    @GET
    @Path("/getManufacturerByManufacturerCode")
    Manufacturer getManufacturerByManufacturerCode(@QueryParam("manufacturerCode") String manufacturerCode);

    @GET
    @Path("/getManufacturerByCageCode")
    Manufacturer getManufacturerByCageCode(@QueryParam("cageCode") String cageCode);

    @GET
    @Path("/getManufacturerByDunsCode")
    Manufacturer getManufacturerByDunsCode(@QueryParam("dunsCode") String dunsCode);

    @POST
    @Path("/getManufacturerSearchResults")
    SearchResult<Manufacturer> getManufacturerSearchResults(SearchInput searchInput);

    @GET
    @Path("/getManufacturerSearchEngine")
    ESearchEngine getManufacturerSearchEngine();

    @POST
    @Path("/updateManufacturer")
    Manufacturer updateManufacturer(Manufacturer manufacturer);

    @POST
    @Path("/saveManufacturer")
    Manufacturer saveManufacturer(Manufacturer manufacturer);

    @GET
    @Path("/getManufacturerByNames")
    Manufacturer getManufacturerByNames(@QueryParam("name") String name, @QueryParam("id") String id);

    @GET
    @Path("/getManufacturerByNameCodeAndOrg")
    Manufacturer getManufacturerByNameCodeAndOrg(@QueryParam("name") String name, @QueryParam("code") String code,
                                                 @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerByCageCodeAndOrg")
    Manufacturer getManufacturerByCageCodeAndOrg(@QueryParam("cageCode") String cageCode,
                                                 @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerByDunsCodeAndOrg")
    Manufacturer getManufacturerByDunsCodeAndOrg(@QueryParam("dunsCode") String dunsCode,
                                                 @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerRequestByManufacturerCode")
    ManufacturerRequest getManufacturerRequestByManufacturerCodeAndOrg(@QueryParam("manufacturerCode") String manufacturerCode,
                                                                 @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerRequestByCageCode")
    ManufacturerRequest getManufacturerRequestByCageCodeAndOrg(@QueryParam("cageCode") String cageCode,
                                                         @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerRequestByDunsCode")
    ManufacturerRequest getManufacturerRequestByDunsCodeAndOrg(@QueryParam("dunsCode") String dunsCode,
                                                         @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getManufacturerRequestById")
    ManufacturerRequest getManufacturerRequestById(@QueryParam("id") String id);

    @GET
    @Path("/getAllHistoricalManufacturerRequests")
    List<ManufacturerRequest> getAllHistoricalManufacturerRequests(@QueryParam("activeFilter") String activeFilter);

    @GET
    @Path("/getAllHistoricalNomenclatureRequests")
    List<NomenclatureRequest> getAllHistoricalNomenclatureRequests(@QueryParam("activeFilter") String activeFilter);

    @GET
    @Path("/getAllOutstandingManufacturerRequests")
    List<ManufacturerRequest> getAllOutstandingManufacturerRequests(@QueryParam("activeFilter") String activeFilter, @QueryParam("type") String type);

    @GET
    @Path("/getAllOutstandingNomenclatureRequests")
    List<NomenclatureRequest> getAllOutstandingNomenclatureRequests(@QueryParam("activeFilter") String activeFilter, @QueryParam("type") String type);

    @POST
    @Path("/updateManufacturerRequest")
    ManufacturerRequest updateManufacturerRequest(ManufacturerRequest manufacturerRequest);

    @POST
    @Path("/updateAssemblyCategoryRefsInNomenclatures")
    void updateAssemblyCategoryRefsInNomenclatures(AssemblyCategoryRef assemblyCategoryRef);

    @POST
    @Path("/updateFacilitySubsystemRefInNomenclatures")
    void updateFacilitySubsystemRefInNomenclatures(FacilitySubsystemRef facilitySubsystemRef);

    @POST
    @Path("/updateFacilitySystemRefInNomenclature")
    void updateFacilitySystemRefInNomenclature(FacilitySystemRef facilitySystemRef);

    @POST
    @Path("/updateManufacturerRefs")
    void updateManufacturerRefs(ManufacturerRef manufacturerRef);

    @GET
    @Path("/getAllSpecialtyRecords")
    List<Specialty> getAllSpecialtyRecords();

    @GET
    @Path("/getAllRiskLevelRecords")
    List<RiskLevel> getAllRiskLevelRecords();

    @GET
    @Path("/getAllAccountabilityRecords")
    List<Accountability> getAllAccountabilityRecords();

    @GET
    @Path("/getVendorList")
    List<Vendor> getVendorList(@QueryParam("siteIdentifier") String siteIdentifier);

    @POST
    @Path("/updateFacilitySystem")
    FacilitySystem updateFacilitySystem(FacilitySystem facilitySystem);

    @POST
    @Path("/updateFacilitySubsystem")
    FacilitySubsystem updateFacilitySubsystem(FacilitySubsystem facilitySubsystem);

    @GET
    @Path("/getClassificationRequestDashboardStats")
    ClassificationRequestDashboardInfo getClassificationRequestDashboardStats();

    @GET
    @Path("/cancelManufacturerRequest")
    ManufacturerRequest cancelManufacturerRequest(@QueryParam("id") String id, @QueryParam("reason") String reason);

    @GET
    @Path("/cancelNomenclatureRequest")
    NomenclatureRequest cancelNomenclatureRequest(@QueryParam("id") String id, @QueryParam("reason") String reason);

    @GET
    @Path("/reworkNomenclatureRequest")
    NomenclatureRequest reworkNomenclatureRequest(@QueryParam("id") String id, @QueryParam("reason") String reason);

    @GET
    @Path("/reworkManufacturerRequest")
    ManufacturerRequest reworkManufacturerRequest(@QueryParam("id") String id, @QueryParam("reason") String reason);

    @POST
    @Path("/submitManufacturerRequestForReview")
    ManufacturerRequest submitManufacturerRequestForReview(ManufacturerRequest manufacturerRequest);

    @POST
    @Path("/submitNomenclatureRequestForReview")
    NomenclatureRequest submitNomenclatureRequestForReview(NomenclatureRequest nomenclatureRequest);

    @POST
    @Path("/saveManufacturerRequestComment")
    ManufacturerRequest saveManufacturerRequestComment(@QueryParam("id") String id,
                                                           @QueryParam("serviceOrgId") String serviceOrgId,
                                                           @QueryParam("comment") String comment);

    @GET
    @Path("/deleteManufacturerRequestComment")
    ManufacturerRequest deleteManufacturerRequestComment(@QueryParam("id") String id,
                                                             @QueryParam("serviceOrgId") String serviceOrgId,
                                                             @QueryParam("commentId") String commentId);

    @POST
    @Path("/saveNomenclatureRequestComment")
    NomenclatureRequest saveNomenclatureRequestComment(@QueryParam("id") String id,
                                                       @QueryParam("serviceOrgId") String serviceOrgId,
                                                       @QueryParam("comment") String comment);

    @GET
    @Path("/deleteNomenclatureRequestComment")
    NomenclatureRequest deleteNomenclatureRequestComment(@QueryParam("id") String id,
                                                         @QueryParam("serviceOrgId") String serviceOrgId,
                                                         @QueryParam("commentId") String commentId);

    @GET
    @Path("/getNomenclatureByCodeAndType")
    Nomenclature getNomenclatureByCodeAndType(@QueryParam("code") String code, @QueryParam("type") String type);

    @GET
    @Path("/getNomenclatureByCodeTypeAndOrg")
    Nomenclature getNomenclatureByCodeTypeAndOrg(@QueryParam("code") String code, @QueryParam("type") String type,
                                                 @QueryParam("organizationId") String organizationId);

    @POST
    @Path("/getNomenclatureByCodeTypeAndOrg")
    Nomenclature getNomenclatureByCodeTypeAndOrg(@QueryParam("code") String code, @QueryParam("type") String type,
                                                 OrganizationRef org);

    @POST
    @Path("/getNomenclaturesByOrgIds")
    List<Nomenclature> getNomenclaturesByOrgIds(List<String> organizationIds);

    @GET
    @Path("/getAllNomenclatures")
    List<Nomenclature> getAllNomenclatures();

    @GET
    @Path("/getNomenclatureRefByTextAndOrg")
    NomenclatureRef getNomenclatureRefByTextAndOrg(@QueryParam("text") String text,
                                             @QueryParam("organizationId") String organizationId);

    @POST
    @Path("/saveNomenclature")
    Nomenclature saveNomenclature(Nomenclature nomenclature);

    @GET
    @Path("/getFederalSupplyClass")
    List<FederalSupplyClassRef> getFederalSupplyClass();

    @POST
    @Path("/getNomenclatureClassNames")
    List<NomenclatureClassNameRef> getNomenclatureClassNames(List<String> nodeIds);

    @GET
    @Path("/setNomenclatureIsActive")
    Nomenclature setNomenclatureIsActive(@QueryParam("id") String id, @QueryParam("isActive") boolean isActive);

    @GET
    @Path("/setManufacturerIsActive")
    Manufacturer setManufacturerIsActive(@QueryParam("id") String id, @QueryParam("isActive") boolean isActive);

    @POST
    @Path("/saveManufacturerContact")
    ManufacturerContact saveManufacturerContact(ManufacturerContact contact);

    @GET
    @Path("/getManufacturerContacts")
    List<ManufacturerContact> getManufacturerContacts(@QueryParam("manufacturerId") String manufacturerId, @QueryParam("siteId") String siteId);

    @GET
    @Path("/removeManufacturerContact")
    boolean removeManufacturerContact(@QueryParam("manufacturerContactId") String manufacturerContactId);

    @POST
    @Path("/saveManufacturerContactNote")
    ManufacturerContact saveManufacturerContactNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/removeManufacturerContactNote")
    ManufacturerContact removeManufacturerContactNote(@QueryParam("id") String id, Note note);

    @GET
    @Path("/getModalityById")
    Modality getModalityById(@QueryParam("id") String id);

    @GET
    @Path("/getModalityByNameAndOrg")
    Modality getModalityByNameAndOrg(@QueryParam("name") String name, @QueryParam("orgId") String orgId);

    @POST
    @Path("/createModality")
    Modality createModality(ModalityDTO modalityDTO);

    @POST
    @Path("/saveModality")
    Modality saveModality(ModalityDTO modalityDTO);

    @POST
    @Path("/getNomenclaturesWithoutModality")
    List<Nomenclature> getNomenclaturesWithoutModality(List<String> nodeIds);

    @GET
    @Path("/getNomenclaturesByModality")
    List<Nomenclature> getNomenclaturesByModality(@QueryParam("modalityId") String modalityId);

    @GET
    @Path("/setModalityIsActive")
    Modality setModalityIsActive(@QueryParam("id") String id, @QueryParam("isActive") boolean isActive);

    @GET
    @Path("/getActiveConsultantsByModality")
    List<Consultant> getActiveConsultantsByModality(@QueryParam("modalityId") String modalityId);

    @GET
    @Path("/getAllConsultantsByModality")
    List<Consultant> getAllConsultantsByModality(@QueryParam("modalityId") String modalityId);

    @GET
    @Path("/getConsultantById")
    Consultant getConsultantById(@QueryParam("id") String id);

    @GET
    @Path("/getAllActiveConsultantsByOrg")
    List<Consultant> getAllActiveConsultantsByOrg(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getAllConsultantsByOrg")
    List<Consultant> getAllConsultantsByOrg(@QueryParam("orgId") String orgId);

    @POST
    @Path("/createConsultant")
    Consultant createConsultant(Consultant consultant);

    @POST
    @Path("/saveConsultant")
    Consultant saveConsultant(Consultant consultant);

    @GET
    @Path("/getConsultantByProfileIdAndOrg")
    Consultant getConsultantByProfileIdAndOrg(@QueryParam("userProfileId") String userProfileId,
                                              @QueryParam("orgId") String orgId);

    @GET
    @Path("/getHasConsultantsByModalityAndOrg")
    Boolean getHasConsultantsByModalityAndOrg(
            @QueryParam("modalityId") String modalityId,
            @QueryParam("orgId") String orgId);

    @GET
    @Path("/setConsultantIsActive")
    Consultant setConsultantIsActive(@QueryParam("id") String id, @QueryParam("isActive") boolean isActive);

    @POST
    @Path("/deleteConsultantModalityRef")
    int deleteConsultantModalityRef(ModalityRef modalityRef);

}
