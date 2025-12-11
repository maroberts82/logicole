package logicole.apis.asset;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.Skill;
import logicole.common.datamodels.asset.businesscontact.SkillRef;
import logicole.common.datamodels.asset.classification.*;
import logicole.common.datamodels.asset.maintenance.procedure.*;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.system.AuthoritativeSourceRef;
import logicole.common.datamodels.system.frequency.FrequencyRef;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.io.IOException;
import java.util.List;

@Path("/maintenanceProcedure")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAssetMaintenanceProcedureMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("loadRpssMaintenanceProcedure")
    void loadRpssMaintenanceProcedure(MaintenanceProcedure mp);

    @GET
    @Path("/getProcedureByLogicalKey")
    MaintenanceProcedure getProcedureByLogicalKey(@NotNull @QueryParam("procedureIdentifier") String procedureIdentifier,
                                                  @QueryParam("authoritativeSourceId") String authoritativeSourceId,
                                                  @QueryParam("owningOrganizationId") String owningOrganizationId);

    @GET
    @Path("/getProcedureCountByNomenclature")
    long getProcedureCountByNomenclature(@NotNull @QueryParam("nomenclatureId") String nomenclatureId);

    @GET
    @Path("/getCountByRegulatoryComplianceActionAndScope")
    long getCountByRegulatoryComplianceActionAndScope(@NotNull @QueryParam("regulatoryComplianceActionId") String regulatoryComplianceActionId,
                                                      @NotNull @QueryParam("orgIds") List<String> orgIds);

    @GET
    @Path("/getCountByRegulatoryComplianceCodeAndScope")
    long getCountByRegulatoryComplianceCodeAndScope(@NotNull @QueryParam("regulatoryComplianceCodeId") String regulatoryComplianceCodeId,
                                                    @NotNull @QueryParam("orgIds") List<String> orgIds);

    @POST
    @Path("/getMaintenanceProcedureDetailsList")
    List<MaintenanceProcedure> getMaintenanceProcedureDetailsList(DetailSearchCriteria searchCriteria);

    @GET
    @Path("/findByOrgAndProcTypeAndDmlssSerial")
    List<MaintenanceProcedure> findByOrgAndProcTypeAndDmlssSerial(@NotNull @QueryParam("owningOrgId") String owningOrgId,
                                                                  @NotNull @QueryParam("procedureType") String procedureType,
                                                                  @NotNull @QueryParam("dmlssProcSerial") Integer dmlssProcSerial);

    @POST
    @Path("/migrateAuthoritativeProcedure")
    List<String> migrateAuthoritativeProcedure(AuthoritativeProcedure authoritativeProcedure);

    @GET
    @Path("/setProcedureIsActive")
    MaintenanceProcedure setProcedureIsActive(@QueryParam("id") String id, @QueryParam("isActive") boolean isActive);

    @GET
    @Path("/getMaxUploadSize")
    Integer getMaxUploadSize();

    @GET
    @Path("/setProcedureIsDeleted")
    void setProcedureIsDeleted(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getMaintenanceProcedureSearchEngine")
    ESearchEngine getMaintenanceProcedureSearchEngine();

    @POST
    @Path("/findMaintenanceProcedures")
    SearchResult<MaintenanceProcedureSummary> findMaintenanceProcedures(SearchInput searchInput);

    @GET
    @Path("/cloneProcedure")
    MaintenanceProcedure cloneProcedure(@QueryParam("id") String id);

    @GET
    @Path("/findById")
    MaintenanceProcedure findById(@QueryParam("id") String id);

    @POST
    @Path("/findByIds")
    List<MaintenanceProcedure> findByIds(List<String> ids);

    @POST
    @Path("/save")
    MaintenanceProcedure save(MaintenanceProcedure procedure);

    @GET
    @Path("/getProceduresForAssemblyCategory")
    List<MaintenanceProcedure> getProceduresForAssemblyCategory(@QueryParam("id") String id);

    @GET
    @Path("/getProceduresForFrequency")
    List<MaintenanceProcedure> getProceduresForFrequency(@QueryParam("id") String id);

    @GET
    @Path("/getProceduresForOrganization")
    List<MaintenanceProcedure> getProceduresForOrganization(@QueryParam("id") String id);

    @GET
    @Path("/getProceduresForFacilitySystem")
    List<MaintenanceProcedure> getProceduresForFacilitySystem(@QueryParam("id") String id);

    @GET
    @Path("/getProceduresForFacilitySubsystem")
    List<MaintenanceProcedure> getProceduresForFacilitySubsystem(@QueryParam("id") String id);

    @GET
    @Path("/getProceduresForNomenclature")
    List<MaintenanceProcedure> getProceduresForNomenclature(@QueryParam("id") String id);

    @GET
    @Path("/getProcedureRefsWithSameNomenclature")
    List<MaintenanceProcedureRef> getProcedureRefsWithSameNomenclature(@NotNull @QueryParam("nomenclatureId") String nomenclatureId);

    @GET
    @Path("getRegulatoryComplianceProcedureRefs")
    List<MaintenanceProcedureRef> getRegulatoryComplianceProcedureRefs();

    @GET
    @Path("/getNomenclatureRef")
    NomenclatureRef getNomenclatureRef(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/getNomenclatures")
    List<Nomenclature> getNomenclatures(String searchInput);

    @POST
    @Path("/addAssemblyCategory")
    AssemblyCategory addAssemblyCategory(AssemblyCategory assemblyCategory);

    @POST
    @Path("/updateAssemblyCategory")
    AssemblyCategory updateAssemblyCategory(AssemblyCategory assemblyCategory);

    @POST
    @Path("/deleteAssemblyCategory")
    void deleteAssemblyCategory(String assemblyCategoryId);

    @GET
    @Path("/getAllAssemblyCategories")
    List<AssemblyCategory> getAllAssemblyCategories();

    @GET
    @Path("/getAssemblyCategoryById")
    AssemblyCategory getAssemblyCategoryById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getAssemblyCategoryByCodeAndDescription")
    AssemblyCategory getAssemblyCategoryByCodeAndDescription(@NotNull @QueryParam("code") String code,
                                                             @NotNull @QueryParam("description") String description);

    @POST
    @Path("/loadAssemblyCategory")
    void loadAssemblyCategory(AssemblyCategory assemblyCategory);

    @POST
    @Path("/loadFacilitySubsystem")
    void loadFacilitySubsystem(FacilitySubsystem facilitySubsystem);

    @POST
    @Path("/loadFacilitySystem")
    void loadFacilitySystem(FacilitySystem facilitySystem);

    @POST
    @Path("/procedure/saveAttachment")
    Attachment saveAttachment(@QueryParam("id") String id, Attachment attachmentToSave);

    @GET
    @Path("/procedure/removeAttachment")
    List<Attachment> removeAttachment(@QueryParam("id") String id, @QueryParam("fileId") String fileId);

    @POST
    @Path("/saveToolsAndMaterials")
    MaintenanceProcedure saveToolsAndMaterials(@QueryParam("id") String id, List<ToolsAndMaterial> toolsAndMaterials);

    @POST
    @Path("/saveResources")
    MaintenanceProcedure saveResources(@QueryParam("id") String id, List<Resource> resources);

    @POST
    @Path("/saveReview")
    MaintenanceProcedure saveReview(@QueryParam("id") String id, Review review);

    @POST
    @Path("/saveProcedureHeader")
    MaintenanceProcedure saveProcedureHeader(MaintenanceProcedure procedure);

    @GET
    @Path("/getAllSpecialties")
    List<SpecialtyRef> getAllSpecialties();

    @GET
    @Path("/getMaintenanceProcedureSummaryById")
    MaintenanceProcedureSummary getMaintenanceProcedureSummaryById(@QueryParam("id") String id);

    @POST
    @Path("/saveTasks")
    MaintenanceProcedure saveTasks(@QueryParam("id") String id, List<String> tasks);

    @POST
    @Path("/saveSafety")
    MaintenanceProcedure saveSafety(@QueryParam("id") String id, String editSafety);

    @POST
    @Path("/addSkill")
    Skill addSkill(Skill skill);

    @POST
    @Path("/updateSkill")
    Skill updateSkill(Skill skill);

    @POST
    @Path("/deleteSkill")
    void deleteSkill(String skillId);

    @POST
    @Path("/loadSkill")
    void loadSkill(Skill skill);

    @GET
    @Path("/getAllSkills")
    List<Skill> getAllSkills();

    @GET
    @Path("/getSkillById")
    Skill getSkillById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getSkillByCodeAndName")
    Skill getSkillByCodeAndName(@NotNull @QueryParam("code") String code,
                                @NotNull @QueryParam("name") String name);

    @GET
    @Path("/getSkillRefByCodeOrNameIgnoreCase")
    SkillRef getSkillRefByCodeOrNameIgnoreCase(@NotNull @QueryParam("value") String value);

    @GET
    @Path("/getSkillRefByCode")
    SkillRef getSkillRefByCode(@NotNull @QueryParam("code") String code);

    @GET
    @Path("/getFacilitySystemRefByCode")
    FacilitySystemRef getFacilitySystemRefByCode(@NotNull @QueryParam("code") String code);

    @GET
    @Path("/getFacilitySubsystemRefByCode")
    FacilitySubsystemRef getFacilitySubsystemRefByCode(@NotNull @QueryParam("code") String code);

    @GET
    @Path("/getAssemblyCategoryRefByCode")
    AssemblyCategoryRef getAssemblyCategoryRefByCode(@NotNull @QueryParam("code") String code);

    @GET
    @Path("/getNomenclatureRefByCodeAndText")
    NomenclatureRef getNomenclatureRefByCodeAndText(
            @NotNull @QueryParam("code") String code,
            @NotNull @QueryParam("text") String text);

    @GET
    @Path("/getItemRecipients")
    List<ItemRecipient> getItemRecipients();

    @GET
    @Path("/getProceduresForSkill")
    List<MaintenanceProcedure> getProceduresForSkill(String id);

    @POST
    @Path("/addRegulatoryComplianceAction")
    RegulatoryComplianceAction addRegulatoryComplianceAction(RegulatoryComplianceAction action);

    @POST
    @Path("/updateRegulatoryComplianceAction")
    RegulatoryComplianceAction updateRegulatoryComplianceAction(RegulatoryComplianceAction action);

    @POST
    @Path("/deleteRegulatoryComplianceAction")
    void deleteRegulatoryComplianceAction(String actionId);

    @GET
    @Path("/getRegulatoryComplianceActions")
    List<RegulatoryComplianceAction> getRegulatoryComplianceActions();

    @GET
    @Path("/getRegulatoryComplianceActionById")
    RegulatoryComplianceAction getRegulatoryComplianceActionById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getRegulatoryComplianceActionByName")
    RegulatoryComplianceAction getRegulatoryComplianceActionByName(@NotNull @QueryParam("name") String name);

    @POST
    @Path("/addRegulatoryComplianceCode")
    RegulatoryComplianceCode addRegulatoryComplianceCode(RegulatoryComplianceCode code);

    @POST
    @Path("/updateRegulatoryComplianceCode")
    RegulatoryComplianceCode updateRegulatoryComplianceCode(RegulatoryComplianceCode code);

    @POST
    @Path("/deleteRegulatoryComplianceCode")
    void deleteRegulatoryComplianceCode(String codeId);

    @GET
    @Path("/getRegulatoryComplianceCodes")
    List<RegulatoryComplianceCode> getRegulatoryComplianceCodes();

    @GET
    @Path("/getRegulatoryComplianceCodeById")
    RegulatoryComplianceCode getRegulatoryComplianceCodeById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getRegulatoryComplianceCodeByName")
    RegulatoryComplianceCode getRegulatoryComplianceCodeByName(@NotNull @QueryParam("name") String name);

    @GET
    @Path("/getRegulatoryComplianceSubjects")
    List<RegulatoryComplianceSubject> getRegulatoryComplianceSubjects();

    @POST
    @Path("/saveNote")
    MaintenanceProcedure saveNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/removeNote")
    MaintenanceProcedure removeNote(@QueryParam("id") String id, Note note);

    @POST
    @Path("/saveInspection")
    MaintenanceProcedure saveInspection(@QueryParam("id") String id, @QueryParam("candidate") String candidate, String notes);

    @GET
    @Path("/getProceduresByAuthoritativeSourceId")
    List<MaintenanceProcedure> getProceduresByAuthoritativeSourceId(@NotNull @QueryParam("id") String id);

    @POST
    @Path("/saveNewProcedure")
    MaintenanceProcedure saveNewProcedure(MaintenanceProcedure procedure);

    @GET
    @Path("/procedureIdentifierExists")
    @Produces(MediaType.TEXT_PLAIN)
    boolean procedureIdentifierExists(@NotNull @QueryParam("procedureIdentifier") String procedureIdentifier,
                                      @QueryParam("owningOrganizationId") String owningOrganizationId);

    @POST
    @Path("/saveAssemblyCategoryRef")
    MaintenanceProcedure saveAssemblyCategoryRef(@QueryParam("id") String id, AssemblyCategoryRef assemblyCategoryRef);

    @POST
    @Path("/saveAuthoritativeSourceRef")
    MaintenanceProcedure saveAuthoritativeSourceRef(@QueryParam("id") String id, AuthoritativeSourceRef authoritativeSourceRef);

    @POST
    @Path("/saveFacilitySystemRef")
    MaintenanceProcedure saveFacilitySystemRef(@QueryParam("id") String id, FacilitySystemRef facilitySystemRef);

    @POST
    @Path("/saveFacilitySubsystemRef")
    MaintenanceProcedure saveFacilitySubsystemRef(@QueryParam("id") String id, FacilitySubsystemRef facilitySubsystemRef);

    @POST
    @Path("/addFacilitySubsystem")
    FacilitySubsystem addFacilitySubsystem(FacilitySubsystem facilitySubsystem);

    @POST
    @Path("/updateFacilitySubsystem")
    FacilitySubsystem updateFacilitySubsystem(FacilitySubsystem facilitySubsystem);

    @POST
    @Path("/deleteFacilitySubsystem")
    void deleteFacilitySubsystem(String facilitySubsystemId);

    @GET
    @Path("/getAllFacilitySubsystems")
    List<FacilitySubsystem> getAllFacilitySubsystems();

    @GET
    @Path("/getFacilitySubsystemById")
    FacilitySubsystem getFacilitySubsystemById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getFacilitySubsystemByCodeAndDescription")
    FacilitySubsystem getFacilitySubsystemByCodeAndDescription(@NotNull @QueryParam("code") String code,
                                                               @NotNull @QueryParam("description") String description);

    @POST
    @Path("/addFacilitySystem")
    FacilitySystem addFacilitySystem(FacilitySystem facilitySystem);

    @POST
    @Path("/updateFacilitySystem")
    FacilitySystem updateFacilitySystem(FacilitySystem facilitySystem);

    @POST
    @Path("/deleteFacilitySystem")
    void deleteFacilitySystem(String facilitySystemId);

    @GET
    @Path("/getAllFacilitySystems")
    List<FacilitySystem> getAllFacilitySystems();

    @GET
    @Path("/getFacilitySystemById")
    FacilitySystem getFacilitySystemById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getFacilitySystemByCodeAndDescription")
    FacilitySystem getFacilitySystemByCodeAndDescription(@NotNull @QueryParam("code") String code,
                                                         @NotNull @QueryParam("description") String description);

    @POST
    @Path("/saveFrequencyRef")
    MaintenanceProcedure saveFrequencyRef(@QueryParam("id") String id, FrequencyRef frequencyRef);

    @POST
    @Path("/saveNomenclatureRef")
    MaintenanceProcedure saveNomenclatureRef(@QueryParam("id") String id, NomenclatureRef nomenclatureRef);

    @POST
    @Path("/saveOwningOrganizationRef")
    MaintenanceProcedure saveOwningOrganizationRef(@QueryParam("id") String id, OrganizationRef owningOrganizationRef);

    @POST
    @Path("/saveSkillRef")
    MaintenanceProcedure saveSkillRef(@QueryParam("id") String id, SkillRef skillRef);

    @POST
    @Path("/processOrganizationRefUpdate")
    void processOrganizationRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processFrequencyRefUpdate")
    void processFrequencyRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processRegulatoryComplianceActionRefUpdate")
    void processRegulatoryComplianceActionRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @POST
    @Path("/processRegulatoryComplianceCodeRefUpdate")
    void processRegulatoryComplianceCodeRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException;

    @GET
    @Path("/getAllNomenclatureRefs")
    List<NomenclatureRef> getAllNomenclatureRefs();

    @GET
    @Path("/getNomenclatureById")
    Nomenclature getNomenclatureById(@NotNull @QueryParam("id") String id);

    @GET
    @Path("/getBulkUpdateRecordLimit")
    int getBulkUpdateRecordLimit();
}
