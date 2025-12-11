package logicole.servers.inventory.business;

import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.inventory.*;
import logicole.servers.inventory.dao.*;

import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;


@ApplicationScoped
public class InventoryTree {

    @Inject
    private StorageLocationDao storageLocationDao;

    @Inject
    InventorySystemDao inventorySystemDao;

//     NEW Tree Stuff


    public List<TreeNode<StorageLocation>> getInventorySystemsStorageLocationTrees(String nodeId) {
        ArrayList<TreeNode<StorageLocation>> nodes = new ArrayList<>();
        InventorySystem currentUserInventorySystem = inventorySystemDao.getSystemByCurrentNodeId(nodeId);
        // need a root parent system - we're looking for locations
        if (!inventorySystemDao.isRootInventorySystem(nodeId)) {
            nodeId = getParentInventorySystemNodeId(nodeId);
        }
        if (!Objects.isNull(nodeId)) {
            List<InventorySystem> systems = inventorySystemDao.getInventorySystemsByNodeAncestry(nodeId);
            this.orderSystemNodes(systems);
            for (InventorySystem system : systems) {
                if (currentUserInventorySystem.nodeRef.getId().equals(nodeId)) {
                    nodes.add(this.getInventorySystemTreeNode(system.getId()));
                } else {
                    if (system.getId().equals(currentUserInventorySystem.getId()) || system.nodeRef.getId().equals(nodeId)) {
                        nodes.add(this.getInventorySystemTreeNode(system.getId()));
                    }
                }
            }
        }

        return nodes;

    }

    private String getParentInventorySystemNodeId(String childNodeId) {
        String parentNodeId = null;
        InventorySystem childSystem = inventorySystemDao.getSystemByCurrentNodeId(childNodeId);
        if (!Objects.isNull(childSystem)) {
            List<String> childAncestry = new ArrayList<>(Arrays.asList(childSystem.nodeRef.ancestry.split(",")));
            InventorySystem parentSystem = inventorySystemDao.getParentInventorySystem(childAncestry, childNodeId);
            if (!Objects.isNull(parentSystem)) {
                parentNodeId = parentSystem.nodeRef.id;
            }
        }
        return parentNodeId;
    }

    public List<TreeNode<StorageLocation>> getInventoryStorageLocationTreeByNodeId(String nodeId) {
        ArrayList<TreeNode<StorageLocation>> nodes = new ArrayList<>();
        TreeNode<StorageLocation> treeNode = new TreeNode<>();
        InventorySystem ownerSystem = inventorySystemDao.getSystemByCurrentNodeId(nodeId);
        StorageLocation rootLocation = storageLocationDao.getRootStorageLocation(ownerSystem.getId());
        if (!Objects.isNull(rootLocation)) {
            treeNode.setRootNode(rootLocation);
            for (String childId : rootLocation.getChildIds()) {
                this.addChildToParent(childId, rootLocation.getId(), treeNode);
            }
            nodes.add(treeNode);
            treeNode.children.sort((a, b) -> a.data.name.compareToIgnoreCase(b.data.name));
        }
        return nodes;

    }


    private TreeNode<StorageLocation> getInventorySystemTreeNode(String inventorySystemId) {
        TreeNode<StorageLocation> treeNode = new TreeNode<>();
        StorageLocation rootLocation = storageLocationDao.getRootStorageLocation(inventorySystemId);
        if (!Objects.isNull(rootLocation)) {
            treeNode.setRootNode(rootLocation);
            for (String childId : rootLocation.getChildIds()) {
                this.addChildToParent(childId, rootLocation.getId(), treeNode);
            }
            treeNode.children.sort((a, b) -> a.data.name.compareToIgnoreCase(b.data.name));
        }
        return treeNode;
    }


    public List<TreeNode<StorageLocation>> getInventoryStorageLocationTree(String inventorySystemId) {
        ArrayList<TreeNode<StorageLocation>> nodes = new ArrayList<>();
        TreeNode<StorageLocation> treeNode = new TreeNode<>();
        StorageLocation rootLocation = storageLocationDao.getRootStorageLocation(inventorySystemId);
        treeNode.setRootNode(rootLocation);
        for (String childId : rootLocation.getChildIds()) {
          this.addChildToParent(childId, rootLocation.getId(), treeNode);
        }
        nodes.add(treeNode);
        treeNode.children.sort((a, b) -> a.data.name.compareToIgnoreCase(b.data.name));

        return nodes;

    }

    private void addChildToParent(String childId, String parentId, TreeNode<StorageLocation> treeNode) {
        StorageLocation childLocation = storageLocationDao.findById(childId);
        TreeNode<StorageLocation> innerChildNode = new TreeNode<>(childLocation, treeNode, false);
        treeNode.addChild(innerChildNode, parentId);
    }


    private void setStorageLocationTree(String parentId, TreeNode<StorageLocation> treeNode) {
        List<StorageLocation> storageLocations = storageLocationDao.getStorageLocationsByParentId(parentId);
        for (StorageLocation storageLocation : storageLocations) {
            TreeNode<StorageLocation> innerChildNode = new TreeNode<>(storageLocation, treeNode, true);
            treeNode.addChild(innerChildNode, storageLocation.getId());
            this.setStorageLocationTree(storageLocation.getId(), innerChildNode);

        }
    }



    public List<TreeNode<StorageLocation>> getInventoryTreeChildren(@NotNull String parentId) {
        List<TreeNode<StorageLocation>> childNodes = new ArrayList<>();
        List<StorageLocation> storageLocations = storageLocationDao.getStorageLocationsByParentId(parentId);
        for (StorageLocation storageLocation : storageLocations) {
            TreeNode<StorageLocation> storageLocationChildNode = new TreeNode<>(storageLocation, null, false);
            childNodes.add(storageLocationChildNode);
        }
        return childNodes;
    }


    String getInventoryHierarchyAsString(StorageLocation storageLocation) {
        StringBuilder builder = new StringBuilder(150);

        storageLocation.ancestry = storageLocation.ancestry.startsWith(",") ? storageLocation.ancestry.substring(1) : storageLocation.ancestry;
        List<String> ancestryIds = Arrays.asList(storageLocation.ancestry.split(","));

        int hierarchyCount = 0;
        for (String ancestryId : ancestryIds) {
            if (ancestryId != null && !ancestryId.isEmpty()) {

                StorageLocation child = storageLocationDao.findById(ancestryId);
                if (!Objects.isNull(child) && !Objects.isNull(child.parentId)) {
                    if (hierarchyCount == 0) {
                        builder.append(String.format("%s", child.name));
                    } else {
                        builder.append(String.format("/%s", child.name));
                    }
                    hierarchyCount++;
                }
            }
        }
        return builder.toString();
    }

    private void orderSystemNodes(List<InventorySystem> systems) {
        Comparator<InventorySystem> comparator = Comparator.comparing(InventorySystem::getAncestryPosition);
        comparator.thenComparing(n -> n.name);
        systems.sort(comparator);
    }


}
