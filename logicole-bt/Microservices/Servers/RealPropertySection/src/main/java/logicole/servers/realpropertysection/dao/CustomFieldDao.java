package logicole.servers.realpropertysection.dao;

import logicole.common.datamodels.general.customfield.CustomField;
import logicole.common.datamodels.general.customfield.CustomFieldRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class CustomFieldDao extends BaseSectionDao<CustomField> {

    private static final String COLLECTION_NAME = "CustomField";
    private static final boolean ALLOW_DELETE = true;

    private static final String ID_FIELD = "_id";
    private static final String CUSTOMIZABLE_TYPE_ID = "customizableTypeId";
    private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
    private static final String MANAGED_BY_NODE_ID = MANAGED_BY_NODE_REF + ".id";
    private static final String MANAGED_BY_NODE_REF_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";
    
    public CustomFieldDao() { super(CustomField.class, COLLECTION_NAME, CustomFieldRef.class, ALLOW_DELETE); }

    public List<CustomField> getAllCustomFields(String customizableTypeId) {
        Query<CustomField> query = getQuery();
        query.field(CUSTOMIZABLE_TYPE_ID).equal(customizableTypeId);
        return query.asList();
    }

    public List<CustomField> getCustomFieldRecsForOrganization(String organizationId) {
        Query<CustomField> query = getQuery();
        query.field(MANAGED_BY_NODE_ID).equal(organizationId);
        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
    }

    public List<CustomField> findByLabel(String customizableTypeId, String label) {
        Query<CustomField> query = getQuery();
        query.field(CUSTOMIZABLE_TYPE_ID).equal(customizableTypeId);
        query.field("label").equal(label);
        return query.asList();
    }

    public Integer getCustomFieldRecordCount(String customizableTypeId) {
        Query<CustomField> query = getQuery();
        query.field(CUSTOMIZABLE_TYPE_ID).equal(customizableTypeId);
        return ((Number) query.count()).intValue();
    }
    
}
