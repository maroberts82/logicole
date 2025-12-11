package logicole.apis.realpropertysection;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.*;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtype;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.exception.ApplicationException;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/section")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface ISectionMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/createSection")
    Section createSection(Section section);

    @GET
    @Path("/getSectionById")
    Section getSectionById(@QueryParam("id") String id);

    @POST
    @Path("/getSectionByNameAndFacility")
    List<Section> getSectionByNameAndFacility(@QueryParam("name") String name, FacilityRef facilityRef);

    @POST
    @Path("/getSectionSearchResults")
    SearchResult<SectionSummary> getSectionSearchResults(SearchInput searchInput);

    @POST
    @Path("/saveSection")
    Section saveSection(Section section);

    @POST
    @Path("/getSectionSearchEngine")
    ESearchEngine getSectionSearchEngine();

    @GET
    @Path("/deleteSection")
    Boolean deleteSection(@QueryParam("sectionId") String sectionId);

    @POST
    @Path("/updateSectionHeader")
    Section updateSectionHeader(SectionHeader sectionHeader);

    @POST
    @Path("/getSectionsByIds")
    List<Section> getSectionsByIds(List<SectionRef> sectionList);

    @POST
    @Path("/getSectionsByFacilityIds")
    List<Section> getSectionsByFacilityIds(List<String> facilityIds, @QueryParam("activeStatus") String activeStatus );

    @POST
    @Path("/getSectionsByFloorIds")
    List<Section> getSectionsByFloorIds(List<String> floorIds);

    @POST
    @Path("/saveSectionAttachment")
    Attachment saveSectionAttachment(@QueryParam("sectionId") String sectionId, Attachment attachment);

    @POST
    @Path("/removeSectionAttachment")
    boolean removeSectionAttachment(@QueryParam("sectionId") String sectionId, String fileId);

    @GET
    @Path("/getMaxSectionAttachmentSize")
    Integer getMaxSectionAttachmentSize();

    @POST
    @Path("/updateSectionAudit")
    Section updateSectionAudit(SectionAudit sectionAudit);

    @POST
    @Path("/updateSectionComments")
    Section updateSectionComments(SectionComments sectionComments);

    @POST
    @Path("/updateSectionData")
    Section updateSectionData(SectionData sectionData);

    @POST
    @Path("/saveNote")
    Section saveNote(@QueryParam("id") String id, Note note);

    @GET
    @Path("/removeNote")
    Section removeNote(@QueryParam("id") String id, @QueryParam("noteId") String noteId);

    @POST
    @Path("/updateSectionPaintInformation")
    Section updateSectionPaintInformation(SectionPaintInformation sectionPaintInformation);

    @POST
    @Path("/getAssemblyCategoriesBySectionId")
    public List<AssemblyCategoryRef> getAssemblyCategoriesBySectionId(String sectionId);

    @GET
    @Path("/getFacilitySubsystemsByFacilitySystemId")
    public List<FacilitySubsystemRef> getFacilitySubsystemsByFacilitySystemId(
            @QueryParam("facilitySystemId") String facilitySystemId);

    @GET
    @Path("/getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId")
    public List<AssemblyCategoryRef> getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(
            @QueryParam("facilitySystemId") String facilitySystemId,
            @QueryParam("facilitySubsystemId") String facilitySubsystemId);

    @GET
    @Path("/getComponentSubtypesBySystemHierarchyIds")
    public List<ComponentSubtypeRef> getComponentSubtypesBySystemHierarchyIds(
            @QueryParam("facilitySystemId") String facilitySystemId,
            @QueryParam("facilitySubsystemId") String facilitySubsystemId,
            @QueryParam("assemblyCategoryId") String assemblyCategoryId);

    @POST
    @Path("/getComponentSubtypesForSectionAssemblyCategory")
    public List<ComponentSubtypeRef> getComponentSubtypesForSectionAssemblyCategory(@QueryParam("sectionId") String sectionId, AssemblyCategoryRef assemblyCategoryRef);

    @POST
    @Path("/updateSectionSystemInformationAndClassification")
    Section updateSectionSystemInformationAndClassification(SectionSystemInformationAndClassification sectionSystemInformationAndClassification);

    @POST
    @Path("/bulkSetSectionsActive")
    BulkUpdateResult bulkSetSectionsActive(List<String> sectionIds);

    @POST
    @Path("/bulkSetSectionsInactive")
    BulkUpdateResult bulkSetSectionsInactive(List<String> sectionIds);

    @POST
    @Path("/addAssetRefToSection")
    void addAssetRefToSection(@QueryParam("id") String id, AssetRef assetRef);

    @POST
    @Path("/removeAssetRefFromSection")
    void removeAssetRefFromSection(@QueryParam("id") String id, AssetRef assetRef);

    @POST
    @Path("/updateSectionAssets")
    Section updateSectionAssets(@QueryParam("id") String id, List<AssetRef> sectionAssets);

    @GET
    @Path("/getComponentSubtypeHierarchyByComponentSubtypeId")
    public ComponentSubtypeHierarchy getComponentSubtypeHierarchyByComponentSubtypeId(@QueryParam("componentSubtypeId") String componentSubtypeId);

    @GET
    @Path("/getComponentSubtypeById")
    public ComponentSubtype getComponentSubtypeById(@QueryParam("componentSubtypeId") String componentSubtypeId);

    @GET
    @Path("/getAllCustomFields")
    List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId);

    @GET
    @Path("/getAllCustomFieldValues")
    List<CustomFieldValue> getAllCustomFieldValues(@QueryParam("id") String id);

    @POST
    @Path("/addCustomField")
    CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                               @NotNull CustomField customField);

    @POST
    @Path("/updateCustomField")
    CustomField updateCustomField(@NotNull CustomField customField);

    @POST
    @Path("/deleteCustomField")
    void deleteCustomField(@NotNull CustomField customField);

    @GET
    @Path("/checkIfCustomFieldValuesExist")
    boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId);

    @GET
    @Path("/checkDuplicateLabel")
    boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                @QueryParam("label") String label);

    @POST
    @Path("/saveCustomFieldValues")
    List<CustomFieldValue> saveCustomFieldValues(@QueryParam("id") String id, List<CustomFieldValue> customFieldValues);

    @GET
    @Path("/setSectionActive")
    Section setSectionActive(@QueryParam("id") String id,
                             @QueryParam("status") Boolean status);

    @POST
    @Path("/setSectionsActiveByFacilityIds")
    long setSectionsActiveByFacilityIds(List<String> facilityId);

    @GET
    @Path("/getMatchingSections")
    List<Section> getMatchingSections(@QueryParam("facilityId") String facilityId,
                                      @QueryParam("systemId") String systemId, @QueryParam("subsystemId") String subsystemId,
                                      @QueryParam("assemblyCategoryId") String assemblyCategoryId, @QueryParam("componentSubtypeId") String componentSubtypeId);

    @GET
    @Path("/getSectionDashboardStats")
    SectionDashboardInfo getSectionDashboardStats();

    @POST
    @Path("/updateSectionAdditional")
    Section updateSectionAdditional(SectionAdditional sectionAdditional);

    @POST
    @Path("/getSectionsByAssetIds")
    List<Section> getSectionsByAssetIds(List<String> assetIds);

    @POST
    @Path("/updateSectionConditions")
    Section updateSectionConditions(@QueryParam("sectionId") String sectionId, List<SectionCondition> sectionConditions) throws ApplicationException;

    @GET
    @Path("/getSectionStatusCountByFacilityId")
    long getSectionStatusCountByFacilityId(@QueryParam("facilityId") String facilityId, @QueryParam("isActive") Boolean isActive);

    @GET
    @Path("/getActiveSectionCountByAssetId")
    long getActiveSectionCountByAssetId(@QueryParam("assetId") String assetId);
    
    @POST
    @Path("/syncFacilityManagedByNodeRef")
    int syncFacilityManagedByNodeRef(@NotNull @QueryParam("facilityId") String facilityId, @NotNull OrganizationRef organizationRef);
}
