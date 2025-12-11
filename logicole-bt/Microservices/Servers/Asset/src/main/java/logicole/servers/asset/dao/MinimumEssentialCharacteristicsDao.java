package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristics;
import logicole.common.datamodels.asset.minimumessentialcharacteristics.MinimumEssentialCharacteristicsRef;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class MinimumEssentialCharacteristicsDao extends BaseAssetDao<MinimumEssentialCharacteristics> {
    private static final String COLLECTION_NAME = "MinimumEssentialCharacteristics";
    private static final boolean ALLOW_DELETE = true;

    private static final String JSN_FIELD = "jsn";
    private static final String DEVICE_CODES_FIELD = "deviceCodes";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_REF_ID = MANAGED_BY_NODE_REF + ".id";

    public MinimumEssentialCharacteristicsDao() {
        super(MinimumEssentialCharacteristics.class, COLLECTION_NAME, MinimumEssentialCharacteristicsRef.class, ALLOW_DELETE);
    }

    public List<MinimumEssentialCharacteristics> getAllMinimumEssentialCharacteristicsInScope(OrganizationRef currentNodeRef) {
        Query<MinimumEssentialCharacteristics> query = getQuery();
        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeRef.ancestry, StringUtil.EIncludeEmpty.No);
        if (!currentNodeRef.id.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRef.id.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.criteria(MANAGED_BY_NODE_REF_ID).hasAnyOf(currentNodeAncestorIds);
        }
        return query.asList();
    }

    public MinimumEssentialCharacteristics findByJsn(String jsn, OrganizationRef currentNodeRef) {
        Query<MinimumEssentialCharacteristics> query = getQuery();
        query.field(JSN_FIELD).equal(jsn);
        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeRef.ancestry, StringUtil.EIncludeEmpty.No);
        if (!currentNodeRef.id.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRef.id.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.criteria(MANAGED_BY_NODE_REF_ID).hasAnyOf(currentNodeAncestorIds);
        }
        return query.get();
    }

    public List<MinimumEssentialCharacteristics> findByDeviceCode(String deviceCode, OrganizationRef currentNodeRef) {
        Query<MinimumEssentialCharacteristics> query = getQuery();
        List<String> currentNodeAncestorIds = StringUtil.convertCsvToList(currentNodeRef.ancestry, StringUtil.EIncludeEmpty.No);
        if (!currentNodeRef.id.equals(OrganizationConstants.DEV_ORG_ID)
                && !currentNodeRef.id.equals(OrganizationConstants.ROOT_ORG_ID)) {
            query.criteria(MANAGED_BY_NODE_REF_ID).hasAnyOf(currentNodeAncestorIds);
        }
        if (!StringUtil.isBlankOrNull(deviceCode)) {
            query.field(DEVICE_CODES_FIELD).contains(deviceCode);
        }
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }
}
