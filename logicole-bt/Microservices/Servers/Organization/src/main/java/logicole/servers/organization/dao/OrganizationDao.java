package logicole.servers.organization.dao;

import logicole.common.datamodels.organization.BusinessServiceDefinitionRef;
import logicole.common.datamodels.organization.Consumer;
import logicole.common.datamodels.organization.MarketInfo;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.organization.ProviderRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

@Dependent
public class OrganizationDao extends BaseOrganizationDao<Organization> {
    private static final String HIER_DATA_MAP = "hDataMap";
    private static final String PARENT_ID = "treeLocation.current.parentId";
    private static final String ANCESTRY = "treeLocation.current.ancestry";
    private static final String COLLECTION_NAME = "Node";
    private static final String DMLSS_KEY = "dmlssKey";
    private static final String ORGANIZATION_TYPE_REF_ID = "nodeTypeRef.id";
    private static final String MIL_SERVICE_ID = "milServiceId";
    private static final String NODE_NAME = "name";
    private static final String NODE_IDENTIFIER = "nodeIdentifier";
    private static final String ORGANIZATION_TYPE_REF_NAME = "nodeTypeRef.name";
    private static final String DOD = "DOD";
    private static final String AGENCY = "Agency";
    private static final String ROOT = "Root";
    private static final String BUSINESS_SERVICES = "businessServices";
    private static final String EFFECTIVE_BUSINESS_SERVICES = "effectiveBusinessServices";
    private static final String CONSUMERS_PROVIDER_REF = "consumers.providerRef";
    private static final String ID = "_id";
    private static final String CONSUMERS_PROVIDER_REF_ID = "consumers.providerRef.id";
    private static final String CONSUMER_POINTER_NODE_REF = "consumers.pointerNodeRef.id";
    private static final String MARKET_INFO = "marketInfo";
    private static final String STATION_ID = "stationIdentifier";
    private static final String FACILITY_ENTERPRISE_REGION = "facilitiesEnterpriseRegion";


    public OrganizationDao() {
        super(Organization.class, COLLECTION_NAME, OrganizationRef.class);
    }

    public List<Organization> getChildOrganizations(String parentId) {
        Query<Organization> query = getQuery();
        query.field(PARENT_ID).equal(parentId);
        query.order(NODE_NAME);
        return query.asList();
    }

    private Organization getRootOrganization() {
        Query<Organization> query = getQuery();
        query.field(ORGANIZATION_TYPE_REF_NAME).equal(ROOT);
        this.setNullParentConstraint(query);
        return query.get();
    }

    public List<Organization> getOrganizationsByParentId(String parentId) {
        Query<Organization> query = this.getQuery();
        query.field(PARENT_ID).equal(parentId);
        return query.asList();
    }

    public Map<String, Organization> getScopedTreeMap() {
        Map<String, Organization> returnMap = new HashMap<>();
        Query<Organization> query = this.getQuery();

        List<Organization> organizations = query.asList();
        for (Organization organizationObj : organizations) {
            returnMap.put(organizationObj.getId(), organizationObj);
        }

        return returnMap;
    }

    public void forceOrgUpdate(Organization org) {
        this.sendRefUpdate(org, -1);
    }

    public List<Organization> findOrganizations(String searchString, String currentOrganizationId, List<String> rpNodeTypeIds) {
        Query<Organization> query = getQuery();
        if (null != searchString) {
            query.or(
                    query.field(NODE_NAME).regexMatchIgnoreCase(searchString),
                    query.field(NODE_IDENTIFIER).regexMatchIgnoreCase(searchString));
            query.and(query.field(ANCESTRY).contains(currentOrganizationId));
            // TODO remove when rp orgs have been removed
            query.and(query.field(ORGANIZATION_TYPE_REF_ID).hasNoneOf(rpNodeTypeIds));
            query.order("name,nodeIdentifier");
        }
        return query.asList();
    }

    public List<Organization> findOrganizationsByType(String type) {
        Query<Organization> query = getQuery();
        if (null != type) {
            query.field(ORGANIZATION_TYPE_REF_NAME).equal(type);
            query.order(NODE_IDENTIFIER);
        }
        return query.asList();
    }

