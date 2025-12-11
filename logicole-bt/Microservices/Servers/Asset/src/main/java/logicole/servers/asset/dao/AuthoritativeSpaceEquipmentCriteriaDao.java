package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.lookup.AuthoritativeSpaceEquipmentCriteria;
import logicole.common.datamodels.asset.lookup.AuthoritativeSpaceEquipmentCriteriaRef;
import logicole.common.datamodels.organization.OrganizationRef;

import javax.enterprise.context.Dependent;

@Dependent
public class AuthoritativeSpaceEquipmentCriteriaDao extends BaseAssetDao<AuthoritativeSpaceEquipmentCriteria> {
    private static final String COLLECTION_NAME = "AuthoritativeSpaceEquipmentCriteria";
    private static final boolean ALLOW_DELETE = true;

    private static final String JSN_FIELD = "jsn";
    private static final String ROOM_CODE_FIELD = "roomCode";

    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";

    public AuthoritativeSpaceEquipmentCriteriaDao() {
        super(AuthoritativeSpaceEquipmentCriteria.class, COLLECTION_NAME, AuthoritativeSpaceEquipmentCriteriaRef.class, ALLOW_DELETE);
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

}
