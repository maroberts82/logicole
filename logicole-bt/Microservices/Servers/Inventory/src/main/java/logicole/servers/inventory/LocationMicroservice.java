package logicole.servers.inventory;

import logicole.apis.inventory.ILocationMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.general.Contact;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.inventory.*;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.servers.Microservice;
import logicole.servers.inventory.business.InventoryTree;
import logicole.servers.inventory.business.StorageManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class LocationMicroservice  extends Microservice<StorageManager> implements ILocationMicroserviceApi {

    @Inject
    private StorageManager storageManager;

    @Inject
    private InventoryTree inventoryTree;

    public LocationMicroservice() {
        super("Location");
    }

    @Override
    protected void postConstruct() {
        this.manager = storageManager;
    }


    @Override
    public List<TreeNode<StorageLocation>> getInventorySystemsStorageLocationTrees(String nodeId) {
        return inventoryTree.getInventorySystemsStorageLocationTrees(nodeId);
    }

    @Override
    public List<TreeNode<StorageLocation>> getInventoryStorageLocationTreeByNodeId(String nodeId) {
        return inventoryTree.getInventoryStorageLocationTreeByNodeId(nodeId);
    }

    @Override
    public List<TreeNode<StorageLocation>> getInventoryStorageLocationTree(String inventorySystemId) {
        return inventoryTree.getInventoryStorageLocationTree(inventorySystemId);
    }


    @Override
    public List<TreeNode<StorageLocation>> getInventoryTreeChildren(String parentId) {
        return inventoryTree.getInventoryTreeChildren(parentId);
    }



    @Override
    public List<LocationType> getLocationTypes() {
        return storageManager.getLocationTypes();
    }

    @Override
    public List<LocationTypeRef> getLocationTypeRefs() {
        return storageManager.getLocationTypeRefs();
    }

    @Override
    public StorageLocation lockStorageLocation(String storageLocationId) {
        return storageManager.lockStorageLocation(storageLocationId);
    }

    @Override
    public StorageLocation unlockStorageLocation(String storageLocationId) {
        return storageManager.unlockStorageLocation(storageLocationId);
    }

    @Override
    public StorageLocation setStorageLocationActive(String storageLocationId) {
        return storageManager.setStorageLocationActive(storageLocationId);
    }

    @Override
    public StorageLocation setStorageLocationInactive(String storageLocationId) {
        return storageManager.setStorageLocationInactive(storageLocationId);
    }

    @Override
    public StorageLocation saveStorageLocation(StorageLocation storageLocation) {
        return storageManager.saveStorageLocation(storageLocation);
    }

    @Override
    public StorageLocation saveStorageLocationInfo(StorageLocation storageLocation) {
        return storageManager.saveStorageLocation(storageLocation);
    }

    @Override
    public StorageLocation saveStorageRequirements(StorageLocation storageLocation) {
        return storageManager.saveStorageRequirements(storageLocation);
    }

    @Override
    public StorageLocation createInventorySystemRootStorageLocation(StorageLocation storageLocation) {
        return storageManager.createInventorySystemRootStorageLocation(storageLocation);
    }

    @Override
    public StorageLocation createStorageLocation(StorageLocation storageLocation) {
        return storageManager.createStorageLocation(storageLocation);
    }

    @Override
    public List<InventorySystem> getInventorySystems(String currentUserNodeId) {
        return storageManager.getInventorySystems(currentUserNodeId);
    }

    @Override
    public List<InventorySystem> getInventorySystemsByStatus(String currentUserNodeId, String status) {
        return storageManager.getInventorySystemsByStatus(currentUserNodeId, status);
    }

    @Override
    public SearchResult<InventorySystem> getInventorySystemsSearchResults(SearchInput searchInput) {
        return storageManager.getInventorySystemsSearchResults(searchInput);
    }

    @Override
    public ESearchEngine getInventorySystemSearchEngine() {
        return storageManager.getInventorySystemSearchEngine();
    }

    @Override
    public InventorySystem getInventorySystemById(String inventorySystemId) {
        return storageManager.getSystemById(inventorySystemId);
    }

    @Override
    public StorageLocation getStorageLocationById(String storageLocationId) {
        return storageManager.getStorageLocationById(storageLocationId);
    }

    @Override
    public List<StorageLocation> getStorageLocationsByNodeId(String nodeId) {
        return storageManager.getStorageLocationsByNodeId(nodeId);
    }

    @Override
    public  List<StorageLocationRef> getStorageLocationRefsByNodeId(String nodeId) {
        return storageManager.getStorageLocationRefsByNodeId(nodeId);
    }

    @Override
    public List<StorageLocation> getStorageLocationsByParentId(String parentId) {
        return storageManager.getStorageLocationsByParentId(parentId);
    }

    @Override
    public List<StorageLocationRef> getStorageLocationRefsByParentId(String parentId) {
        return storageManager.getStorageLocationRefsByParentId(parentId);
    }

    @Override
    public InventorySystem createInventorySystem(boolean createStorageLocations, InventorySystem system) {
        return storageManager.createInventorySystem(createStorageLocations, system);
    }

    @Override
    public InventorySystem updateInventorySystem(InventorySystem system) {
        return storageManager.updateInventorySystem(system);
    }

    @Override
    public List<InventorySystemRef> getDescendantInventorySystemRefs(String parentNodeId) {
        return storageManager.getDescendantInventorySystemRefs(parentNodeId);
    }

    @Override
    public InventorySystem getInventorySystemParent(String inventorySystemId) {
        return storageManager.getInventorySystemParent(inventorySystemId);
    }

    @Override
    public boolean hasInventorySystemParent(OrganizationRef nodeRef) {
        return storageManager.hasInventorySystemParent(nodeRef);
    }

    @Override
    public List<StorageLocation> getParentSystemOpenLocationsByNodeRef(OrganizationRef nodeRef) {
        return storageManager.getParentSystemOpenLocationsByNodeRef(nodeRef);
    }

    @Override
    public InventorySystem updateInventorySystemLocationAndLeveling(String id,
                                                                    String defaultLevelingType,
                                                                    String defaultLevelingMethod,
                                                                    Integer defaultInventoryDays,
                                                                    StorageLocationRef defaultLocationRef) {

        InventorySystem system = storageManager.getSystemById(id);
        system.defaultLevelingType = ELevelingType.valueOf(defaultLevelingType);
        system.defaultLevelingMethod = ELevelingMethod.valueOf(defaultLevelingMethod);
        system.defaultInventoryDays = defaultInventoryDays;
        system.defaultLocationRef = defaultLocationRef;
        return storageManager.updateInventorySystem(system);
    }

    @Override
    public InventorySystem updateInventorySystemContact(String id, Contact contact) {
        InventorySystem system = storageManager.getSystemById(id);
        system.pointOfContact = contact;
        return storageManager.updateInventorySystem(system);
    }

    @Override
    public InventorySystem getInventorySystemByCurrentNodeId(String currentOrgId) {
        return storageManager.getInventorySystemByCurrentNodeId(currentOrgId);
    }

    @Override
    public InventorySystem getStorageInventorySystemByCurrentNodeId(String nodeId) {
        return storageManager.getStorageInventorySystemByCurrentNodeId(nodeId);
    }

    @Override
    public StorageLocation getRootStorageLocationByNodeId(String currentOrgId) {
        return storageManager.getRootStorageLocationByNodeId(currentOrgId);
    }

    @Override
    public StorageLocation saveStorageLocationNote(String storageLocationId, Note note) {
        return storageManager.saveStorageLocationNote(storageLocationId, note);
    }

    @Override
    public StorageLocation saveStorageLocationNotes(String storageLocationId, List<Note> notes) {
        return storageManager.saveStorageLocationNotes(storageLocationId, notes);
    }

    @Override
    public StorageLocation saveStorageLocationAttachmentInfo(String storageLocationId, Attachment attachment) {
        return storageManager.saveStorageLocationAttachmentInfo(storageLocationId, attachment);
    }

    @Override
    public StorageLocation removeStorageLocationNote(String storageLocationId,
                                                     String noteId) {
        return storageManager.removeStorageLocationNote(storageLocationId, noteId);
    }

    @Override
    public StorageLocation removeStorageLocationNotes(String storageLocationId,
                                                      List<String> noteIds) {
        return storageManager.removeStorageLocationNotes(storageLocationId, noteIds);
    }

    @Override
    public StorageLocation removeStorageLocationAttachmentInfo(String storageLocationId,
                                                               String fileId) {
        return storageManager.removeStorageLocationAttachmentInfo(storageLocationId, fileId);
    }

    @Override
    public void doDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        storageManager.processDataReferenceUpdate(dataReferenceUpdate);
    }




}
