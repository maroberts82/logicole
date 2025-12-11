package logicole.servers.organization.business;

import logicole.common.datamodels.general.EHDataType;
import logicole.common.datamodels.general.EOverrideOption;
import logicole.common.datamodels.general.HierData;
import logicole.common.datamodels.general.HierDataOverride;
import logicole.common.datamodels.general.HierSourceData;
import logicole.common.datamodels.organization.Organization;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Objects;

@ApplicationScoped
public class OrganizationHierDataManager extends BaseManager {

    @Inject
    private OrganizationManager organizationManager;

    public <T> T getHierDataValue(String nodeId, EHDataType dataType) {
        HierData hierData = getHierData(nodeId, dataType);

        if (hierData == null) return null;

        return  (T) jsonUtil.tryDeserialize(hierData.getJsonData(), dataType.clazz);
    }

    public String getHierDataRawValue(String nodeId, EHDataType dataType) {
        HierData hierData = getHierData(nodeId, dataType);

        if (hierData == null) return null;
        return hierData.getJsonData();
    }

    public <T> void setHierDataValue(String nodeId, EHDataType dataType, T t) {
        setHierDataValue(nodeId, dataType, t, EOverrideOption.RESPECT_OVERRIDES);
    }

    public void setHierDataRawValue(String nodeId, EHDataType dataType, String jsonValue) {
        setHierDataRawValue(nodeId, dataType, jsonValue, EOverrideOption.RESPECT_OVERRIDES);
    }

    public <T> void setHierDataValue(String nodeId, EHDataType dataType, T t, EOverrideOption overrideOption) {
        String jsonValue = jsonUtil.trySerialize(t);
        setHierDataRawValue(nodeId, dataType, jsonValue, overrideOption);
    }

    public void setHierDataRawValue(String nodeId, EHDataType dataType, String jsonValue, EOverrideOption overrideOption) {
        Organization node = getOrganization(nodeId);
        HierData hierData = getHierData(node, dataType);
        if (Objects.isNull(hierData)) {
            hierData = new HierData(dataType, node.getRef());
            hierData.localJson = jsonValue;
            node.gethDataMap().put(dataType.name(), hierData);
        } else {
            node.gethDataMap().get(dataType.name()).localJson = jsonValue;
        }

        saveOrganizationHierData(node);

        addOverrideToHierDataSource(hierData);

        propagateHierData(hierData, overrideOption, node);
    }

    private void saveOrganizationHierData(Organization organization) {
        organizationManager.saveOrganizationHierData(organization);
    }

    private void addOverrideToHierDataSource(HierData hierData) {
        if (hierData.hierSourceData == null || hierData.containingNodeRef == null) return;

        Organization previousSourceOrg = organizationManager.getOrganization(hierData.hierSourceData.containingNodeRef.id);
        if (Objects.nonNull(previousSourceOrg)) {
            previousSourceOrg.gethDataMap().get(hierData.dataType.name()).hierDataOverrides.put(hierData.containingNodeRef.id, new HierDataOverride(hierData));
            saveOrganizationHierData(previousSourceOrg);
        }
    }

    public void clearHierData(String nodeId, EHDataType dataType) {
        clearHierData(nodeId, dataType, EOverrideOption.RESPECT_OVERRIDES);
    }

    public void clearHierData(String nodeId, EHDataType dataType, EOverrideOption overrideOption) {
        Organization node = organizationManager.getOrganization(nodeId);
        HierData hierData = getHierData(node, dataType);

        if (!hierData.isSource()) return;

        String sourceNodeId = hierData.hierSourceData.containingNodeRef.id;
        Organization sourceNode = getOrganization(sourceNodeId);
        HierData sourceHierData = getHierData(sourceNode, dataType);

        sourceHierData.hierDataOverrides.remove(node.getId());
        sourceHierData.hierDataOverrides.putAll(hierData.hierDataOverrides);
        saveOrganizationHierData(sourceNode);

        propagateHierData(sourceHierData, overrideOption, node);

        hierData.localJson = null;
        saveOrganizationHierData(node);
    }

    public void removeHierData(String nodeId, EHDataType dataType) {
        Organization node = organizationManager.getOrganization(nodeId);
        HierData hierData = getHierData(node, dataType);
        if (Objects.nonNull(hierData)) {
            node.gethDataMap().remove(hierData.dataType.name(), hierData);
            organizationManager.saveOrganization(node);
            this.removeChildHierData(hierData, node, node.getId());
        }
    }

    private Organization getOrganization(String id) {
        return organizationManager.getOrganization(id);
    }

    public HierData getHierData(String nodeId, EHDataType dataType) {
        Organization org = this.getOrganization(nodeId);

        return this.getHierData(org, dataType);
    }

    private HierData getHierData(Organization organization, EHDataType dataType) {
        return organization.gethDataMap().get(dataType.name());
    }

    private HierData createHierData(Organization organization, EHDataType dataType, HierSourceData hierSourceData) {
        HierData hierData = new HierData(dataType, organization.getRef());

        if (hierSourceData == null) {
            HierData parentHierData = getParentHierData(dataType, organization);
            if (parentHierData != null) {
                hierSourceData = parentHierData.hierSourceData;
            }
        }

        hierData.hierSourceData = hierSourceData;

        organization.gethDataMap().put(dataType.name(), hierData);
        saveOrganizationHierData(organization);
        return hierData;
    }

    public HierData getParentHierData(EHDataType hdataType, Organization node) {
        if (StringUtil.isEmptyOrNull(node.getParentId())) return null;

        Organization parentNode = getOrganization(node.getParentId());
        return getHierData(parentNode, hdataType);
    }

    public void propagateHierData(HierData hierData, EOverrideOption overrideOption, Organization organization) {
        HierSourceData hierSourceData = new HierSourceData(hierData);
        if (Objects.nonNull(organization.getChildIds()) && !organization.getChildIds().isEmpty()) {
            for (String childId : organization.getChildIds()) {
                Organization child = this.getOrganization(childId);
                logger.info("Propagating {} to child {}", hierData, child);

                HierData childHierData = child.getHierData(hierData.dataType);
                if (childHierData == null) {
                    logger.info("    Created HierData");
                    createHierData(child, hierData.dataType, hierSourceData);
                    propagateHierData(hierData, overrideOption, child);
                } else {
                    if (!childHierData.isSource() || overrideOption == EOverrideOption.IGNORE_OVERRIDES) {
                        logger.info("   Existing HierData ... setting source");
                        childHierData.hierSourceData = hierSourceData;
                        saveOrganizationHierData(child);
                        propagateHierData(hierData, overrideOption, child);
                    } else {
                        logger.info("   Existing HierData As Source");
                    }
                }
            }
        }
    }

    private void removeChildHierData(HierData hierData, Organization organization, String containingNodeId) {
        if (Objects.nonNull(organization.getChildIds()) && !organization.getChildIds().isEmpty()) {
            for (String childId : organization.getChildIds()) {
                Organization child = this.getOrganization(childId);

                HierData childHierData = child.getHierData(hierData.dataType);
                if (Objects.nonNull(childHierData) && Objects.nonNull(childHierData.hierSourceData) &&
                        childHierData.hierSourceData.containingNodeRef.id.equalsIgnoreCase(containingNodeId)) {
                    child.gethDataMap().remove(hierData.dataType.name());
                    child = organizationManager.saveOrganization(child);

                }
                removeChildHierData(hierData, child, containingNodeId);
            }
        }
    }
}
