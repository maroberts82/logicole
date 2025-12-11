package logicole.servers.realpropertysection.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.classification.AssemblyCategoryRef;
import logicole.common.datamodels.asset.classification.FacilitySubsystemRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.FailedItem;
import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.general.customfield.CustomFieldValue;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realpropertysection.Section;
import logicole.common.datamodels.realpropertysection.SectionAdditional;
import logicole.common.datamodels.realpropertysection.SectionAudit;
import logicole.common.datamodels.realpropertysection.SectionComments;
import logicole.common.datamodels.realpropertysection.SectionCondition;
import logicole.common.datamodels.realpropertysection.SectionDashboardInfo;
import logicole.common.datamodels.realpropertysection.SectionData;
import logicole.common.datamodels.realpropertysection.SectionHeader;
import logicole.common.datamodels.realpropertysection.SectionPaintInformation;
import logicole.common.datamodels.realpropertysection.SectionRef;
import logicole.common.datamodels.realpropertysection.SectionSummary;
import logicole.common.datamodels.realpropertysection.SectionSystemInformationAndClassification;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtype;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeHierarchy;
import logicole.common.datamodels.realpropertysection.lookupdata.ComponentSubtypeRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.ref.EReferences;
import logicole.common.datamodels.system.TagRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.CustomFieldUtil;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.realpropertysection.dao.CustomFieldDao;
import logicole.servers.realpropertysection.dao.SectionConfigurationDao;
import logicole.servers.realpropertysection.dao.SectionDao;
import logicole.servers.realpropertysection.dao.sectionlookup.ComponentSubtypeDao;
import logicole.servers.realpropertysection.dao.sectionlookup.ComponentSubtypeHierarchyDao;
import org.bson.Document;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@ApplicationScoped
public class SectionManager extends BaseSectionManager {

    private static final String SECTION_CUSTOMIZABLE_TYPE_ID = "5fd7b7115d093d9123fd64bb";
    private static final String SECTION_NOT_FOUND = "The section does not exist";

    @Inject
    private SectionDao sectionDao;

    @Inject
    ComponentSubtypeHierarchyDao subtypeHierarchyDao;

    @Inject
    ComponentSubtypeDao componentSubtypeDao;

    @Inject
    CustomFieldDao customFieldDao;

    @Inject
    CustomFieldUtil customFieldUtil;

    @Inject
    private SearchHelper searchHelper;

    @Inject
    private SectionConfigurationDao configurationDao;

    @Inject
    private DateUtil dateUtil;

    @Inject
    private StringUtil stringUtil;