    public List<Organization> findOrganizationsByMilServiceIdAndType(String milServiceId, String type)
    {
        Query<Organization> query = getQuery();
        if (null != type) {
            query.field(ORGANIZATION_TYPE_REF_NAME).equal(type);
        }

        if (null != milServiceId) {
            query.field(MIL_SERVICE_ID).equal(milServiceId);
        }

        return query.asList();
    }

    public List<Organization> getScopeUsingAncestry(String orgId, String organizationTypeId) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(orgId);
        query.field(ORGANIZATION_TYPE_REF_ID).equal(organizationTypeId);
        return query.asList();
    }

    public List<Organization> getScopeUsingAncestry(String orgId) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(orgId);
        return query.asList();
    }

    public List<Organization> getScopeUsingAncestryExcludeParent(String orgId) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(orgId);
        query.field(ID).notEqual(new ObjectId(orgId));
        return query.asList();
    }



    public Organization findByOrganizationIdentifier(String organizationIdentifier) {
        Query<Organization> query = this.getQuery();
        query.field(NODE_IDENTIFIER).equal(organizationIdentifier);
        return query.get();
    }

   public List<Organization> findDescendantsOfType(String orgId, List<String> includeTypeIds) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(orgId);
        query.field(ORGANIZATION_TYPE_REF_ID).hasAnyOf(includeTypeIds);
        return query.asList();
    }

    public List<String> findAllDescendantIds(String ancestorOrgId) {
        // Validate objectId string to prevent bogus partial pattern-match of invalid value
        if (!ObjectId.isValid(ancestorOrgId)) {
            throw new ApplicationException(String.format("%s is not a valid MongoDB ObjectId string", ancestorOrgId));
        }
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(ancestorOrgId);
        List<Organization> orgs = query.asList();
        return orgs.stream().map(Organization::getId).collect(Collectors.toList());
    }

    public List<Organization> getOrganizationsByScopeAndOrganizationType(String scopeNodeId, String organizationType) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(scopeNodeId);
        query.field(ORGANIZATION_TYPE_REF_ID).equal(organizationType);
        query.field(NODE_IDENTIFIER).exists();
        return query.asList();
    }

    public List<String> getAllOrganizationIdentifiersAtOrBelow(String organizationId) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(organizationId);
        List<String> identifierList = new ArrayList<>();
        List<Organization> organizations = query.asList();
        for (Organization organization : organizations) {
            String orgId = organization.getOrganizationIdentifier();
            if (!StringUtil.isEmptyOrNull(orgId)) {
                identifierList.add(orgId);
            }
        }

        return identifierList;

    }
    public boolean isDoDOrganization(String organizationId) {
        String dodOrganizationId = this.getDodOrganizationId();
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).contains(organizationId);
        query.field(ANCESTRY).contains(dodOrganizationId);
        Organization organization = query.get();
        return !Objects.isNull(organization);
    }

    private String getDodOrganizationId() {
        String organizationId = "";
        Query<Organization> query = this.getQuery();
        query.field(NODE_NAME).equal(DOD);
        query.field(ORGANIZATION_TYPE_REF_NAME).equal(AGENCY);
        Organization dodOrganization = query.get();
        if (!Objects.isNull(dodOrganization)) {
            organizationId = dodOrganization.getId();
        }
        return organizationId;
    }


    public Organization findByDmlssKey(String dmlssKey) {
        Query<Organization> query = this.getQuery();
        query.field(DMLSS_KEY).equal(dmlssKey);
        return query.get();
    }

    public Organization findByParentIdAndNodeIdentifier(String parentId, String nodeIdentifier) {
        Query<Organization> query = this.getQuery();
        query.field(NODE_IDENTIFIER).equal(nodeIdentifier);
        query.field(PARENT_ID).equal(parentId);
        return query.get();
    }

    public List<Organization> findByNodeTypeIdAndParentId(String nodeTypeId, String parentId) {
        Query<Organization> query = this.getQuery();
        query.field(ORGANIZATION_TYPE_REF_ID).equal(nodeTypeId);
        query.field(PARENT_ID).equal(parentId);
        return query.asList();
    }

    public Organization getAgencyOrganizationForUser(final String ancestry) {
        Query<Organization> query = getQuery();
        ArrayList<ObjectId> idList = new ArrayList<>();
        Arrays.asList(ancestry.substring(1).split(",")).forEach(a -> idList.add(new ObjectId(a)));
        query.field(ID).hasAnyOf(idList);
        query.field(ORGANIZATION_TYPE_REF_NAME).equalIgnoreCase(AGENCY);
        return query.get();
    }

    public List<Organization> getOrganizationRefByTypeAndAncestryId(final String agencyId, final String targetTypeName) {
        Query<Organization> query = this.getQuery();
        if (Objects.nonNull(targetTypeName) && !targetTypeName.isEmpty()) {
            query.field(ORGANIZATION_TYPE_REF_ID).equalIgnoreCase(targetTypeName);
        }
        query.field(ANCESTRY).contains(agencyId);
        query.order(NODE_NAME);
        return query.asList();
    }

    public List<Organization> getOrganizationsByAgencyAndType(final String agencyId, final String targetTypeName) {
        Query<Organization> query = this.getQuery();
        if (Objects.nonNull(targetTypeName) && !targetTypeName.isEmpty()) {
            query.field(ORGANIZATION_TYPE_REF_NAME).equalIgnoreCase(targetTypeName);
        }
        query.field(ANCESTRY).contains(agencyId);
        query.order(NODE_NAME);
        return query.asList();
    }


    public Organization addUpdateOrganizationBusinessServiceDefinitions(String organizationId,
                                                                        List<BusinessServiceDefinitionRef> businessServiceDefinitionRefs) {
        Query<Organization> query = getQuery();
        query.criteria(ID).equal(organizationId);
        UpdateOperations<Organization> updateOperations = this.getDatabaseOperation();
        updateOperations.set(BUSINESS_SERVICES, businessServiceDefinitionRefs);

        return this.findOneAndUpdate(query, updateOperations);

    }

    public List<Organization> getOrganizationsWithBusinessServiceDefinition(String businessServicDefinitionId) {
        Query<Organization> query = getQuery();
        query.or (
                query.field(BUSINESS_SERVICES + ".id").contains(businessServicDefinitionId),
                query.field(EFFECTIVE_BUSINESS_SERVICES + ".id").contains(businessServicDefinitionId)
        );
        return query.asList();

    }

    public void updateConsumerProviderRefs(ProviderRef providerRef) {
       // update Refs update array refs not working here - ref nested / contained within consumers array item
        Query<Organization> query = getQuery();
        query.field(CONSUMERS_PROVIDER_REF + ".id").equal(providerRef.id);
        List<Organization> organizations =  query.asList();
        for (Organization organization : organizations) {
            this.updateProviderRef(organization, providerRef);
        }

    }

    private void updateProviderRef(Organization organization, ProviderRef providerRef) {
        organization.consumers.forEach(consumer -> {
            if (consumer.providerRef.id.equalsIgnoreCase(providerRef.id) ) {
                List<String> referenceParameters = consumer.providerRef.referenceParameters;
                consumer.providerRef = providerRef;
                consumer.providerRef.referenceParameters = referenceParameters;
                update(organization);
            }

        });
    }

    

    public boolean consumerHasProviderRef(String providerId) {
        Query<Organization> query = getQuery();
        query.field(CONSUMERS_PROVIDER_REF_ID).equal(providerId);
        return query.count() > 0;
    }


    public Organization getDevOrganization() {
        Query<Organization> query = this.getQuery();
        query.field(NODE_NAME).equalIgnoreCase("DEV");
        this.setNullParentConstraint(query);
        return query.get();
    }

    public List<Organization> getRootAndDevOrganizations() {
        Query<Organization> query = this.getQuery();
        this.setNullParentConstraint(query);
        return query.asList();
    }

    public Organization getLogiColeOrganizationRoot() {
        Query<Organization> query = this.getQuery();
        query.field(NODE_NAME).equalIgnoreCase("LogiCole");
        this.setNullParentConstraint(query);
        return query.get();
    }

    public List<Organization> getOrganizationsByOrganizationTypeIds(List<String> organizationTypes) {
        Query<Organization> query = this.getQuery();
        query.field(ORGANIZATION_TYPE_REF_ID).in(organizationTypes);
        return query.asList();
    }

    public boolean consumerExistsAtOrganization(String organizationId, Consumer consumer) {
        Query<Organization> query = this.getQuery();
        query.field(ID).equal(new ObjectId(organizationId));
        query.field(CONSUMERS_PROVIDER_REF_ID).equal(consumer.providerRef.id);
        if (Objects.nonNull(consumer.pointerNodeRef)) {
            query.field(CONSUMER_POINTER_NODE_REF).equal(consumer.pointerNodeRef.id);
        }
        return query.count() > 0;
    }

    public boolean nodeIdentifierExistsUnderParentOrganization(String orgId, String parentId, String nodeIdentifier) {
        Query<Organization> query = this.getQuery();
        if (Objects.nonNull(orgId)) {
            query.field(ID).notEqual(new ObjectId(orgId));
        }
        query.field(PARENT_ID).equal(parentId);
        query.field(NODE_IDENTIFIER).equal(nodeIdentifier);
        return query.count() > 0;
    }



    private void setNullParentConstraint(Query<Organization> query) {
        query.or(query.field(PARENT_ID).doesNotExist(),
                query.field(PARENT_ID).equal(""),
                query.field(PARENT_ID).equal(null));

    }

    public Organization saveHierData(Organization organization) {
        Query<Organization> query = getQueryForId(organization.getId());
        UpdateOperations<Organization> updateOperations = this.getDatabaseOperation();
        updateOperations.set(HIER_DATA_MAP, organization.gethDataMap());

        return this.findOneAndUpdate(query, updateOperations);
    }

    public Organization addUpdateOrganizationMarketInfo(String organizationId,
                                                        MarketInfo marketInfo) {
        Query<Organization> query = getQuery();
        query.criteria(ID).equal(new ObjectId(organizationId));
        UpdateOperations<Organization> updateOperations = this.getDatabaseOperation();
        updateOperations.set(MARKET_INFO, marketInfo);
        return this.findOneAndUpdate(query, updateOperations);
    }

    public Organization getOrganizationByTypeRefAndOrgName(OrganizationTypeRef typeRef, String name) {
        Query<Organization> query  = this.getQuery();
        query.field(NODE_NAME).equal(name);
        query.field(ORGANIZATION_TYPE_REF_ID).equal(typeRef.getId());

        return query.get();
    }

    public Organization getOrganizationByTypeRefAndNodeIdentifier(OrganizationTypeRef typeRef, String nodeIdentifier) {
        Query<Organization> query  = this.getQuery();
        query.field(NODE_IDENTIFIER).equal(nodeIdentifier);
        query.field(ORGANIZATION_TYPE_REF_ID).equal(typeRef.getId());

        return query.get();
    }

    public Organization getNodeByTypeRefAndOrgNameAndParentId(OrganizationTypeRef typeRef, String name, String parentId) {
        Query<Organization> query  = this.getQuery();
        query.field(NODE_NAME).equal(name);
        query.field(PARENT_ID).equal(parentId);
        query.field(ORGANIZATION_TYPE_REF_ID).equal(typeRef.getId());

        return query.get();
    }

    public Organization getOrganizationByTypeRefIdAndOrgName(String typeRefId, String name) {
        Query<Organization> query  = this.getQuery();
        query.field(NODE_NAME).equal(name);
        query.field(ORGANIZATION_TYPE_REF_ID).equal(typeRefId);
        return query.get();
    }


    public List<Organization> findByAncestryPrefix(String oldAncestry) {
        Query<Organization> query = this.getQuery();
        query.field(ANCESTRY).startsWith(oldAncestry);
        return query.asList();
    }

    public Organization saveOrganizationMiscDetails(String id, String newStationId, String newFacilitiesEnterpriseRegion) {
        Query<Organization> query = getQuery();
        query.criteria("_id").equal(new ObjectId(id));
        UpdateOperations<Organization> updateOperations = this.getDatabaseOperation();
        updateOperations.set(STATION_ID, newStationId);
        updateOperations.set(FACILITY_ENTERPRISE_REGION, newFacilitiesEnterpriseRegion);
        return this.findOneAndUpdate(query, updateOperations);
    }
}
