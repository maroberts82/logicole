package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTreeStructure;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Dependent
public class OrganizationTreeStructureDao extends BaseOrganizationDao<OrganizationTreeStructure> {

    private static final String COLLECTION_NAME = "NodeTreeStructure";
    private static final String NODE_ID = "nodeRef.id";
    private static final String NODE_TYPE_ID = "nodeTypeRef.id";
    private static final String NODE_TYPE_LEVEL = "nodeTypeRef.level";

    public OrganizationTreeStructureDao() {
        super(OrganizationTreeStructure.class, COLLECTION_NAME, true);
    }

    public List<OrganizationTreeStructure> getAllowedChildTypes(String agencyOrgId, String orgTypeId) {
        Query<OrganizationTreeStructure> query = getQuery();
        query.field(NODE_ID).equal(agencyOrgId);
        query.field(NODE_TYPE_ID).equal(orgTypeId);
        return query.asList();
    }

    public List<OrganizationTreeStructure> getOrganizationTreeStructures(String orgId) {
        Query<OrganizationTreeStructure> query = getQuery();
        query.field(NODE_ID).equal(orgId);
        query.order(NODE_TYPE_LEVEL);
        return query.asList();
    }

    public OrganizationRef getOrganizationRefIncludedInAncestry(String ancestry) {
        String ancestryValue = ancestry.startsWith(",") ? ancestry.substring(1) : ancestry;
        List<String> list = Arrays.asList(ancestryValue.split(","));
        Query<OrganizationTreeStructure> query = getQuery();
        query.field(NODE_ID).in(list);
        OrganizationTreeStructure treeStructure = (OrganizationTreeStructure) query.asList().get(0);
        return Objects.nonNull(treeStructure) ? treeStructure.nodeRef : null;
    }

    public boolean hasNodeStructure(String organizationId) {
        Query<OrganizationTreeStructure> query = getQuery();
        query.field(NODE_ID).equal(organizationId);
        return query.count() > 0;
    }


}
