package logicole.servers.realpropertysection;

import logicole.apis.realpropertysection.ISectionMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.HealthCheckResult;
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
import logicole.common.servers.servers.Microservice;
import logicole.servers.realpropertysection.business.SectionManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class SectionMicroservice extends Microservice implements ISectionMicroserviceApi {

    public SectionMicroservice() {
        super("Real Property Section");
    }

    @Inject
    private SectionManager sectionManager;

    @Override
    @PostConstruct
    protected void postConstruct(){
        manager = sectionManager;
    }

    @Override
    public void addAssetRefToSection(String id, AssetRef assetRef) {
        sectionManager.addAssetRefToSection(id, assetRef);
    }

    @Override
    public Section createSection(Section section) {
        return sectionManager.createSection(section);
    }

    @Override
    public Section getSectionById(@QueryParam("id") String id) {
        return sectionManager.getSectionById(id);
    }

    @Override
    public List<Section> getSectionByNameAndFacility(String name, FacilityRef facilityRef) {
        return sectionManager.getSectionByNameAndFacility(name, facilityRef);
    }

    @Override
    public SearchResult<SectionSummary> getSectionSearchResults(SearchInput searchInput) {
        return sectionManager.getSectionSearchResults(searchInput);
    }

    @Override
    public ESearchEngine getSectionSearchEngine() {
        return sectionManager.getSearchEngine("sectionSearchEngine");
    }

    @Override
    public Section saveSection(Section section) {
        return sectionManager.saveSection(section);
    }

    @Override
    public Boolean deleteSection(String sectionId) {
        return sectionManager.deleteSection(sectionId);
    }

    @Override
    public Section updateSectionHeader(SectionHeader sectionHeader) {
        return sectionManager.updateSectionHeader(sectionHeader);
    }

    @Override
    public List<Section> getSectionsByIds(List<SectionRef> sectionList) {
        return sectionManager.getSectionsByIds(sectionList);
    }

    @Override
    public List<Section> getSectionsByFacilityIds(List<String> facilityIds, String activeStatus) {
        return sectionManager.getSectionsByFacilityIds(facilityIds, activeStatus);
    }

    @Override
    public List<Section> getSectionsByFloorIds(List<String> floorIds) {
        return sectionManager.getSectionsByFloorIds(floorIds);
    }

    @Override
    public Attachment saveSectionAttachment(String sectionId, Attachment attachment) {
        return sectionManager.saveSectionAttachment(sectionId, attachment);
    }

    @Override
    public boolean removeSectionAttachment(String sectionId, String fileId) {
        return sectionManager.removeSectionAttachment(sectionId, fileId);
    }

    @Override
    public Integer getMaxSectionAttachmentSize() {
        return sectionManager.getMaxSectionAttachmentSize();
    }

    @Override
    public Section updateSectionAudit(SectionAudit sectionAudit) {
        return sectionManager.updateSectionAudit(sectionAudit);
    }

    @Override
    public Section updateSectionComments(SectionComments sectionComments) {
        return sectionManager.updateSectionComments(sectionComments);
    }

    @Override
    public Section updateSectionData(SectionData sectionData) {
        return sectionManager.updateSectionData(sectionData);
    }

    @Override
    public Section saveNote(String id, Note note) {
        return sectionManager.saveNote(id, note);
    }

    @Override
    public Section removeNote(String id, String noteId) {
        return sectionManager.removeNote(id, noteId);
    }

    @Override
    public Section updateSectionPaintInformation(SectionPaintInformation sectionPaintInformation) {
        return sectionManager.updateSectionPaintInformation(sectionPaintInformation);
    }

    @Override
    public List<AssemblyCategoryRef> getAssemblyCategoriesBySectionId(String sectionId) {
        return sectionManager.getAssemblyCategoriesBySectionId(sectionId);
    }

    @Override
    public List<FacilitySubsystemRef> getFacilitySubsystemsByFacilitySystemId(String facilitySystemId) {
        return sectionManager.getFacilitySubsystemsByFacilitySystemId(facilitySystemId);
    }

    @Override
    public List<AssemblyCategoryRef> getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(
            String facilitySystemId,
            String facilitySubsystemId) {
        return sectionManager.getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(facilitySystemId, facilitySubsystemId);
    }

    @Override
    public List<ComponentSubtypeRef> getComponentSubtypesBySystemHierarchyIds(
            String facilitySystemId,
            String facilitySubsystemId,
            String assemblyCategoryId) {
        return sectionManager.getComponentSubtypesBySystemHierarchyIds(facilitySystemId, facilitySubsystemId, assemblyCategoryId);
    }

    @Override
    public List<ComponentSubtypeRef> getComponentSubtypesForSectionAssemblyCategory(String sectionId, AssemblyCategoryRef assemblyCategoryRef) {
        return sectionManager.getComponentSubtypesForSectionAssemblyCategory(sectionId, assemblyCategoryRef);
    }

    @Override
    public Section updateSectionSystemInformationAndClassification(SectionSystemInformationAndClassification sectionSystemInformationAndClassification) {
        return sectionManager.updateSectionSystemInformationAndClassification(sectionSystemInformationAndClassification);
    }

    @Override
    public BulkUpdateResult bulkSetSectionsActive(List<String> sectionIds) {
        return sectionManager.bulkSetSectionsActive(sectionIds);
    }

    @Override
    public BulkUpdateResult bulkSetSectionsInactive(List<String> sectionIds) {
        return sectionManager.bulkSetSectionsInactive(sectionIds);
    }

    @Override
    public Section updateSectionAssets(String id, List<AssetRef> sectionAssets) {
        return sectionManager.updateSectionAssets(id, sectionAssets);
    }

    @Override
    public ComponentSubtypeHierarchy getComponentSubtypeHierarchyByComponentSubtypeId(String componentSubtypeId) {
        return sectionManager.getComponentSubtypeHierarchyByComponentSubtypeId(componentSubtypeId);
    }

    @Override
    public ComponentSubtype getComponentSubtypeById(String componentSubtypeId) {
        return sectionManager.getComponentSubtypeById(componentSubtypeId);
    }

    @Override
    public List<CustomField> getAllCustomFields(@NotNull @QueryParam("customizableTypeId") String customizableTypeId) {
        return sectionManager.getAllCustomFields(customizableTypeId);
    }

    @Override
    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        return sectionManager.getAllCustomFieldValues(id);
    }

    @Override
    public CustomField addCustomField(@QueryParam("maxCustomFieldRecords") Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        return sectionManager.addCustomField(maxCustomFieldRecords, customField);
    }

    @Override
    public CustomField updateCustomField(@NotNull CustomField customField) {
        return sectionManager.updateCustomField(customField);
    }

    @Override
    public void deleteCustomField(@NotNull CustomField customField) {
        sectionManager.deleteCustomField(customField);
    }

    @Override
    public boolean checkIfCustomFieldValuesExist(@NotNull @QueryParam("customFieldId") String customFieldId) {
        return sectionManager.checkIfCustomFieldValuesExist(customFieldId);
    }

    @Override
    public boolean checkDuplicateLabel(@NotNull @QueryParam("customizableTypeId") String customizableTypeId,
                                       String label) {
        return sectionManager.checkDuplicateLabel(customizableTypeId, label);
    }

    @Override
    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        return sectionManager.saveCustomFieldValues(id, customFieldValues);
    }

    @Override
    public Section setSectionActive(String id, Boolean status) {
        return sectionManager.setSectionActive(id, status);
    }

    @Override
    public long setSectionsActiveByFacilityIds(List<String> facilityIds) {
        return sectionManager.setSectionsActiveByFacilityIds(facilityIds);
    }

    @Override
    public List<Section> getMatchingSections(String facilityId, String systemId, String subsystemId,
                                             String assemblyCategoryId, String componentSubtypeId) {
        return sectionManager.getMatchingSections(facilityId, systemId, subsystemId, assemblyCategoryId, componentSubtypeId);
    }

    @Override
    public SectionDashboardInfo getSectionDashboardStats() {
        return sectionManager.getSectionDashboardStats();
    }

    @Override
    public Section updateSectionAdditional(SectionAdditional sectionAdditional) {
        return sectionManager.updateSectionAdditional(sectionAdditional);
    }

    @Override
    public List<Section> getSectionsByAssetIds(List<String> assetIds) {
        return sectionManager.getSectionsByAssetIds(assetIds);
    }

    @Override
    public Section updateSectionConditions(String sectionId, List<SectionCondition> sectionConditions) {
        return sectionManager.updateSectionConditions(sectionId, sectionConditions);
    }

    @Override
    public long getSectionStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return sectionManager.getSectionStatusCountByFacilityId(facilityId, isActive);
    }

    @Override
    public long getActiveSectionCountByAssetId(String assetId) {
        return sectionManager.getActiveSectionCountByAssetId(assetId);
    }

	@Override
	public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
		return sectionManager.syncFacilityManagedByNodeRef(facilityId, organizationRef);
	}

    @Override
    public void removeAssetRefFromSection(String id, AssetRef assetRef) {
        sectionManager.removeAssetRefFromSection(id, assetRef);
    }
}
