package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.BusinessServiceDefinition;
import logicole.common.datamodels.organization.EEngagementModel;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class BusinessServiceDefinitionDao extends BaseOrganizationDao<BusinessServiceDefinition> {

    private static final String COLLECTION_NAME = "BusinessServiceDefinition";

    private static final String ENGAGEMENT_MODEL_DEFINITIONS  = "engagementModelDefinitions";
    private static final String ROLE_REFS  = ".roleRefs";
    private static final String ENGAGEMENT_MODEL  = ".engagementModel";


    public BusinessServiceDefinitionDao() {super(BusinessServiceDefinition.class, COLLECTION_NAME, true);}

    public BusinessServiceDefinition updateRoles(String businessServiceId, EEngagementModel engagementModel, List<RoleRef> roleRefs) {
        Query<BusinessServiceDefinition> query = this.getQuery();
        query.criteria("_id").equal(businessServiceId);
        query.criteria(ENGAGEMENT_MODEL_DEFINITIONS + ENGAGEMENT_MODEL).equal(engagementModel.toString());

        UpdateOperations<BusinessServiceDefinition> ops = this.getDatabaseOperation();

        ops.set(ENGAGEMENT_MODEL_DEFINITIONS + ROLE_REFS , roleRefs);

        return this.findOneAndUpdate(query, ops);
    }

}
