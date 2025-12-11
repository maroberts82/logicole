package logicole.servers.inventory.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.inventory.dao.*;
import logicole.servers.inventory.util.InventoryNoteUtil;
import org.bson.Document;

import java.util.*;
import java.util.stream.Collectors;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class StorageManager extends BaseManager {
    @Inject
    InventoryNoteUtil inventoryNoteUtil;
    @Inject
    InventorySystemDao inventorySystemDao;
    @Inject
    StorageLocationDao storageLocationDao;
    @Inject
    LocationTypeDao locationTypeDao;
    @Inject
    RecordManager recordManager;
    @Inject
    ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private InventoryTree inventoryTree;
    @Inject
    private StringUtil stringUtil;

    public List<InventorySystem> getInventorySystems(String currentUserNodeId) {
        return inventorySystemDao.getInventorySystemsByNodeAncestry(currentUserNodeId);
    }

    public List<InventorySystem> getInventorySystemsByStatus(String currentUserNodeId, String status) {
        return inventorySystemDao.getInventorySystemsByNodeAncestryAndStatus(currentUserNodeId, status);
    }

    public InventorySystem getSystemById(String inventorySystemId) {
        return inventorySystemDao.findById(inventorySystemId);
    }

    public InventorySystem getInventorySystemByCurrentNodeId(String currentOrgId) {
        return inventorySystemDao.getSystemByCurrentNodeId(currentOrgId);
    }

    public InventorySystem getStorageInventorySystemByCurrentNodeId(String nodeId) {
        InventorySystem system = inventorySystemDao.getSystemByCurrentNodeId(nodeId);
        if (system.systemType == ESystemType.STORAGE) {
            return system;
        } else {
            List<String> ancestryList = new ArrayList<>(Arrays.asList(system.nodeRef.ancestry.split(",")));
            return inventorySystemDao.getRootInventorySystem(ancestryList);
        }
    }


    public StorageLocation getRootStorageLocationByNodeId(String currentOrgId) {
        StorageLocation rootStorageLocation = null;
        InventorySystem system = inventorySystemDao.getSystemByCurrentNodeId(currentOrgId);
        if (!Objects.isNull(system)) {
            rootStorageLocation = storageLocationDao.getRootStorageLocation(system.getId());
        }
        return rootStorageLocation;
    }


    public StorageLocation getStorageLocationById(String storageLocationId) {
        return storageLocationDao.findById(storageLocationId);
    }

    public List<StorageLocation> getStorageLocationsByNodeId(String nodeId) {
        StorageLocation rootLocation;
        List<StorageLocation> storageLocations = new ArrayList<>();
        InventorySystem system = inventorySystemDao.getSystemByCurrentNodeId(nodeId);
        if (!Objects.isNull(system)) {
            rootLocation = storageLocationDao.getRootStorageLocation(system.getId());
            if (!Objects.isNull(rootLocation)) {
                storageLocations = storageLocationDao.getStorageLocationsByAncestry(rootLocation.getId());
            } else {
                InventorySystem parentSystem = this.getInventorySystemParent(system.getId());
                if (!Objects.isNull(parentSystem)) {
                    rootLocation = storageLocationDao.getRootStorageLocation(parentSystem.getId());
                    storageLocations = storageLocationDao.getAllowedStorageLocations(system.getId(), rootLocation.getId());
                }
            }
        }
        return storageLocations;
    }

    public List<StorageLocationRef>  getStorageLocationRefsByNodeId(String nodeId)  {
        List<StorageLocationRef> storageLocationRefs = getStorageLocationsByNodeId(nodeId).stream()
                .map(sa -> sa.getRef()).collect(Collectors.toList());
        storageLocationRefs.sort(Comparator.comparing(o -> o.name));
        return storageLocationRefs;
    }

    public List<StorageLocation> getStorageLocationsByParentId(String parentId) {
        return storageLocationDao.getStorageLocationsByInventorySystemId(parentId);
    }

    public List<StorageLocationRef> getStorageLocationRefsByParentId(String parentId) {
        List<StorageLocationRef> storageLocationRefs = storageLocationDao.getStorageLocationsByInventorySystemId(parentId).stream()
                .map(sa -> sa.getRef()).collect(Collectors.toList());
        storageLocationRefs.sort(Comparator.comparing(o -> o.name));
        return storageLocationRefs;
    }

    public List<LocationType> getLocationTypes() {
        return locationTypeDao.findAll();
    }

    public List<LocationTypeRef> getLocationTypeRefs() {
        return locationTypeDao.findAll().stream()
                .map(sa -> sa.getRef()).collect(Collectors.toList());
    }


    StorageLocation updateStorageLocationActiveStatus(String storageLocationId, Boolean isActive) {
        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        storageLocation.isActive = isActive;
        StorageLocation retval = storageLocationDao.update(storageLocation);

        List<StorageLocation> locationList = storageLocationDao.getStorageLocationsByInventorySystemId(storageLocationId);
        for (StorageLocation location : locationList) {
            location.isActive = isActive;
            storageLocationDao.update(location);
        }

        return retval;
    }

    public StorageLocation setStorageLocationActive(String storageLocationId) {
        return updateStorageLocationActiveStatus(storageLocationId, true);
    }

    public StorageLocation setStorageLocationInactive(String storageLocationId) {
        return updateStorageLocationActiveStatus(storageLocationId, false);
    }

    StorageLocation updateStorageLocationLockedStatus(String storageLocationId, boolean isLocked) {

        List<StorageLocation> locationList = storageLocationDao.getStorageLocationsByAncestry(storageLocationId);
        for (StorageLocation location : locationList) {
            if (location.countInProgress != null && !location.countInProgress) {
                location.isLocked = isLocked;
                storageLocationDao.update(location);

                // Lock or unlock items at location
                if (isLocked) {
                    recordManager.lockAllStorageRecordsForLocation(location.getId());
                } else {
                    recordManager.unlockAllStorageRecordsForLocation(location.getId());
                }
            }
        }


        return storageLocationDao.findById(storageLocationId);
    }

    public StorageLocation updateLocationCountInProgress(String locationId, Boolean countInProgress) {
        List<StorageLocation> locationList = storageLocationDao.getStorageLocationsByAncestry(locationId);
        for (StorageLocation location : locationList) {
            location.isLocked = countInProgress;
            location.countInProgress = countInProgress;
            storageLocationDao.update(location);
        }
        return storageLocationDao.findById(locationId);
    }


    public StorageLocation lockStorageLocation(String storageLocationId) {
        return updateStorageLocationLockedStatus(storageLocationId, true);
    }

    public StorageLocation unlockStorageLocation(String storageLocationId) {
        return updateStorageLocationLockedStatus(storageLocationId, false);
    }

    public StorageLocation saveStorageLocation(StorageLocation storageLocation) {
        return storageLocationDao.update(storageLocation);
    }

    public StorageLocation saveStorageRequirements(StorageLocation storageLocation) {
        StorageLocation persistedStorageLocation = storageLocationDao.findById(storageLocation.getId());

        return storageLocationDao.update(persistedStorageLocation);
    }

    public List<StorageLocation> getParentSystemOpenLocationsByNodeRef(OrganizationRef nodeRef) {
        InventorySystem system = this.getInventorySystemByCurrentNodeId(nodeRef.id);
      //  InventorySystem parentSystem = this.getParentInventorySystemByNodeRef(nodeRef);
        List<StorageLocation> storageLocations = new ArrayList<>();
        if (!Objects.isNull(system)) {
            storageLocations = storageLocationDao.getOpenStorageLocationsByInventorySystemId(system.getId());
        }
        return  storageLocations;
    }

    public StorageLocation createInventorySystemRootStorageLocation(StorageLocation storageLocation) {
        if (!StringUtil.isEmptyOrNull(storageLocation.parentId)) {
            throw new ApplicationException("The root location cannot have a parent");
        }
        if (Objects.isNull(storageLocation.inventorySystemRef)) {
            throw new ApplicationException("A location must have an inventory system reference");
        }
        storageLocation.allowItemStorage = false;
        storageLocation.isActive = true;
        storageLocation.isLocked = false;
        storageLocation.countInProgress = false;
        if (Objects.isNull(storageLocation.locationTypeRef)) {
            storageLocation.locationTypeRef = locationTypeDao.getStandardLocationType().getRef();
        }
        return storageLocationDao.insert(storageLocation);
    }


    public StorageLocation createStorageLocation(StorageLocation storageLocation) {
        if (StringUtil.isEmptyOrNull(storageLocation.parentId)) {
            throw new ApplicationException("Child must have a parent");
        }
        storageLocation.isActive = true;
        storageLocation.isLocked = false;
        storageLocation.countInProgress = false;

        StorageLocation savedStorageLocation = storageLocationDao.insert(storageLocation);
        this.addStorageLocationChildToStorageLocationParent(savedStorageLocation);
        return storageLocationDao.findById(savedStorageLocation.getId());
    }

    private void addStorageLocationChildToStorageLocationParent(StorageLocation child) {

        List<String> children = new ArrayList<>();

        StorageLocation parent = storageLocationDao.findById(child.parentId);
        if (parent != null) {
            if (parent.childIds != null && !parent.childIds.isEmpty()) {
                children.addAll(parent.childIds);
            }
            children.add(child.getId());
            parent.childIds = children;

            storageLocationDao.update(parent);
            // todo this will be valid and needed for moving storage areas

            // if (child.childIds != null && !child.childIds.isEmpty()) {
            //    storageLocationDao.reSyncAncestry();
            // } else {
            child.ancestry = String.format("%s%s,", parent.ancestry, child.getId());
            // need to do this for moving also
            child.hierarchy = inventoryTree.getInventoryHierarchyAsString(child);
            child.inventorySystemRef = parent.inventorySystemRef;
            storageLocationDao.update(child);
            // }

        } else {
            throw new ApplicationException("Cannot find parent");
        }
    }


    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if(config != null)
            return config.value;
        else
            return null;
    }

    public ESearchEngine getInventorySystemSearchEngine() {
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("inventorySystemSearchEngine")));
    }

    public SearchResult<InventorySystem> getInventorySystemsSearchResults(SearchInput searchInput) {
        SearchResult<InventorySystem> searchResult = new SearchResult<>();
        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("inventorySystemTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("inventorySystemTextSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("inventorySystemTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("inventorySystemTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("inventorySystemTextSearchSortFields"));
        searchResult.limit = searchHelper.getSearchResultLimit((getConfigValue("searchResultLimit")));
        List<Document> returnDocuments = inventorySystemDao.aggregateSearch(searchInput, textSearchFields,
                criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, InventorySystem.class, searchResult);

        SearchResult<InventorySystem> convertedResult = searchResult;

        if (!ListUtil.isEmpty(convertedResult.results)) {
            List<InventorySystem> records = convertedResult.results;
            convertedResult.results = records;
        }
        return convertedResult;

    }

    public InventorySystem createInventorySystem(boolean createStorageLocations, InventorySystem system) {
        system.isActive = true;
        this.setInventorySystemContactId(system);
        InventorySystem persistedSystem = inventorySystemDao.save(system);
        if (createStorageLocations) {
            StorageLocation rootLocation = this.createRootLocation(persistedSystem);

        } else {
            StorageLocation customerLocation = this.createCustomerLocation(system);
            StorageLocation defaultLocation = this.createDefaultStorageLocation(customerLocation);
            StorageLocationRef defaultLocationRef = defaultLocation.getRef();
            persistedSystem.defaultLocationRef = defaultLocationRef;

            persistedSystem.pickListLayout.breakBy = "Location";
            persistedSystem.pickListLayout.sortPrimary = "ItemID";
            persistedSystem.inventoryPlanningConfiguration = "Location";
            persistedSystem = inventorySystemDao.update(persistedSystem);
        }
        return persistedSystem;
    }

    private StorageLocation createRootLocation(InventorySystem system) {
        StorageLocation storageLocation = new StorageLocation();
        storageLocation.parentId = null;
        storageLocation.inventorySystemRef = system.getRef();
        storageLocation.hierarchy = String.format("* %s", system.name);
        storageLocation.allowItemStorage = false;
        storageLocation.description = system.description;
        storageLocation.name = system.name;
        storageLocation = storageLocationDao.insert(storageLocation);
        storageLocation.ancestry = String.format(",%s,", storageLocation.getId());
        storageLocation = storageLocationDao.update(storageLocation);
        return storageLocation;
    }


    private StorageLocation createCustomerLocation(InventorySystem system) {
        StorageLocation storageLocation = new StorageLocation();
        storageLocation.parentId = null;
        storageLocation.inventorySystemRef = system.getRef();
        storageLocation.hierarchy = String.format("* %s", system.name);
        storageLocation.allowItemStorage = false;
        storageLocation.isActive = true;
        storageLocation.description = system.description;
        storageLocation.name = system.name;
        storageLocation = storageLocationDao.insert(storageLocation);
       // storageLocation.ancestry = String.format("%s%s,", system.getAncestryPosition(), storageLocation.getId());
        storageLocation.ancestry = String.format(",%s,", storageLocation.getId());
        storageLocation = storageLocationDao.update(storageLocation);
        return storageLocation;
    }


    private StorageLocation createDefaultStorageLocation(StorageLocation parentLocation) {
        StorageLocation storageLocation = new StorageLocation();
        storageLocation.parentId = parentLocation.getId();
        storageLocation.isActive = true;
        storageLocation.isLocked = false;
        storageLocation.allowItemStorage = true;
        storageLocation.description = "Default Location";
        storageLocation.name = "Default Location";
        if (Objects.isNull(storageLocation.locationTypeRef)) {
            storageLocation.locationTypeRef = locationTypeDao.getStandardLocationType().getRef();
        }
        StorageLocation persistedStorageLocation = storageLocationDao.insert(storageLocation);
        this.addStorageLocationChildToStorageLocationParent(persistedStorageLocation);
        return persistedStorageLocation;
    }


    private void setInventorySystemContactId(InventorySystem inventorySystem) {
        if (!Objects.isNull(inventorySystem.pointOfContact)) {
            inventorySystem.pointOfContact.contactId = stringUtil.getUUID();
        }
    }

    public InventorySystem updateInventorySystem(InventorySystem system) {
        InventorySystem beforeUpdatingSystem = inventorySystemDao.findById(system.getId());
        String previousPlanningConfiguration;
        if (!Objects.isNull(beforeUpdatingSystem)) {
            previousPlanningConfiguration = beforeUpdatingSystem.inventoryPlanningConfiguration;

            if (!previousPlanningConfiguration.equalsIgnoreCase(system.inventoryPlanningConfiguration)) {
               List<InventoryRecord> records = recordManager.getRecordsByOrgId(system.nodeRef.id);
               if (!records.isEmpty()) {
                   system.inventoryPlanningConfiguration = previousPlanningConfiguration;
               }
            }
        }
        if (system.materialOwnershipType.getDisplayText().equalsIgnoreCase("Logistics")) {
            system.systemType = ESystemType.LOG;
        } else if (system.materialOwnershipType.getDisplayText().equalsIgnoreCase("Customer")) {
            system.systemType = ESystemType.CUSTOMER;
        }
        return inventorySystemDao.update(system);
    }

    public List<InventorySystemRef> getDescendantInventorySystemRefs(String parentNodeId) {
        return inventorySystemDao.getInventorySystemsByNodeAncestryExcludeParent(parentNodeId).stream()
                .map(sa -> sa.getRef()).collect(Collectors.toList());
    }

    public boolean hasInventorySystemParent(OrganizationRef nodeRef) {
        String[] aa = nodeRef.ancestry.split(",");
        List<String> ancestryList = new ArrayList<>(Arrays.asList(aa));
        return inventorySystemDao.hasParentInventorySystem(ancestryList, nodeRef.id);
    }

    InventorySystem getParentInventorySystemByNodeRef(OrganizationRef nodeRef) {
        String[] aa = nodeRef.ancestry.split(",");
        List<String> ancestryList = new ArrayList<>(Arrays.asList(aa));
        return inventorySystemDao.getParentInventorySystem(ancestryList, nodeRef.id);
    }


    public InventorySystem getInventorySystemParent(String inventorySystemId) {
        InventorySystem system = inventorySystemDao.findById(inventorySystemId);
        String[] aa = system.nodeRef.ancestry.split(",");
        List<String> ancestryList = new ArrayList<>(Arrays.asList(aa));
        return inventorySystemDao.getParentInventorySystem(ancestryList, system.nodeRef.id);
    }

    // Notes and Attachments

    public StorageLocation saveStorageLocationNote(String storageLocationId, Note note) {

        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        if (storageLocation == null) {
            throw new ApplicationException("Unable to save StorageLocation note; StorageLocation not found.");
        }

        // Add the new Note
        if (storageLocation.notes == null) {
            storageLocation.notes = new ArrayList<>();
        }
        inventoryNoteUtil.addNewNoteToExistingList(storageLocation.notes, note);

        return storageLocationDao.update(storageLocation);
    }

    public StorageLocation saveStorageLocationNotes(String storageLocationId, List<Note> notes) {

        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        if (storageLocation == null) {
            throw new ApplicationException("Unable to save StorageLocation note. StorageLocation not found.");
        }

        // Add the new Notes
        if (storageLocation.notes == null) {
            storageLocation.notes = new ArrayList<>();
        }
        inventoryNoteUtil.addMultipleNotesToExistingList(storageLocation.notes, notes);

        return storageLocationDao.update(storageLocation);
    }

    public StorageLocation saveStorageLocationAttachmentInfo(String storageLocationId, Attachment attachmentInfo) {

        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        if (storageLocation == null) {
            throw new ApplicationException("Unable to save StorageLocation attachment info. StorageLocation not found.");
        }

        // Add attachment info to StorageLocation
        if (storageLocation.attachments == null) {
            storageLocation.attachments = new ArrayList<>();
        }
        storageLocation.attachments.add(attachmentInfo);

        return storageLocationDao.update(storageLocation);
    }

    public StorageLocation removeStorageLocationNote(String storageLocationId, String noteId) {

        StorageLocation retval;

        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        if (storageLocation == null) {
            throw new ApplicationException("Unable to remove StorageLocation note. StorageLocation not found.");
        }

        if (storageLocation.notes != null) {
            inventoryNoteUtil.removeNoteFromList(storageLocation.notes, noteId);
            retval = storageLocationDao.update(storageLocation);
        } else {
            retval = storageLocation;
        }

        return retval;
    }

    public StorageLocation removeStorageLocationNotes(String storageLocationId, List<String> noteIds) {

        StorageLocation retval;

        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        if (storageLocation == null) {
            throw new ApplicationException("Unable to remove StorageLocation note. StorageLocation not found.");
        }

        if (storageLocation.notes != null) {
            inventoryNoteUtil.removeMultipleNotesFromList(storageLocation.notes, noteIds);
            retval = storageLocationDao.update(storageLocation);
        } else {
            retval = storageLocation;
        }

        return retval;
    }

    public StorageLocation removeStorageLocationAttachmentInfo(String storageLocationId, String fileId) {

        Attachment attachmentToRemove = null;

        StorageLocation storageLocation = storageLocationDao.findById(storageLocationId);
        if (storageLocation == null) {
            throw new ApplicationException("Unable to remove StorageLocation attachment info. StorageLocation not found.");
        }

        // Remove attachment from StorageLocation
        if (storageLocation.attachments != null) {
            for (Attachment a : storageLocation.attachments) {
                if (a.fileRef != null &&
                        a.fileRef.id.equals(fileId)) {
                    attachmentToRemove = a;
                    break;
                }
            }
        }

        // If fileId not found, throw ApplicationException (rather than a 500 error downstream from the FileManageR)
        if (attachmentToRemove == null) {
            throw new ApplicationException(
                    String.format("Unable to remove StorageLocation attachment. FileId %s not found.", fileId));
        }

        storageLocation.attachments.remove(attachmentToRemove);

        return storageLocationDao.update(storageLocation);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        String name = dataReferenceUpdate.getRefObjectName();
        switch (name) {
            case "OrganizationRef":
                OrganizationRef organizationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                this.updateOrganizationRefsInInventorySystems(organizationRef);
                break;
            case "StorageLocationRef":
                StorageLocationRef storageLocationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), StorageLocationRef.class);
                this.updateDefaultStorageLocationRefInInventorySystems(storageLocationRef);
                break;
            case "InventorySystemRef":
                InventorySystemRef inventorySystemRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), InventorySystemRef.class);
                this.updateInventorySystemRefsInStorageLocations(inventorySystemRef);
                break;
            case "LocationTypeRef": // applicable?
                LocationTypeRef locationTypeRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), LocationTypeRef.class);
                this.updateLocationTypeRefInStorageLocations(locationTypeRef);
                break;
            default:
                // do nothing
                break;

        }
    }

    private int updateOrganizationRefsInInventorySystems(OrganizationRef ref) {
        return inventorySystemDao.updateSystemNodeRef(ref);
    }

    private int updateDefaultStorageLocationRefInInventorySystems(StorageLocationRef ref) {
        return inventorySystemDao.updateDefaultStorageLocationRef(ref);
    }


    private void updateInventorySystemRefsInStorageLocations(InventorySystemRef systemRef) {
        storageLocationDao.updateSystemRef(systemRef);
       // storageLocationDao.updateManagingSystemRefs(systemRef);
    }

    private void updateLocationTypeRefInStorageLocations(LocationTypeRef locationTypeRef) {
        this.storageLocationDao.updateLocationTypeRef(locationTypeRef);
    }

}