    private static final String STR_ERR_SECTION_DOES_NOT_EXIST = "The section doesn't exist.";

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = sectionDao;
    }

    public Section createSection(Section section) {
        if(section.isLinkedToSMS.equals(Boolean.TRUE)) {
            section.externalSystemSectionGuid = stringUtil.getUUID();
        } else {
            section.externalSystemSectionGuid = "";
        }
        calculateAndSetSectionAge(section);
        return sectionDao.insert(section);
    }

    public Section getSectionById(String id) {
        return sectionDao.findById(id);
    }

    public List<Section> getSectionByNameAndFacility(String name, FacilityRef facilityRef) {
        return sectionDao.findByNameAndFacility(name, facilityRef);
    }

    public Section saveSection(Section section) {
        return sectionDao.save(section);
    }

    public SearchResult<SectionSummary> getSectionSearchResults(SearchInput searchInput) {
        SearchResult<SectionSummary> searchResult = new SearchResult<>();

        searchHelper.includeAncestrySearchCriteria(getCurrentUser().currentOrgId, searchInput);

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("sectionTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("sectionTextSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("sectionTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("sectionTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("sectionTextSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));

        List<Document> returnDocuments = sectionDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, SectionSummary.class, searchResult);

        return searchResult;
    }

    public Boolean deleteSection(String id) {
        Section section = getSectionById(id);
        if (section != null) {
            this.sectionDao.deleteById(id);
        }
        return Boolean.TRUE;
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    private void calculateAndSetSectionAge(Section section) {
        if (!StringUtil.isEmptyOrNull(section.installYear)) {
            Calendar c = Calendar.getInstance();
            c.set(Calendar.YEAR, stringUtil.convertStringToInteger(section.installYear));
            section.sectionAge = Math.max(0,dateUtil.getYearsBetween(c.getTime(), new Date()));
        } else {
            section.sectionAge = 0;
        }
    }

    public Section updateSectionAudit(SectionAudit sectionAudit) {
        Section section = getSectionById(sectionAudit.sectionId);
        section.lastAuditDate = sectionAudit.lastAuditDate;
        section.lastAuditBy = sectionAudit.lastAuditBy;
        updateSection(section);
        return section;
    }

    public Section updateSectionComments(SectionComments sectionComments) {
        Section section = getSectionById(sectionComments.sectionId);
        section.comments = sectionComments.comments;
        updateSection(section);
        return section;
    }

    public Section updateSectionHeader(SectionHeader sectionHeader) {
        Section section = getSectionById(sectionHeader.sectionId);

        section.sectionName = sectionHeader.sectionName;
        section.facilityRef = sectionHeader.facilityRef;
        section.floorRef = sectionHeader.floorRef;
        section.isRecordActive = sectionHeader.isRecordActive;

        updateSection(section);
        return section;
    }

    public Section updateSection(Section section) {
        return sectionDao.update(section);
    }

    public Section updateSectionData(SectionData sectionData) {
        Section section = getSectionById(sectionData.sectionId);
        section.quantity_1 = sectionData.quantity_1;
        section.measurementUnit_1 = sectionData.measurementUnit_1;
        section.quantity_2 = sectionData.quantity_2;
        section.measurementUnit_2 = sectionData.measurementUnit_2;
        section.sectionReplacementCost = sectionData.sectionReplacementCost;
        section.installYear = sectionData.installYear;
        section.installYearEstimatedInd = sectionData.installYearEstimatedInd;
        section.renewalYear = sectionData.renewalYear;
        section.renewalYearEstimatedInd = sectionData.renewalYearEstimatedInd;
        calculateAndSetSectionAge(section);
        section.remainingServiceLife = sectionData.remainingServiceLife;
        section.designLife = sectionData.designLife;
        section.designLifeRemaining = sectionData.designLifeRemaining;
        section.sectionConditionIndex = sectionData.sectionConditionIndex;
        section.isLinkedToSMS = sectionData.isLinkedToSMS;
        if (sectionData.isLinkedToSMS.equals(Boolean.TRUE)) {
            sectionData.externalSystemSectionGuid = stringUtil.getUUID();
        } else if (sectionData.isLinkedToSMS.equals(Boolean.FALSE)) {
            sectionData.externalSystemSectionGuid = "";
        }
        section.externalSystemSectionGuid = sectionData.externalSystemSectionGuid;
        updateSection(section);
        return section;
    }

    public Section updateSectionPaintInformation(SectionPaintInformation sectionPaintInformation) {
        Section section = getSectionById(sectionPaintInformation.sectionId);
        if ((!StringUtil.isEmptyOrNull(sectionPaintInformation.paintedYear)) && (!sectionPaintInformation.paintedInd)) {
            section.paintedInd = true;
        } else {
            section.paintedInd = sectionPaintInformation.paintedInd;
        }
        section.paintedYear = sectionPaintInformation.paintedYear;
        section.paintTypeRef = sectionPaintInformation.paintTypeRef;
        section.remainingPaintLife = sectionPaintInformation.remainingPaintLife;
        updateSection(section);
        return section;
    }

    public List<Section> getSectionsByIds(List<SectionRef> sectionList) {
        List<String> idList = new ArrayList<>();
        sectionList.forEach(record -> idList.add(record.id));
        return sectionDao.findByIds(idList);
    }

    public List<Section> getSectionsByFacilityIds(List<String> facilityIds, String activeStatus) {
        return sectionDao.getSectionsByFacilityIds(facilityIds, activeStatus);
    }

    public List<Section> getSectionsByFloorIds(List<String> floorIds) {
        return sectionDao.getSectionsByFloorIds(floorIds);
    }

    public Attachment saveSectionAttachment(String sectionId, Attachment attachmentToSave) {
        Section section = getSectionById(sectionId);
        if (Objects.isNull(section)) {
            throw new ApplicationException(SECTION_NOT_FOUND);
        }
        boolean attachmentFound = false;
        for (int i = 0; i < section.attachments.size(); i++) {
            if (attachmentToSave.fileRef.fileId.equals(section.attachments.get(i).fileRef.fileId)) {
                section.attachments.set(i, attachmentToSave);
                attachmentFound = true;
                break;
            }
        }
        if (!attachmentFound) {
            section.attachments.add(attachmentToSave);
        }
        updateSection(section);

        return attachmentToSave;
    }

    public boolean removeSectionAttachment(String sectionId, String fileId) {
        Section section = getSectionById(sectionId);
        if (Objects.isNull(section)) {
            throw new ApplicationException(SECTION_NOT_FOUND);
        }

        boolean attachmentFound = false;
        for (int i = 0; i < section.attachments.size(); i++) {
            if (fileId.equals(section.attachments.get(i).fileRef.fileId)) {
                section.attachments.remove(i);
                attachmentFound = true;
                break;
            }
        }
        updateSection(section);

        return attachmentFound;
    }

    public Integer getMaxSectionAttachmentSize() {
        Configuration config = configurationDao.getMaxSectionAttachmentSize();
        return Integer.valueOf(config.value);
    }

    public Section saveNote(String id, Note note) {
        Section section = getSectionById(id);
        if (section == null) {
            throw new ApplicationException(STR_ERR_SECTION_DOES_NOT_EXIST);
        }

        if (!StringUtil.isBlankOrNull(note.noteText)) {
            addOrUpdateNote(section.notes, note);
            section = updateSection(section);
        }
        return section;
    }

    public Section removeNote(String id, String noteId) {
        Section section = getSectionById(id);
        if (section == null) {
            throw new ApplicationException(STR_ERR_SECTION_DOES_NOT_EXIST);
        }

        deleteNote(section.notes, noteId);
        section = updateSection(section);
        return section;
    }

    private void addOrUpdateNote(List<Note> notes, Note note) {
        boolean noteExists = false;

        if (null != note.noteId) {
            for (Note sNote : notes) {
                if (note.noteId.equals(sNote.noteId)) {
                    sNote.noteText = note.noteText;
                    sNote.section = note.section;
                    sNote.firstName = note.firstName;
                    sNote.lastName = note.lastName;
                    sNote.userId = note.userId;
                    sNote.dateModified = note.dateModified;
                    noteExists = true;
                    break;
                }
            }
        }

        if (!noteExists) {
            note.noteId = stringUtil.getUUID();
            note.dateCreated = new Date();
            notes.add(note);
        }
    }

    private void deleteNote(List<Note> notes, String noteId) {
        for (Note note : notes) {
            if (noteId.equals(note.noteId) || note.noteText.equalsIgnoreCase(noteId)) {
                notes.remove(note);
                break;
            }
        }
    }

    public List<AssemblyCategoryRef> getAssemblyCategoriesBySectionId(String sectionId) {
        Section section = getSectionById(sectionId);
        List<ComponentSubtypeHierarchy> componentSubtypeHierarchyList = subtypeHierarchyDao.getComponentSubtypeHierarchyByFacility(section.systemRef, section.subsystemRef);
        List<AssemblyCategoryRef> assemblyCategoryRefList = new ArrayList<>();
        for (ComponentSubtypeHierarchy componentSubtypeHierarchy : componentSubtypeHierarchyList) {
            if (!assemblyCategoryRefList.contains(componentSubtypeHierarchy.assemblyCategoryRef)) {
                assemblyCategoryRefList.add(componentSubtypeHierarchy.assemblyCategoryRef);
            }
        }
        return assemblyCategoryRefList;
    }

    public List<FacilitySubsystemRef> getFacilitySubsystemsByFacilitySystemId(String facilitySystemId) {
        List<ComponentSubtypeHierarchy> componentSubtypeHierarchyList =
                subtypeHierarchyDao.getComponentSubtypeHierarchyByFacilitySystemId(facilitySystemId);
        List<FacilitySubsystemRef> facilitySubsystemRefList = new ArrayList<>();
        for (ComponentSubtypeHierarchy componentSubtypeHierarchy : componentSubtypeHierarchyList) {
            if (!facilitySubsystemRefList.contains(componentSubtypeHierarchy.subsystemRef)) {
                facilitySubsystemRefList.add(componentSubtypeHierarchy.subsystemRef);
            }
        }
        return facilitySubsystemRefList;
    }

    public List<AssemblyCategoryRef> getAssemblyCategoriesByFacilitySystemIdAndFacilitySubsystemId(String facilitySystemId, String facilitySubsystemId) {
        List<ComponentSubtypeHierarchy> componentSubtypeHierarchyList =
                subtypeHierarchyDao.getComponentSubtypeHierarchyByFacilitySystemIdAndFacilitySubsystemId(facilitySystemId, facilitySubsystemId);
        List<AssemblyCategoryRef> assemblyCategoryRefList = new ArrayList<>();
        for (ComponentSubtypeHierarchy componentSubtypeHierarchy : componentSubtypeHierarchyList) {
            if (!assemblyCategoryRefList.contains(componentSubtypeHierarchy.assemblyCategoryRef)) {
                assemblyCategoryRefList.add(componentSubtypeHierarchy.assemblyCategoryRef);
            }
        }
        return assemblyCategoryRefList;
    }

    public List<ComponentSubtypeRef> getComponentSubtypesBySystemHierarchyIds(
            String facilitySystemId,
            String facilitySubsystemId,
            String assemblyCategoryId) {
        List<ComponentSubtypeHierarchy> componentSubtypeHierarchyList =
                subtypeHierarchyDao.getComponentSubtypeHierarchyBySystemHierarchyIds(facilitySystemId, facilitySubsystemId, assemblyCategoryId);
        List<ComponentSubtypeRef> componentSubtypeRefList = new ArrayList<>();
        for (ComponentSubtypeHierarchy componentSubtypeHierarchy : componentSubtypeHierarchyList) {
            if (!componentSubtypeRefList.contains(componentSubtypeHierarchy.componentSubtypeRef)) {
                componentSubtypeRefList.add(componentSubtypeHierarchy.componentSubtypeRef);
            }
        }
        return componentSubtypeRefList;
    }

    public List<ComponentSubtypeRef> getComponentSubtypesForSectionAssemblyCategory(String sectionId, AssemblyCategoryRef assemblyCategoryRef) {
        Section section = getSectionById(sectionId);
        List<ComponentSubtypeRef> componentSubtypeRefs = new ArrayList<>();
        List<ComponentSubtypeHierarchy> componentSubtypeHierarchyList = subtypeHierarchyDao.getComponentSubtypesForSectionAssemblyCategory(section.systemRef, section.subsystemRef, assemblyCategoryRef);
        for (ComponentSubtypeHierarchy componentSubtypeHierarchy : componentSubtypeHierarchyList) {
            if (!componentSubtypeRefs.contains(componentSubtypeHierarchy.componentSubtypeRef)) {
                componentSubtypeRefs.add(componentSubtypeHierarchy.componentSubtypeRef);
            }
        }
        return componentSubtypeRefs;
    }

    public Section updateSectionSystemInformationAndClassification(SectionSystemInformationAndClassification sectionSystemInformationAndClassification) {
        Section section = getSectionById(sectionSystemInformationAndClassification.sectionId);

        if (sectionSystemInformationAndClassification.systemRef != null) {
            section.systemRef = sectionSystemInformationAndClassification.systemRef;
        } else {
            throw new ApplicationException("Invalid System Information. Cannot update the section details.");
        }

        section.systemConditionIndex = sectionSystemInformationAndClassification.systemConditionIndex;
        section.systemReplacementCost = sectionSystemInformationAndClassification.systemReplacementCost;
        section.externalSystemGuid = sectionSystemInformationAndClassification.externalSystemGuid;

        if (sectionSystemInformationAndClassification.subsystemRef != null) {
            section.subsystemRef = sectionSystemInformationAndClassification.subsystemRef;
        } else {
            throw new ApplicationException("Invalid Subsystem Information. Cannot update the section details.");
        }
        section.subsystemConditionIndex = sectionSystemInformationAndClassification.subsystemConditionIndex;
        section.subsystemReplacementCost = sectionSystemInformationAndClassification.subsystemReplacementCost;
        section.externalSubsystemGuid = sectionSystemInformationAndClassification.externalSubsystemGuid;

        section.assemblyCategoryRef = sectionSystemInformationAndClassification.assemblyCategoryRef;
        section.componentSubtypeRef = sectionSystemInformationAndClassification.componentSubtypeRef;

        // reset if any equipments are in section.
        section.assetRefList = new ArrayList<>();
        return updateSection(section);
    }

    public BulkUpdateResult bulkSetSectionsActive(List<String> sectionIds) {
        return bulkUpdateActiveStatus(sectionIds, true);
    }

    public BulkUpdateResult bulkSetSectionsInactive(List<String> sectionIds) {
        return bulkUpdateActiveStatus(sectionIds, false);
    }

    private BulkUpdateResult bulkUpdateActiveStatus(List<String> sectionIds, boolean isActive) {
        if (ListUtil.isEmpty(sectionIds))
            throw new ApplicationException(SECTION_NOT_FOUND);

        List<Section> sections = sectionDao.findByIds(sectionIds);
        if (ListUtil.isEmpty(sections))
            throw new ApplicationException(SECTION_NOT_FOUND);

        List<String> foundSectionIds = sections.stream().map(Section::getId).collect(Collectors.toList());

        int succeedCount = sectionDao.updateSectionsActive(foundSectionIds, isActive);

        BulkUpdateResult result = new BulkUpdateResult();
        if (succeedCount == 0) {
            for (String id : sectionIds) {
                FailedItem failedItem = new FailedItem();
                failedItem.id = id;
                failedItem.errorMsg = "Section status could not be set to " + (isActive ? "Active" : "Inactive");
                result.failedItems.add(failedItem);
            }
        } else if (succeedCount == sectionIds.size()) {
            result.succeedItems = sectionIds;
        } else {
            throw new ApplicationException("The active status for some selected sections failed to update");
        }

        return result;
    }

    public void addAssetRefToSection(String id, AssetRef assetRef) {
        List<AssetRef> assetRefList = new ArrayList<>();
        Section section = getSectionById(id);

        if (section.assetRefList != null) { // blowing on null assetRefList
            assetRefList.addAll(section.assetRefList);
        }

        assetRefList.add(assetRef);
        section.assetRefList = assetRefList;
        updateSection(section);
    }

    public void removeAssetRefFromSection(String id, AssetRef assetRef) {
        List<AssetRef> assetRefList = new ArrayList<>();
        List<AssetRef> removeList = new ArrayList<>();
        Section section = getSectionById(id);

        if (section.assetRefList != null) {
            assetRefList.addAll(section.assetRefList);
        }

        assetRefList.forEach(assetRefl -> {
            String idOld = assetRefl.id;
            String idNew = assetRef.id;
            if (idOld.equals(idNew)) {
                removeList.add(assetRefl);
            }
        });

        assetRefList.removeAll(removeList);
        section.assetRefList = assetRefList;
        updateSection(section);
    }

    public Section updateSectionAssets(String id, List<AssetRef> sectionAssets) {
        Section section = getSectionById(id);
        section.assetRefList = sectionAssets;
        return updateSection(section);
    }

    public ComponentSubtypeHierarchy getComponentSubtypeHierarchyByComponentSubtypeId(String componentSubtypeId) {
        ComponentSubtypeHierarchy componentSubtypeHierarchy = subtypeHierarchyDao.getComponentSubtypeHierarchyByComponentSubtypeId(componentSubtypeId);
        return componentSubtypeHierarchy;
    }

    public ComponentSubtype getComponentSubtypeById(String componentSubtypeId) {
        ComponentSubtype componentSubtype = componentSubtypeDao.findById(componentSubtypeId);
        return componentSubtype;
    }

    public List<CustomField> getAllCustomFields(@NotNull String customizableTypeId) {
        return customFieldDao.getAllCustomFields(customizableTypeId);
    }

    public List<CustomFieldValue> getAllCustomFieldValues(String id) {
        List<CustomField> availableCustomFields = customFieldDao.getAllCustomFields(SECTION_CUSTOMIZABLE_TYPE_ID);

        Section section = StringUtil.isEmptyOrNull(id) ? null : sectionDao.findById(id);
        List<CustomFieldValue> savedCustomFieldValues = section == null ? new ArrayList<>() : section.customFieldValues;

        return customFieldUtil.buildAvailableCustomFieldValues(availableCustomFields, savedCustomFieldValues);
    }

    public CustomField addCustomField(Integer maxCustomFieldRecords,
                                      @NotNull CustomField customField) {
        Integer customFieldRecordCount = customFieldDao.getCustomFieldRecordCount(customField.customizableTypeId);

        if (customFieldRecordCount >= maxCustomFieldRecords) {
            throw new ApplicationException("Custom Field limit has been reached. Only " + maxCustomFieldRecords.toString() + " Custom Fields are allowed");
        }

        CustomField newCustomField = customFieldDao.insert(customField);

        CustomFieldValue newCustomFieldValue = new CustomFieldValue();
        newCustomFieldValue.customFieldRef = new CustomFieldRef();
        newCustomFieldValue.customFieldRef.id = newCustomField.getId();
        newCustomFieldValue.customFieldRef.label = newCustomField.label;
        newCustomFieldValue.customFieldRef.fieldType = newCustomField.fieldType;

        return newCustomField;
    }

    public CustomField updateCustomField(@NotNull CustomField customField) {
        CustomField persistedCustomField = customFieldDao.findById(customField.getId());
        CustomFieldRef customFieldRef = persistedCustomField.getRef();

        if (!persistedCustomField.fieldType.equals(customField.fieldType)) {
            removeCustomFieldRefFromSectionRecords(customFieldRef);
        }

        return customFieldDao.update(customField);
    }

    public void deleteCustomField(@NotNull CustomField customField) {
        customFieldDao.delete(customField);
    }

    public boolean checkIfCustomFieldValuesExist(@NotNull String customFieldId) {
        return sectionDao.checkIfCustomFieldValuesExist(customFieldId);
    }

    public boolean checkDuplicateLabel(String customizableTypeId,
                                       @NotNull String label) {
        List<CustomField> labels = customFieldDao.findByLabel(customizableTypeId, label);

        return !(labels == null || labels.isEmpty());
    }

    public List<CustomFieldValue> saveCustomFieldValues(String id, List<CustomFieldValue> customFieldValues) {
        customFieldUtil.stripNullAndEmptyCustomFieldValues(customFieldValues);
        Section section = sectionDao.saveCustomFieldValues(id, customFieldValues);
        return section.customFieldValues;
    }

    public void removeCustomFieldRefFromSectionRecords(CustomFieldRef customFieldRef) {
        List<Section> sectionList = sectionDao.getSectionRecordsByCustomFieldId(customFieldRef.id);
        for (Section section : sectionList) {
            logger.info("Removing {} {} from Section {}.", EReferences.CUSTOM_FIELD.toString(), customFieldRef.id, section.getId());
            for (CustomFieldValue customFieldValue : section.customFieldValues) {
                if (customFieldValue.customFieldRef.id.equals(customFieldRef.id)) {
                    section.customFieldValues.remove(customFieldValue);
                    sectionDao.saveCustomFieldRefList(section.getId(), section.customFieldValues);
                    break;
                }
            }
        }
    }

    public Section setSectionActive(String id, Boolean status) {
        return sectionDao.setSectionActive(id, status);
    }

    public long setSectionsActiveByFacilityIds(List<String> facilityIds) {
        return sectionDao.setSectionsActiveByFacilityIds(facilityIds);
    }

    public List<Section> getMatchingSections(String facilityId, String systemId, String subsystemId,
                                             String assemblyCategoryId, String componentSubtypeId) {
        return sectionDao.getMatchingSections(facilityId, systemId, subsystemId, assemblyCategoryId, componentSubtypeId);
    }

    public SectionDashboardInfo getSectionDashboardStats() {
        return sectionDao.getSectionDashboardStats(getCurrentUser().currentOrgId);
    }

    public Section updateSectionAdditional(SectionAdditional sectionAdditional) {
        Section section = getSectionById(sectionAdditional.sectionId);
        section.tagRefList = sectionAdditional.tagRefList;
        return updateSection(section);
    }

    public List<Section> getSectionsByAssetIds(List<String> assetIds) {
        return sectionDao.getSectionsByAssetIds(assetIds);
    }

    public Section updateSectionConditions(String sectionId, List<SectionCondition> sectionConditions) {
        Section section = getSectionById(sectionId);
        if (section == null) {
            logger.error(SECTION_NOT_FOUND);
            throw new ApplicationException(SECTION_NOT_FOUND);
        }

        section.sectionConditionList = sectionConditions;
        return sectionDao.update(section);
    }

    public long getSectionStatusCountByFacilityId(String facilityId, Boolean isActive) {
        return sectionDao.getSectionStatusCountByFacilityId(facilityId, isActive);
    }

    public long getActiveSectionCountByAssetId(String assetId) {
        return sectionDao.getActiveSectionCountByAssetId(assetId);
    }
    
    public int syncFacilityManagedByNodeRef(String facilityId, OrganizationRef organizationRef) {
    	return sectionDao.syncFacilityManagedByNodeRef(facilityId, organizationRef);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        int count;
        var refObjectName = dataReferenceUpdate.getRefObjectName();
        String id;
        String updateMessage = "Updated {} {} in {} Section(s)";

        switch (refObjectName) {
            case "CustomFieldRef":
                var customFieldRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), CustomFieldRef.class);
                id = customFieldRef.getId();

                if (Boolean.TRUE.equals(dataReferenceUpdate.getEntityDeleted())) {
                    count = sectionDao.deleteCustomFieldRefs(customFieldRef);
                    logger.info("Deleted {} {} in {} Sections(s)", refObjectName, id, count);
                } else {
                    count = sectionDao.updateCustomFieldRefs(customFieldRef);
                    logger.info(updateMessage, refObjectName, id, count);
                }

                break;
            case "FacilityRef":
                var facilityRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FacilityRef.class);
                id = facilityRef.getId();

                count = sectionDao.updateFacilityRefs(facilityRef);
                logger.info(updateMessage, refObjectName, id, count);

                break;
            case "OrganizationRef":
                var organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                id = organizationRef.getId();

                count = sectionDao.updateOrgRefs(organizationRef);
                logger.info(updateMessage, refObjectName, id, count);

                count = sectionDao.updateAssetRefListNomenclatureRefOrgRef(organizationRef);
                logger.info("Updated {} {} in {} Section Asset Reference Nomenclature(s)", refObjectName, id, count);

                count = customFieldDao.updateOrgRefs(organizationRef);
                logger.info("Updated {} {} in {} CustomField(s)", refObjectName, id, count);

                break;
            case "TagRef":
                var tagRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), TagRef.class);
                id = tagRef.getId();

                count = sectionDao.updateTagRefs(tagRef);
                logger.info(updateMessage, refObjectName, id, count);
                break;
            default:
                logger.warn("no {} case found for switch to update Requirement data reference", refObjectName);
                break;
        }
    }
}
