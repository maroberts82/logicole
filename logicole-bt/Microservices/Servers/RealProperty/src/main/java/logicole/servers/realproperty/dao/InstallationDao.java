package logicole.servers.realproperty.dao;

import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;

import javax.enterprise.context.Dependent;
import javax.validation.constraints.NotNull;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;

import java.util.Arrays;
import java.util.List;

@Dependent
public class InstallationDao extends BaseRealPropertyDao<Installation> {

    private static final String COLLECTION_NAME = "Installation";
    private static final String ORG_REF = "organizationRef";
    private static final String ORG_REF_ID = "organizationRef.id";
    private static final String MANAGED_BY_REF_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String MANAGED_BY_REF_ID = "managedByNodeRef.id";
    private static final String MANAGED_BY_REF = "managedByNodeRef";

    public InstallationDao() {
        super(Installation.class, COLLECTION_NAME, InstallationRef.class);
    }

    public List<Installation> getInstallationsByUserOrg(@NotNull String userOrgId) {
        Query<Installation> query = this.getQuery();

        if (isNotRootOrDevUser(userOrgId)) {
            query.field(MANAGED_BY_REF_ANCESTRY).contains(userOrgId);
        }

        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateArrayRefs(MANAGED_BY_REF, organizationRef);
    }

    public void updateManagedByNodeRefs(OrganizationRef organizationRef) {
        Query<Installation> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(MANAGED_BY_REF_ID).equal(organizationRef.id);

		UpdateOperations<Installation> ops = getDatabaseOperation();
		String orgNodeRefName = MANAGED_BY_REF + ".$[element]";
		ops.set(orgNodeRefName,  organizationRef);
		UpdateOptions updateOptions = new UpdateOptions();
	    updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", organizationRef.id)));
		update(organizationRefQuery, ops, updateOptions);
    }

    public Installation getInstallationByCode(String code) {
        Query<Installation> query = this.getQuery();
        query.field("code").equal(code);
        return query.get();
    }

    public List<Installation> getInstallationsByCodes(List<String> codes) {
        Query<Installation> query = this.getQuery();
        query.field("code").hasAnyOf(codes);
        return query.asList();
    }

    public List<Installation> getInstallationsByOperationalStatus(String installationOperationalStatusId) {
        Query<Installation> query = this.getQuery();
        query.field("operationalStatusRef.id").equal(installationOperationalStatusId);
        return query.asList();
    }

    public List<Installation> getActiveInstallations() {
        Query<Installation> query = this.getQuery();
        query.field("isRecordActive").equal(true);
        return query.asList();
    }

    public List<String> getDistinct(String fieldName) {
        Query<Installation> query = this.getQuery();
        query.field(fieldName).exists();

        return distinct(String.class, query.getFilter(), fieldName);
    }

    public Installation getInstallationByOrganizationRefId(String organizationId) {
        Query<Installation> query = this.getQuery();
        query.field("organizationRef.id").equal(organizationId);
        return query.get();
    }

    
    public List<Installation> getInstallationByUserOrgId(String userCurrentOrgId) {
    	Query<Installation> query = this.getQuery();
    	if ( isNotRootOrDevUser(userCurrentOrgId)) {
    		query.field(MANAGED_BY_REF_ANCESTRY).regexMatch(userCurrentOrgId);
    	}
    	return query.asList();
    }
    
    private boolean isNotRootOrDevUser(String userOrgId) {
		return (!StringUtil.isEmptyOrNull(userOrgId) && !OrganizationConstants.isRootOrDevUser(userOrgId));
	}
}
