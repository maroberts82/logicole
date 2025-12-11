package logicole.servers.realproperty.dao;

import com.mongodb.client.model.Filters;
import com.mongodb.client.model.UpdateOptions;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.InstallationRef;
import logicole.common.datamodels.realproperty.Site;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import javax.validation.constraints.NotNull;
import java.util.Arrays;
import java.util.List;

@Dependent
public class SiteDao extends BaseRealPropertyDao<Site> {

    private static final String COLLECTION_NAME = "Site";
    private static final String RPSUID = "rpsuid";

	private static final String ORG_REF = "organizationRef";
	private static final String ORG_REF_ID = "organizationRef.id";
    private static final String MANAGED_BY_REF_ANCESTRY = "managedByNodeRef.ancestry";
    private static final String MANAGED_BY_REF_ID = "managedByNodeRef.id";
    private static final String MANAGED_BY_REF = "managedByNodeRef";

    private static final String INSTALLATION_REF = "installationRef";
    private static final String INSTALLATION_REF_ID = INSTALLATION_REF + ".id";

    private static final String IS_RECORD_ACTIVE = "isRecordActive";

    public SiteDao() {
        super(Site.class, COLLECTION_NAME, SiteRef.class);
    }

    public List<Site> getSitesByUserOrg(@NotNull String userOrgId) {
        Query<Site> query = this.getQuery();

        if( isNotRootOrDevUser(userOrgId)){
            query.field(MANAGED_BY_REF_ANCESTRY).contains(userOrgId);
        }

        return query.asList();
    }

    public int updateOrgRefs(OrganizationRef organizationRef) {
        return updateArrayRefs(MANAGED_BY_REF, organizationRef);
    }

    public void updateManagedByNodeRefs(OrganizationRef organizationRef) {
        Query<Site> organizationRefQuery = getQuery();
        organizationRefQuery.criteria(MANAGED_BY_REF_ID).equal(organizationRef.id);

		UpdateOperations<Site> ops = getDatabaseOperation();
		String orgNodeRefName = MANAGED_BY_REF + ".$[element]";
		ops.set(orgNodeRefName,  organizationRef);
		UpdateOptions updateOptions = new UpdateOptions();
	    updateOptions.arrayFilters(Arrays.asList(Filters.eq("element.id", organizationRef.id)));
		update(organizationRefQuery, ops, updateOptions);
    }

    public int updateInstallationRefs(InstallationRef installationRef) {
        return updateRefs(INSTALLATION_REF, installationRef);
    }

    public Site getSiteByUID(String siteUid) {
        Query<Site> query = this.getQuery();
        query.field(RPSUID).equal(siteUid);
        return query.get();
    }

    public List<Site> getSitesByEpaRegion(String epaRegionId) {
        Query<Site> query = this.getQuery();
        query.field("epaRegionRef.id").equal(epaRegionId);
        return query.asList();
    }

    public List<Site> getSitesByUids(List<String> uids) {
        Query<Site> query = this.getQuery();
        query.field(RPSUID).hasAnyOf(uids);
        return query.asList();
    }

    public List<Site> getActiveSitesByUids(List<String> uids) {
        Query<Site> query = this.getQuery();
        query.field(RPSUID).hasAnyOf(uids);
        addIsActiveToQuery(query, true);
        return query.asList();
    }

    public List<String> getDistinct(String fieldName) {
        Query<Site> query = this.getQuery();
        query.field(fieldName).exists();

        return distinct(String.class, query.getFilter(), fieldName);
    }

    public List<ObjectId> getSiteIdsByOrganization(String organizationId, Boolean isActive) {
        Query<Site> query = getQuery();
        if (isActive != null) {
            addIsActiveToQuery(query, isActive);
        }
        query.field(MANAGED_BY_REF_ANCESTRY).contains(organizationId);
        query.project("_id", true);
        return distinct(ObjectId.class, query.getFilter(), "_id");
    }

    public List<ObjectId> getSiteIdsByActiveStatus(Boolean isActive) {
        Query<Site> query = getQuery();
        if (isActive != null) {
            addIsActiveToQuery(query, isActive);
        }
        query.project("_id", true);
        return distinct(ObjectId.class, query.getFilter(), "_id");
    }

    public List<Site> getSitesForInstallation(String installationRefId) {
        Query<Site> query = this.getQuery();
        query.field(INSTALLATION_REF_ID).equal(installationRefId);
        return query.asList();
    }
    
    public List<Site> getSitesByInstallationId(String InstallationId, Boolean isActive, String userCurrentOrgId) {
    	 Query<Site> query = this.getQuery();
         query.field(INSTALLATION_REF_ID).equal(InstallationId);
         if (isActive != null) {
        	 addIsActiveToQuery(query, isActive);
         }
         if ( isNotRootOrDevUser(userCurrentOrgId) ) {
        	 query.field(MANAGED_BY_REF_ANCESTRY).regexMatch(userCurrentOrgId);
         }
         return query.asList();
    }
    

	public List<Site> getAllSitesByUserOrgId(String organizationId) {
		Query<Site> query = this.getQuery();
		if ( isNotRootOrDevUser(organizationId) ) {
			query.field(MANAGED_BY_REF_ANCESTRY).regexMatch(organizationId);
		}
		return query.asList();
	}

    private void addIsActiveToQuery(Query<Site> query, boolean isActive) {
        if (isActive) {
            query.or(
                    query.criteria(IS_RECORD_ACTIVE).equal(true),
                    query.criteria(IS_RECORD_ACTIVE).equal(null),
                    query.criteria(IS_RECORD_ACTIVE).doesNotExist()
            );
        } else {
            query.criteria(IS_RECORD_ACTIVE).equal(false);
        }
    }
	
	private boolean isNotRootOrDevUser(String userOrgId) {
		return (!StringUtil.isEmptyOrNull(userOrgId) && !OrganizationConstants.isRootOrDevUser(userOrgId));
	}

}
