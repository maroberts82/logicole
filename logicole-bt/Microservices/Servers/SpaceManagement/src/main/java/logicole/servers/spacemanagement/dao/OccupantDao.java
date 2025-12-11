package logicole.servers.spacemanagement.dao;

import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.space.Occupant;
import logicole.common.datamodels.space.OccupantRef;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.util.List;

@Dependent
public class OccupantDao  extends BaseSpaceDao<Occupant> {
	private static final String COLLECTION_NAME = "Occupant";
	private static final String MANAGED_BY_NODE_REF = "managedByNodeRef";
	private static final String MANAGED_BY_NODE_REF_ANCESTRY = MANAGED_BY_NODE_REF + ".ancestry";
	private static final String SITE_REF = "siteRef";

	public OccupantDao() {
		super(Occupant.class, COLLECTION_NAME, OccupantRef.class);
	}
	
	public List<Occupant> findActive(Boolean isActive) {
		Query<Occupant> query = getQuery();
		query.field("isActive").equal(isActive);
		return query.asList();
	}

	public Occupant findByCustomerIdAndManagedByNode(String customerId, String managedByNodeId) {
		Query<Occupant> query = getQuery();
		query.field("customerId").equalIgnoreCase(customerId);
		query.field("managedByNodeRef.id").equal(managedByNodeId);
		return query.get();
	}

	public List<Occupant> findByDepartmentIdAndSite(String departmentId, String siteId) {
		Query<Occupant> query = getQuery();
		query.field("departmentId").equal(departmentId);
		query.field("siteRef.id").equal(siteId);
		return query.asList();
	}

	public List<Occupant> findActiveBySite(String siteId, Boolean isActive) {
		Query<Occupant> query = getQuery();
		query.field("isActive").equal(isActive);
		query.field("siteRef.id").equal(siteId);
		return query.asList();
	}

	public List<Occupant> findActiveBySiteIds(List<String> siteIds, Boolean isActive) {
		Query<Occupant> query = getQuery();
		query.field("isActive").equal(isActive);
		if (siteIds.size() == 1) {
			query.field("siteRef.id").equal(siteIds.get(0));
		} else {
			query.field("siteRef.id").in(siteIds);
		}
		return query.asList();
	}

	public List<Occupant> findByCustomerNameAndDepartmentName(String customerName, String departmentName, String siteId, Boolean isActive) {
		Query<Occupant> query = getQuery();
		query.field("customerName").equal(customerName);
		query.field("departmentName").equal(departmentName);
		query.field("siteRef.id").equal(siteId);
		query.field("isActive").equal(isActive);

		// should generally return a list of just one record
		return query.asList();
	}

	public List<Occupant> findActiveOccupantsByManagedByNode(String managedByNodeId) {
		Query<Occupant> query = getQuery();
		if (!OrganizationConstants.isRootOrDevUser(managedByNodeId)) {
			query.field(MANAGED_BY_NODE_REF_ANCESTRY).contains(managedByNodeId);
		}
		query.field("isActive").equal(true);
		return query.asList();
	}

	public int updateSiteRefs(SiteRef siteRef) {
		return updateRefs(SITE_REF, siteRef);
	}

	public int updateOrgRefs(OrganizationRef organizationRef) {
		return updateRefs(MANAGED_BY_NODE_REF, organizationRef);
	}
}
