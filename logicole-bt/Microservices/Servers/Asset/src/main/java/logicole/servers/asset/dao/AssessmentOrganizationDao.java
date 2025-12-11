package logicole.servers.asset.dao;

import logicole.common.datamodels.asset.management.AssessmentOrganization;
import logicole.common.datamodels.asset.management.AssessmentOrganizationRef;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.ref.ReferenceObject;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class AssessmentOrganizationDao extends BaseAssetDao<AssessmentOrganization> {
    
    private static final String COLLECTION_NAME = "AssessmentOrganization";
    private static final boolean ALLOW_DELETE = false;
    
    public AssessmentOrganizationDao() {  super(AssessmentOrganization.class, COLLECTION_NAME, AssetRef.class, ALLOW_DELETE); }
    
    public List<AssessmentOrganization> getAssessmentOrganizations() {
        Query<AssessmentOrganization> query = getQuery();
        return query.asList();
    }
}
