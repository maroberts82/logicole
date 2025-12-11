package logicole.servers.organization.business;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.general.tree.Change;
import logicole.common.datamodels.general.tree.TreeChange;
import logicole.common.datamodels.general.tree.TreeChangeRequest;
import logicole.common.datamodels.general.tree.TreeLocation;
import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.general.tree.VersionRef;
import logicole.common.datamodels.organization.AncestryQuery;
import logicole.common.datamodels.organization.ArchiveOrganization;
import logicole.common.datamodels.organization.BusinessServiceDefinition;
import logicole.common.datamodels.organization.BusinessServiceDefinitionRef;
import logicole.common.datamodels.organization.Consumer;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.MarketInfo;
import logicole.common.datamodels.organization.NodeImportStatus;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationConstants;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTreeStructure;
import logicole.common.datamodels.organization.OrganizationType;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.organization.ProviderRef;
import logicole.common.datamodels.organization.ServiceProvider;
import logicole.common.datamodels.organization.ServiceProviderRef;
import logicole.common.datamodels.organization.StandardStructureCode;
import logicole.common.datamodels.organization.StandardStructureCodeRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.datamodels.user.RoleRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.NodeManager;
import logicole.common.servers.persistence.BaseMongoDao;
import logicole.servers.organization.business.finder.ConsumerMatcher;
import logicole.servers.organization.business.finder.ESearchDirection;
import logicole.servers.organization.business.finder.IOrganizationMatcher;
import logicole.servers.organization.dao.ArchiveOrganizationDao;
import logicole.servers.organization.dao.DmlssHostDao;
import logicole.servers.organization.dao.EhrSiteCustomerDao;
import logicole.servers.organization.dao.OrganizationDao;
import logicole.servers.organization.dao.OrganizationTypeDao;
import logicole.servers.organization.dao.ServiceProviderDao;
import logicole.servers.organization.dao.StandardStructureCodeDao;
import logicole.servers.organization.dao.TreeVersionDao;
import org.bson.types.ObjectId;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;
import java.util.stream.Stream;

@ApplicationScoped
public class OrganizationManager extends NodeManager {

    // TODO remove when rp orgs have been removed
    private final ArrayList<String> rpNodeTypeIds = new ArrayList<>();
    @Inject
    ConfigurationManagerFactory configurationManagerFactory;
    @Inject
    private ServiceProviderDao serviceProviderDao;
    @Inject
    private StandardStructureCodeDao stdStructureCodeDao;
    @Inject
    private OrganizationTreeCache orgCache;
    @Inject
    private OrganizationDao organizationDao;
    @Inject
    private ArchiveOrganizationDao archiveOrganizationDao;
    @Inject
    private OrganizationTypeDao organizationTypeDao;
    @Inject
    private DmlssHostDao dmlssHostDao;
    @Inject
    private EhrSiteCustomerDao dmlssCustomerOrgDao;
    @Inject
    private OrganizationTreeStructureManager organizationTreeStructureManager;
    @Inject
    private BusinessServiceDefinitionManager businessServiceDefinitionManager;
    private OrganizationConfigurationManager organizationConfigurationManager;

    @Inject
    private NodeImportManager nodeImportManager;
    @Inject
    private TreeVersionDao treeVersionDao;
    @Inject
    StringUtil stringUtil;
    @Inject
    ListUtil listUtil;


    @Override
    protected void onInitialized() {
        organizationConfigurationManager = configurationManagerFactory.buildConfigurationManager();
        baseMongoDao = organizationDao;
        // TODO remove when rp orgs have been removed
        this.rpNodeTypeIds.add(OrganizationConstants.RP_SERVICE_ORG_TYPE_ID);
        rpNodeTypeIds.add(OrganizationConstants.RP_INSTALLATION_ORG_TYPE_ID);
        rpNodeTypeIds.add(OrganizationConstants.RP_INSTALLATION_SITE_ORG_TYPE_ID);
        rpNodeTypeIds.add(OrganizationConstants.RP_FACILITY_ORG_TYPE_ID);
    }

    public void updateOrgRefs(OrganizationRef organizationRef) {
        archiveOrganizationDao.updateOrgRefs(organizationRef);
        dmlssHostDao.updateDmlssHostNodeRef(organizationRef);
    }

    public ServiceProvider getServiceProviderByName(@NotNull String name) {
        return serviceProviderDao.findByName(name);
    }

    // should be named saveServiceProvider
    public ServiceProvider saveProviderConsumer(ServiceProvider provider) {
        if (provider.getId() != null) {
            ServiceProvider sp = serviceProviderDao.findById(provider.getId());
            if (sp != null) {
                serviceProviderDao.update(provider);
            } else {
                serviceProviderDao.insert(provider);
            }
        } else {
            serviceProviderDao.insert(provider);
        }

        return this.getServiceProviderById(provider.getId());
    }

    public ServiceProvider saveServiceProviderRoles(ServiceProvider provider) {
        ServiceProvider sp = serviceProviderDao.findById(provider.getId());
        if (sp != null) {
            sp.consumer.roleRefs = provider.consumer.roleRefs;
            sp.updatedBy = provider.updatedBy;
            serviceProviderDao.update(sp);
        } else {
            throw new ApplicationException("Service Provider not found for " + provider.name + ".");
        }
        return this.getServiceProviderById(provider.getId());
    }


    private StandardStructureCodeRef getStdStructureCodeRef(String id) {
        StandardStructureCode stdStruct = stdStructureCodeDao.findById(id);
        return (StandardStructureCodeRef) stdStruct.getRef();
    }

    public <T> T findOrgWithFinder(String startOrgId, IOrganizationMatcher<T> finder) {
        T t;
        if (ESearchDirection.UP.compareTo(finder.getSearchDirection()) == 0) {
            t = findParentOrgWithFinder(startOrgId, finder);
        } else {
            t = findChildTWithFinder(startOrgId, finder);
        }
        return t;
    }

    public Consumer findConsumer(String startOrgId, String providerType) {
        ConsumerMatcher finder = new ConsumerMatcher(startOrgId, providerType, ESearchDirection.UP, true);

        Consumer consumer = findOrgWithFinder(startOrgId, finder);

        while (consumer != null && consumer.pointerNodeRef != null) {
            String currentOrgId = consumer.pointerNodeRef.id;
            consumer = findOrgWithFinder(currentOrgId, finder);
        }
        return consumer;
    }

    public ProviderRef getProvider(String startOrgId, String providerType) {
        Consumer consumer = findConsumer(startOrgId, providerType);
        ProviderRef ref = null;
        if (consumer != null && consumer.providerRef != null) {
            ref = consumer.providerRef;
        }
        return ref;
    }

    public List<String> getStandardStructureTypes() {
        return stdStructureCodeDao.findRootNodeNames();
    }

    public List<StandardStructureCode> getStandardStructureCodeNodes(String type) {
        List<? extends StandardStructureCode> stdStructureCodes = stdStructureCodeDao.findByType(type.toUpperCase());
        return (List<StandardStructureCode>) stdStructureCodes;
    }

    public StandardStructureCode getStandardStructureCodeNode(String type, String code) {
        StandardStructureCode standardStructureCode = stdStructureCodeDao.findByCode(type, code);

        while (!StringUtil.isEmptyOrNull(code) && (standardStructureCode == null)) {
            standardStructureCode = stdStructureCodeDao.findByCode(type, code);
            code = code.substring(0, code.length() - 1);
        }

        return standardStructureCode;
    }

    public List<Organization> findLogisticsDescendants(String orgId) {
        List<String> logisticsTypes =
                this.getAllowableOrganizationTypes(orgId).stream().map(PersistedEntity::getId).collect(Collectors.toList());
        return organizationDao.findDescendantsOfType(orgId, logisticsTypes);
    }

    public List<ArchiveOrganization> getArchiveOrganizations() {
        List<ArchiveOrganization> archiveOrganizations = new ArrayList<>();
        String userOrgId = this.getCurrentOrganizationId();

        if (StringUtil.isEmptyOrNull(userOrgId)) {
            return archiveOrganizations;
        }

        if (OrganizationConstants.isRootOrDevUser(userOrgId)) {
            archiveOrganizations = archiveOrganizationDao.getAllArchiveOrganizations();
        } else {
            Organization organization = organizationDao.findById(userOrgId);
            List<String> userAncestryList = getOrganizationAncestryList(organization);
            archiveOrganizations = archiveOrganizationDao.getArchiveOrganizationsAtOrBelow(userAncestryList);
        }

        if (archiveOrganizations == null || archiveOrganizations.isEmpty()) {
            archiveOrganizations = archiveOrganizationDao.getArchiveOrganizationsAtOrAbove(userOrgId);
        }

        return archiveOrganizations;
    }

    public ArchiveOrganization getArchiveOrganizationByIdentifier(String identifier) {
        return archiveOrganizationDao.getArchiveOrganizationByIdentifier(identifier);
    }

    public List<String> getOrganizationAncestryList(Organization organization) {
        String ancestry = this.getOrganizationAncestry(organization);
        ancestry = ancestry.startsWith(",") ? ancestry.substring(1) : ancestry;
        return Arrays.asList(ancestry.split(","));
    }

    private boolean isDevOrganization(String orgId) {
        return OrganizationConstants.DEV_ORG_ID.equalsIgnoreCase(orgId);
    }

    private boolean isRootOrganization(String orgId) {
        return OrganizationConstants.ROOT_ORG_ID.equalsIgnoreCase(orgId);
    }

    public TreeNode<Organization> getOrganizationTreeById(String organizationId) {
        if (StringUtil.isEmptyOrNull(organizationId) || isDevOrganization(organizationId)) {
            organizationId = OrganizationConstants.ROOT_ORG_ID;
        }

        Organization rootOrg = organizationDao.findById(organizationId);

        TreeNode<Organization> treeNode = new TreeNode<>();
        treeNode.setRootNode(rootOrg);

        List<String> scopedIdList = this.getScopedIdList();

        for (String childOrgId : rootOrg.getChildIds()) {
            if (!StringUtil.isEmptyOrNull(childOrgId) && scopedIdList.contains(childOrgId)) {
                Organization childOrg = organizationDao.findById(childOrgId);
                if (!this.childIsRPNode(childOrg)) {         // TODO remove when rp orgs have been removed
                    try {
                        TreeNode<Organization> childNode = new TreeNode<>(childOrg, treeNode, true);
                        if (childOrg.getParentId() != null) {
                            treeNode.addChild(childNode, childOrg.getParentId());
                        }
                    } catch (ApplicationException ex) {
                        this.logger.error(ex.getMessage());
                    }
                }
            }
        }

        treeNode.children.sort((a, b) -> a.data.getName().compareToIgnoreCase(b.data.getName()));
        return treeNode;
    }

    // TODO remove when rp orgs have been removed
    private boolean childIsRPNode(Organization org) {
        return rpNodeTypeIds.contains(org.nodeTypeRef.id);
    }

    public List<Organization> findOrganizationsByIdentifier(String searchString) {
        List<Organization> organizations = organizationDao.findOrganizations(searchString, this.getCurrentOrganizationId(),
                this.rpNodeTypeIds);
        for (Organization org : organizations) {
            org.organizationHierarchy = getOrganizationHierarchyAsString(org, " / ");
        }
        return organizations;
    }

    public TreeNode<Organization> getOrganizationAncestryTreeById(String organizationId, boolean includeSiblings) {
        if (isDevOrganization(organizationId)) organizationId = OrganizationConstants.ROOT_ORG_ID;

        Organization organization = organizationDao.findById(organizationId);
        List<String> ancestorIdList = getAncestorIdList(organization);
        ancestorIdList.add(organizationId);

        Organization scopedRoot = organizationDao.findById(ancestorIdList.get(0));

        TreeNode<Organization> orgTree = new TreeNode<>();
        orgTree.setRootNode(scopedRoot);
        this.getOrganizationAncestryTree(orgTree, ancestorIdList, 1, includeSiblings);

        orgTree.children.sort((a, b) -> a.data.getName().compareToIgnoreCase(b.data.getName()));
        return orgTree;
    }


    public List<Organization> getOrganizationChildren(@NotNull String parentId) {
        if (this.isDevOrganization(parentId)) {
            ArrayList<Organization> rootOrgList = new ArrayList<>();
            rootOrgList.add(organizationDao.getLogiColeOrganizationRoot());
            return rootOrgList;
        } else {
            return organizationDao.getChildOrganizations(parentId);
        }
    }

    public List<TreeNode<Organization>> getOrganizationTreeChildren(@NotNull String parentId) {
        List<TreeNode<Organization>> childNodes = new ArrayList<>();
        List<Organization> childOrganizations = this.getOrganizationChildren(parentId);
        for (Organization childOrg : childOrganizations) {
            if (!this.childIsRPNode(childOrg)) { // TODO remove when rp orgs have been removed
                childNodes.add(new TreeNode<>(childOrg, null, false));
            }
        }
        return childNodes;

    }


    public Organization getParentOrganization(String organizationId) {
        if (isRootOrDevOrganization(organizationId)) {
            return null;
        } else {
            Organization organization = organizationDao.findById(organizationId);
            return organizationDao.findById(organization.getParentId());
        }
    }

    public Organization getOrganization(@NotNull String organizationId) {
        Organization organization = organizationDao.findById(organizationId);
        if (organization == null) return null;

        organization.organizationHierarchy = this.getOrganizationHierarchyAsString(organization, " / ");
        return organization;
    }

    public Organization getOrganizationByOrgIdentifier(@NotNull String organizationIdentifier) {
        return organizationDao.findByOrganizationIdentifier(organizationIdentifier);
    }


    public OrganizationTypeRef getOrganizationTypeRef(String organizationId) {
        Organization organization = organizationDao.findById(organizationId);
        return organization.getOrganizationTypeRef();
    }

    //  The Role References are nested within the Service Provider's consumer object
    public List<String> getOrganizationRoleIds(List<String> organizationIds) {
        Set<String> roleIds = new HashSet<>();
        Set<String> serviceProviderIds = new HashSet<>();

        List<Organization> organizations = organizationDao.findByIds(organizationIds);
        for (Organization organization : organizations) {
            serviceProviderIds.addAll(organization.serviceProviderRefs.stream().map(ServiceProviderRef::getId).collect(Collectors.toList()));
        }

        List<ServiceProvider> serviceProviders = serviceProviderDao.findEnabledByIds(new ArrayList<>(serviceProviderIds));
        for (ServiceProvider serviceProvider : serviceProviders) {
            if (null != serviceProvider) {
                roleIds.addAll(serviceProvider.consumer.roleRefs.stream().map(RoleRef::getId).collect(Collectors.toList()));
            }
        }

        return new ArrayList<>(roleIds);
    }

    public List<OrganizationType> getOrganizationTypes() {
        return organizationTypeDao.findAll();
    }

    public List<OrganizationType> getAllNonRootOrganizationTypes() {
        return organizationTypeDao.getAllNonRootOrganizationTypes();
    }


    public List<Organization> getOrganizationsInScopeByOrganizationTypeName(@NotNull String organizationTypeName,
                                                                            @NotNull List<String> scopeList) {
        OrganizationType organizationType = organizationTypeDao.findByName(organizationTypeName);
        return getOrganizationsInScope(organizationType.getId(), scopeList);
    }

    public List<Organization> getOrganizationsInScope(@NotNull String organizationTypeId, @NotNull List<String> scopeList) {
        List<String> orgTypes = new ArrayList<>();
        orgTypes.add(organizationTypeId);
        List<Organization> orgsOfSameTypeList = organizationDao.getOrganizationsByOrganizationTypeIds(orgTypes);

        return orgsOfSameTypeList.stream()
                .filter(
                        organization -> scopeList.stream()
                                .anyMatch(orgScopeId -> organization.getAncestry().contains(orgScopeId)))
                .collect(Collectors.toList());
    }

    public List<String> getOrganizationIdsByScopeAndNodeTypes(List<OrganizationType> orgTypeList, List<String> scopeList) {
        Map<String, Organization> organizationsFoundMap = new HashMap<>();
        List<Organization> organizations = organizationDao.findByIds(scopeList);

        for (OrganizationType orgType : orgTypeList) {
            for (Organization org : organizations) {
                this.setScopedOrganizationMap(org, organizationsFoundMap, orgType.getId(), orgType.level);
            }
        }
        return new ArrayList<>(organizationsFoundMap.keySet());
    }

    public List<Organization> findOrganizationsInScope(String organizationTypeId, List<String> scopeList) {
        return orgCache.findOrganizationsInScope(organizationTypeId, scopeList);
    }

    // Old getOrgIdsForNode
    public List<String> getOrganizationOrgIdsForParent(String startingOrganizationId) {
        return this.getOrganizationOrgIdsForParent(startingOrganizationId, "Site");
    }


    // Old getOrgIdsForNode with 'optional' org type
    public List<String> getOrganizationOrgIdsForParent(String startingOrganizationId, String organizationType) {
        List<String> orgIdentifiers = new ArrayList<>();
        // fetch and return all nested orgIds associated with the given Organization

        OrganizationTypeRef type = this.getOrganizationTypeRefByName(organizationType);
        String organizationTypeId = OrganizationConstants.SITE_ORG_TYPE_ID;
        if (type != null) {
            organizationTypeId = type.getId();
        }

        // get the orgIds (dodaacs) associated with each node
        List<String> scopeList = new ArrayList<>();
        scopeList.add(startingOrganizationId);
        List<Organization> foundOrganizations = this.getOrganizationsInScope(organizationTypeId, scopeList);
        for (Organization org : foundOrganizations) {
            orgIdentifiers.add(org.nodeIdentifier);
        }

        return orgIdentifiers;
    }

    public OrganizationTypeRef getOrganizationTypeRefByName(String typeName) {
        OrganizationType organizationType = organizationTypeDao.findByName(typeName);
        return (organizationType != null)
                ? organizationType.getRef()
                : null;
    }


    public List<Organization> getScopeUsingAncestry(@NotNull AncestryQuery ancestryQuery) {
        List<Organization> organizations = organizationDao.findByIds(ancestryQuery.scopeOrganizationIds);
        List<Organization> scopeTotal = new ArrayList<>();
        for (Organization organization : organizations) {

            List<Organization> scopeFound;
            if (ancestryQuery.organizationTypeId != null) {
                scopeFound = organizationDao.getScopeUsingAncestry(organization.getId(), ancestryQuery.organizationTypeId);
            } else {
                scopeFound = organizationDao.getScopeUsingAncestry(organization.getId());
            }
            scopeTotal.addAll(scopeFound);
        }
        return scopeTotal;
    }

    public List<OrganizationRef> getOrganizationRefsByIdList(List<String> organizationIds) {
        List<Organization> orgs = organizationDao.findByIds(organizationIds);
        ArrayList<OrganizationRef> orgRefs = new ArrayList<>();
        orgs.forEach(org ->
                orgRefs.add(org.getRef())
        );

        return orgRefs;
    }


    public Stream<Organization> getDescendantStream(String organizationId) {
        Stream<Organization> stream = organizationDao.getScopeUsingAncestryExcludeParent(organizationId).stream();
        return stream;
    }


    public List<OrganizationRef> getDescendantOrganizationRefs(String organizationId) {
        return getDescendantStream(organizationId)
                .map(Organization::getRef)
                .collect(Collectors.toList());
    }

    public void reSyncOrganizationAncestryById(String organizationId) {
        reSyncChildren(organizationId);
        orgCache.refreshOrganizationCache();
    }

    public void reSyncOrganizationAncestry() {
        reSyncAncestry(organizationConfigurationManager.isFullSyncOn(), null);
        orgCache.refreshOrganizationCache();
    }

    private void reSyncAncestry(boolean isFullSyncOn, String organizationId) {
        Organization rootOrganization = null;
        if (Objects.isNull(organizationId)) {
             rootOrganization = organizationDao.findById(OrganizationConstants.ROOT_ORG_ID);
        } else {
            rootOrganization = organizationDao.findById(organizationId);
        }

        boolean changesMade = false;

        TreeVersion treeVersion = new TreeVersion();
        treeVersion.purpose = "Resync call";
        treeVersion._id = ObjectId.get();

        VersionRef versionRef = treeVersion.getRef();

        if (rootOrganization != null) {
            changesMade = changesMade || reSyncAncestry(versionRef, ",", rootOrganization, isFullSyncOn);
        }

        if (changesMade) {
            treeVersionDao.insert(treeVersion);
        }
    }

    private boolean reSyncAncestry(VersionRef versionRef, String parentAncestry, Organization org, boolean isFullSyncOn) {
        boolean changesWereMade = false;
        boolean updateAncestry = true;
        String currentAncestry = org.getAncestry();
        String id = org.getId();
        if (parentAncestry.contains(id)) {
            updateAncestry = false;
        }

        final String correctAncestry = updateAncestry ? String.format("%s%s,", parentAncestry, id) : parentAncestry;

        List<Organization> childOrgs = organizationDao.getOrganizationsByParentId(id);
        List<String> currentChildIds = org.getChildIds().asList();

        List<String> correctChildIds = childOrgs.stream()
                .map(Organization::getId)
                .collect(Collectors.toList());

        boolean childrenAreCorrect = listUtil.areListsEqual(currentChildIds, correctChildIds);
        boolean ancestriesAreCorrect = currentAncestry.equals(correctAncestry);


        if (ancestriesAreCorrect == false) {
            changesWereMade = true;
            logger.warn(String.format("Ancestry mismatch found. Org id: %s  Old Ancestry: %s, New Ancestry %s", org.getId(), currentAncestry, correctAncestry));
        }

        if (childrenAreCorrect == false) {
            changesWereMade = true;
            logger.warn(String.format("Child mismatch found. Org id: %s  Old children: %s, New Children %s", org.getId(), listUtil.toCsv(currentChildIds), listUtil.toCsv(correctChildIds)));
        }


        if (changesWereMade) {
            org.setCurrentTreeLocation(versionRef, new TreeLocation(org.getParentId(), correctAncestry, correctChildIds));
            org = organizationDao.update(org);
        }

        if (isFullSyncOn) {
            organizationDao.forceOrgUpdate(org);
        }

        for (Organization childOrg : childOrgs) {
            changesWereMade = changesWereMade || reSyncAncestry(versionRef, correctAncestry, childOrg, isFullSyncOn);
        }

        return changesWereMade;
    }

    private void reSyncChildren(String parentId) {
        Organization parent = getOrganization(parentId);

        if (Objects.nonNull(parent) && !parent.getChildIdList().isEmpty()) {
            List<String> childIds = parent.getChildIdList();
            String parentAncestry = parent.getAncestry();
            childIds.forEach(id -> {
                Organization child = getOrganization(id);
                TreeVersion treeVersion = new TreeVersion();
                treeVersion.purpose = "Child ReSync call";
                treeVersion._id = ObjectId.get();
                final String correctAncestry = String.format("%s%s,", parentAncestry, id);


                VersionRef versionRef = treeVersion.getRef();

                reSyncAncestry(versionRef, correctAncestry, child, false);
            });

        }

    }

    public OrganizationRef getOrganizationRefById(String orgId) {
        Organization organization = organizationDao.findById(orgId);
        return organization.getRef();
    }

    public <T> T findChildTWithFinder(String startOrgId, IOrganizationMatcher<T> orgFinder) {
        T t = null;
        Organization org = getOrganization(startOrgId);

        boolean found = org == null;

        while (!found) {
            t = orgFinder.matches(org);
            if (t != null || ListUtil.isEmpty(org.getChildIds())) {
                t = null;
                break;
            }
            for (String childId : org.getChildIds()) {
                t = findChildTWithFinder(childId, orgFinder);
                if (ListUtil.isEmpty(org.getChildIds())) {
                    break;
                }
            }
        }
        return t;
    }

    public <T> T findParentOrgWithFinder(String startOrgId, IOrganizationMatcher<T> orgFinder) {
        Organization org = getOrganization(startOrgId);

        if (org == null) return null;

        if (!orgFinder.checkStartOrgMatch()) {
            if (StringUtil.isEmptyOrNull(org.getParentId())) {
                return null;
            } else {
                org = getOrganization(org.getParentId());
            }
        }

        T foundObject = null;
        while (foundObject == null) {
            if (StringUtil.isEmptyOrNull(org.getParentId())) {
                break;
            } else {
                T matchObject = orgFinder.matches(org);
                if (matchObject == null) {
                    org = getOrganization(org.getParentId());
                } else {
                    foundObject = matchObject;
                }
            }
        }
        return foundObject;
    }

    public Organization saveOrgServiceProviders(Organization organization) {
        Organization org = organizationDao.findById(organization.getId());

        if (org != null) {
            org.serviceProviderRefs = organization.serviceProviderRefs;
            org = organizationDao.update(org);
        } else {
            throw new ApplicationException("Organization not found for " + organization.nodeIdentifier + ".");
        }

        return org;
    }

    public Organization saveOrganization(Organization organization) {

//        if (!StringUtil.isEmptyOrNull(organization.standardStructureCode)) {
//            organization.standardStructureCode = StringUtil.safeToUppercase(organization.standardStructureCode);
//        }
//
//        if (!StringUtil.isEmptyOrNull(organization.standardStructureCode) &&
//                !StringUtil.isEmptyOrNull(organization.standardStructureCodeRef.type)) {
//            String stdStructId = getStandardStructureCodeNode(organization.standardStructureCodeRef.type,
//                    organization.standardStructureCode).getId();
//            organization.standardStructureCodeRef = getStdStructureCodeRef(stdStructId);
//        } else {
//            organization.standardStructureCodeRef = new StandardStructureCodeRef();
//        }

        // TODO: This is overkill and preventing Dev level users from updating role services.
        // TODO: Revisit
        // this.validateOrganization(organization);
        organization = organizationDao.update(organization);
        return getOrganization(organization.getId());
    }

    public void refreshOrganizationTreeData() {
        orgCache.refreshOrganizationCache();
    }

    private void getOrganizationAncestryTree(TreeNode<Organization> treeNode,
                                             final List<String> ancestryList,
                                             int ancestryPosition, boolean includeSiblings) {
        try {

            String orgId;
            int ancestryListSize = ancestryList.size();
            if (ancestryPosition < ancestryListSize) {
                orgId = ancestryList.get(ancestryPosition);
            } else {
                return;
            }
            Organization node = organizationDao.findById(orgId);
            TreeNode<Organization> childNode = new TreeNode<>(node, treeNode, true);
            if (node.getParentId() != null) {
                if (includeSiblings && ancestryPosition == (ancestryListSize - 1)) {
                    treeNode.addChildren(this.collectChildNodes(node.getParentId(), treeNode), node.getParentId());
                } else {
                    treeNode.addChild(childNode, node.getParentId());
                }
            }
            ancestryPosition++;
            this.getOrganizationAncestryTree(childNode, ancestryList, ancestryPosition, includeSiblings);
        } catch (ApplicationException ex) {
            logger.error(ex.getMessage());
        }
    }

    private List<TreeNode<Organization>> collectChildNodes(String parentId, TreeNode<Organization> treeNode) {
        List<TreeNode<Organization>> treeNodes = new ArrayList<>();
        List<Organization> children = this.getOrganizationChildren(parentId);
        for (Organization organization : children) {
            TreeNode<Organization> childNode = new TreeNode<>(organization, treeNode, false);
            treeNodes.add(childNode);
        }
        return treeNodes;
    }


    private void setScopedOrganizationMap(Organization organization, Map<String, Organization> organizationsFoundMap,
                                          String organizationTypeId, int endTypeLevel) {

        if (organization != null) {
            int scopedLevel = this.getOrganizationTypeLevel(organization.nodeTypeRef.getId());

            String id = organization.getId();
            if (organizationTypeId.equals(organization.nodeTypeRef.getId()) &&
                    !organizationsFoundMap.containsKey(id)) {
                organizationsFoundMap.put(id, organization);
            }
            if (organization.getChildIds() != null && scopedLevel <= endTypeLevel) {
                for (String childId : organization.getChildIds()) {
                    Organization childOrganization = organizationDao.findById(childId);
                    setScopedOrganizationMap(childOrganization, organizationsFoundMap, organizationTypeId, endTypeLevel);
                }
            }
        }

    }

    private int getOrganizationTypeLevel(String typeId) {
        OrganizationType type = organizationTypeDao.findById(typeId);
        return type.level;
    }

    public List<String> getScopedOrganizationIdList(String startingOrganizationId) {
        List<Organization> organizationList = orgCache.findOrganizationsInTree(startingOrganizationId);
        return organizationList.stream().map(Organization::getId).collect(Collectors.toList());
    }

    public List<OrganizationType> findLowerNodeTypes(String organizationId) {
        return this.getAllowableOrganizationTypes(organizationId);
    }

    public List<OrganizationType> getOrganizationTypesReduced() {
        // TODO remove rp node types
        String orgId = getCurrentOrganizationId();
        List<OrganizationType> allAllowedTypes = this.getAllowableOrganizationTypes(orgId);
        return allAllowedTypes.stream().filter(at -> !rpNodeTypeIds.contains(at.getId())).collect(Collectors.toList());
    }

    public OrganizationType getOrganizationTypeById(String organizationTypeId) {
        return organizationTypeDao.findById(organizationTypeId);
    }

    public List<DmlssHost> getDmlssHostList() {
        return dmlssHostDao.findActiveHosts();
    }

    private List<String> getAncestryListOfIDs(String ancestry) {
        List<String> ancestryIds = new ArrayList<>();
        if (!StringUtil.isEmptyOrNull(ancestry)) {
            ancestryIds = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);
        }
        return ancestryIds;
    }

    public String getOrganizationHierarchyAsString(Organization org, String delimiter) {
        StringBuilder builder = new StringBuilder(100);

        List<String> ancestryIds = new ArrayList<>();

        if (!StringUtil.isEmptyOrNull(org.getAncestry())) {

            String tempAncestry = org.getAncestry().startsWith(",") ? org.getAncestry().substring(1) : org.getAncestry();
            ancestryIds = Arrays.asList(tempAncestry.split(","));
        }

        List<Organization> ancestryOrganizations = new ArrayList<>();

        for (String ancestryId : ancestryIds) {
            if (ancestryId != null && !ancestryId.isEmpty()) {

                Organization ancestryOrg = organizationDao.findById(ancestryId);

                if (ancestryOrg != null && ancestryOrg.nodeTypeRef != null
                        && !organizationTypeDao.isRootOrDevNodeType(ancestryOrg.nodeTypeRef.getId())) {

                    ancestryOrganizations.add(ancestryOrg);
                }
            }
        }

        for (int i = 0; i < ancestryOrganizations.size(); i++) {

            builder.append(ancestryOrganizations.get(i).getName());

            if (i != ancestryOrganizations.size() - 1) {
                builder.append(delimiter);
            }
        }

        return builder.toString();
    }

    private boolean invalidOrgTypeForParent(String orgTypeId, String parentId) {
        // validate the given org's type compared to the parent node
        List<OrganizationType> allowedTypes = getAllowedChildOrgTypes(parentId);
        if (allowedTypes != null) {
            boolean typeIsValid = false;
            for (OrganizationType validType : allowedTypes) {
                if (validType.getId().equals(orgTypeId)) {
                    typeIsValid = true;
                    break;
                }
            }
            if (!typeIsValid) {
                return true;
            }
        } else {
            // there are no allowed types for the parent in this case, so it's invalid.
            return true;
        }
        return false;
    }

    private boolean invalidOrgTypeForChildren(Organization organization) {
        if (organization.getChildIds().isEmpty()) {
            // there are no children, so valid
            return false;
        }

        List<OrganizationType> allowedChildTypes = getAllowedChildOrgTypes(organization.getId());
        if (allowedChildTypes == null) {
            // there are children, but no valid child-types, so invalid
            return true;
        }

        for (String existingChild : organization.getChildIds()) {
            boolean childTypeIsValid = false;
            Organization child = getOrganization(existingChild);
            boolean isChildDeleted = child.get_isDeleted();
            for (OrganizationType type : allowedChildTypes) {
                if (child.getOrganizationTypeRef().getId().equals(type.getId()) || isChildDeleted) {
                    childTypeIsValid = true;
                    break;
                }
            }
            if (!childTypeIsValid) {
                return true;
            }
        }
        // nothing failed, so call it valid
        return false;
    }

    private boolean invalidParentIdChange(Organization organization, String parentId) {
        // must make sure that the parent doesn't already contain an organization with this name + id
        //  this rule will probably have to be tightened down in the future.

        String orgId = organization.getId();


        if (!Objects.isNull(orgId)
                && (
                    !isRootOrDevOrganization(orgId)
                    && StringUtil.isEmptyOrNull(parentId)
                    )
            ){
            // a parent organization is required, otherwise, we'll be spawning a new root node
            // and there is no provision for that at this time.
            return true;
        }

        Organization parent = getOrganization(parentId);

        if (parent.getChildIds() != null) {
            for (String existingChild : parent.getChildIds()) {
                Organization otherChild = getOrganization(existingChild);

                if (
                        StringUtil.safeEquals(otherChild.nodeIdentifier, organization.nodeIdentifier)
                                && otherChild.getName().equalsIgnoreCase(organization.getName())
                                && !otherChild.getId().equals(organization.getId())
                                && !otherChild.get_isDeleted()) {
                    return true;
                }
            }
        }
        return false;
    }

    public DmlssHost getDmlssHostByDodaac(String dodaac) {
        return dmlssHostDao.getHostByDodaac(dodaac);
    }

    public List<ServiceProviderRef> getServiceProvidersAsRef() {
        List<ServiceProvider> allServices = serviceProviderDao.findAllEnabled();
        List<ServiceProviderRef> allServiceRefs = new ArrayList<>();
        for (ServiceProvider service : allServices) {
            ServiceProviderRef serviceRef = service.getRef();
            allServiceRefs.add(serviceRef);
        }

        return allServiceRefs;
    }

    public List<ServiceProvider> getServiceProviders() {
        return serviceProviderDao.findAll();
    }

    public ServiceProvider getServiceProviderById(@NotNull String id) {
        return serviceProviderDao.findById(id);
    }

    public List<ServiceProvider> getServiceProvidersByRole(String roleId) {
        return serviceProviderDao.getServiceProvidersByRole(roleId);
    }

    public List<OrganizationType> getAllowedChildOrgTypes(String organizationId) {
        List<OrganizationType> allowedOrgTypes = new ArrayList<>();
        String nodeId;

        if (StringUtil.isEmptyOrNull(organizationId)){
            return allowedOrgTypes;
        }

        Organization org = getOrganization(organizationId);
        Organization userOrg = getOrganization(organizationId);
        nodeId = this.getLastStructureOrganizationId(userOrg.getAncestry());

        if (nodeId != null) {
            String orgTypeId = org.getOrganizationTypeRef().getId();
            List<OrganizationTreeStructure> allowedTypes = organizationTreeStructureManager.getAllowedChildTypes(nodeId, orgTypeId);

            if (allowedTypes != null) {
                for (OrganizationTreeStructure orgTreeStructure : allowedTypes) {
                    for (OrganizationTypeRef orgTypeRef : orgTreeStructure.allowChildOrgTypeRefs) {
                        allowedOrgTypes.add(organizationTypeDao.findById(orgTypeRef.getId()));
                    }
                }
            }
        }

        allowedOrgTypes.sort(Comparator.comparingInt(a -> a.level));
        return allowedOrgTypes;
    }


    public List<OrganizationType> getAllowableOrganizationTypes(@NotNull String organizationId) {
        if (isDevOrganization(organizationId)) {
            return organizationTypeDao.getAllNonRootOrganizationTypes();
        } else if (isRootOrganization(organizationId)) {
            return organizationTypeDao.getAllButDevOrganizationTypes();
        } else {
            Organization userOrg = getOrganization(organizationId);
            String structureNode = this.getLastStructureOrganizationId(userOrg.getAncestry());
            List<OrganizationType> allowedOrgTypes = new ArrayList<>();
            List<OrganizationTreeStructure> agencyStructures = organizationTreeStructureManager.getOrganizationTreeStructures(structureNode);
            if (agencyStructures != null) {
                for (OrganizationTreeStructure orgTreeStructure : agencyStructures) {
                    OrganizationType orgType = getOrganizationTypeById(orgTreeStructure.nodeTypeRef.id);
                    if (allowedOrgTypes.stream().noneMatch(o -> o.getId().equalsIgnoreCase(orgType.getId()))) {
                        allowedOrgTypes.add(organizationTypeDao.findById(orgType.getId()));
                    }
                }
            }
            OrganizationType userOrgType = organizationTypeDao.findById(userOrg.nodeTypeRef.id);
            // todo remove level - use structure?
            int startingLevel = userOrgType.level;
            allowedOrgTypes.sort(Comparator.comparingInt(a -> a.level));
            return allowedOrgTypes.stream().filter(t -> t.level >= startingLevel).collect(Collectors.toList());
        }
    }

    private String getLastStructureOrganizationId(String userOrganizationAncestry) {
        AtomicReference<String> lastStructureNodeId = new AtomicReference<>();
        String ancestryValue = userOrganizationAncestry.startsWith(",") ? userOrganizationAncestry.substring(1) : userOrganizationAncestry;
        List<String> list = Arrays.asList(ancestryValue.split(","));
        list.forEach(id -> {
            if (organizationTreeStructureManager.hasNodeStructure(id)) {
                lastStructureNodeId.set(id);
            }
        });
        return lastStructureNodeId.get();
    }

    public Organization getAncestorOrgOfOrgType(@NotNull String organizationId, @NotNull String targetOrgTypeId) {
        Organization returnOrg = null;

        Organization org = organizationDao.findById(organizationId);
        if (org == null) {
            throw new ApplicationException("Unable to find organization");
        }

        if (org.nodeTypeRef.id.equals(targetOrgTypeId)) {
            return org;
        }

        List<String> ancestorIds = getAncestryListOfIDs(org.getAncestry());
        List<Organization> ancestorOrgs = organizationDao.findByIds(ancestorIds);
        for (Organization ancestorOrg : ancestorOrgs) {
            if (ancestorOrg.nodeTypeRef.id.equals(targetOrgTypeId)) {
                returnOrg = ancestorOrg;
                break;
            }
        }

        return returnOrg;
    }

    public List<String> getOrganizationIdsAtAndBelow(@NotNull String organizationId) {
        // Because 'ancestry' field includes the self/root orgId, result set will be inclusive of self/root.
        return organizationDao.findAllDescendantIds(organizationId);
    }

    public List<String> getOrganizationIdsBelow(@NotNull String organizationId) {
        return organizationDao.findAllDescendantIds(organizationId)
                .stream()
                .filter(descendentOrgId -> !organizationId.equals(descendentOrgId))
                .collect(Collectors.toList());
    }

    public boolean isDoDOrganization(@NotNull String organizationId) {
        return organizationDao.isDoDOrganization(organizationId);
    }

    private void validateOrganization(Organization organization, String parentId) {
        String errorMsgDupeForParent = "An organization can't have two sub-organizations with the same Name and Label.";
        String errorMsgBadOrgType = "The organization type is invalid.";

        if (invalidParentIdChange(organization, parentId)) {
            throw new ApplicationException(errorMsgDupeForParent);
        }

        if (!Objects.isNull(organization.getId()) && (!isRootOrDevOrganization(organization.getId())) &&
                invalidOrgTypeForParent(organization.getOrganizationTypeRef().getId(), parentId)) {
            throw new ApplicationException(errorMsgBadOrgType);
        }

        if (invalidOrgTypeForChildren(organization)) {
            throw new ApplicationException(errorMsgBadOrgType);
        }

    }

    private OrganizationType getNextOrganizationTypeForCreate(@NotNull String organizationId) {
        OrganizationType defaultNextType = new OrganizationType();

        List<OrganizationType> allowedTypes = getAllowedChildOrgTypes(organizationId);
        if (!allowedTypes.isEmpty()) {
            defaultNextType = allowedTypes.get(0);
            for (OrganizationType orgType : allowedTypes) {
                if (orgType.level < defaultNextType.level) {
                    defaultNextType = orgType;
                }
            }
        }
        return defaultNextType;
    }

    private List<String> getAncestorIdList(Organization org) {
        String orgId = org.getId();
        String ancestry = org.getAncestry();
        ancestry = ancestry.replace(orgId + ",", "");
        List<String> ancestryIdList = StringUtil.convertCsvToList(ancestry, StringUtil.EIncludeEmpty.No);
        return ancestryIdList;
    }

    private List<String> getDescendantIdList(String orgId) {
        return getDescendantStream(orgId)
                .map(Organization::getId)
                .collect(Collectors.toList());
    }

    private List<String> getScopedIdList() {

        List<String> scopedIds = new ArrayList<>();
        String currentOrganizationId = getCurrentOrganizationId();
        Organization currentOrganization = organizationDao.findById(currentOrganizationId);

        List<String> ancestorIdList = getAncestorIdList(currentOrganization);
        scopedIds.addAll(ancestorIdList);
        scopedIds.add(currentOrganizationId);
        List<String> descendantIdList = getDescendantIdList(currentOrganizationId);
        scopedIds.addAll(descendantIdList);

        return scopedIds;

    }

    private String getCurrentOrganizationId() {
        String scopedOrganizationId = this.getCurrentUser().currentOrgId;
        if (StringUtil.isEmptyOrNull(scopedOrganizationId) || isDevOrganization(scopedOrganizationId)) {
            Organization org = organizationDao.getLogiColeOrganizationRoot();
            scopedOrganizationId = org.getId();
        }
        return scopedOrganizationId;
    }


    public void addUpdateDmlssCustomers(List<EhrSiteCustomer> customers) {

        Date lastDmlssSyncDate = new Date();
        Set<String> siteOrgs = new HashSet<>();

        for (EhrSiteCustomer customer : customers) {
            logger.info("!!!!!!!!!!!! customer dodaac, customerOrgId - " + customer.siteOrgId + ", " + customer.custOrgSerial);

            EhrSiteCustomer persisted = dmlssCustomerOrgDao.findBySiteCustomer(customer.siteOrgId, customer.custOrgSerial);
            siteOrgs.add(customer.siteOrgId);

            if (persisted == null) {
                customer.lastDmlssSyncDate = lastDmlssSyncDate;
                dmlssCustomerOrgDao.insert(customer);
            } else {
                persisted.customerName = customer.customerName;
                persisted.custOrgSerial = customer.custOrgSerial;
                persisted.siteName = customer.siteName;
                persisted.sosCd = customer.sosCd;
                persisted.lastDmlssSyncDate = lastDmlssSyncDate;
                dmlssCustomerOrgDao.update(persisted);
            }
        }

        // Remove all customers that have not been refresh for the sites that were updated
        for (String siteorg : siteOrgs) {
            dmlssCustomerOrgDao.deleteEhrSiteCustomersNotRefreshed(siteorg, lastDmlssSyncDate);
        }

    }

    public List<EhrSiteCustomer> getCustomerOrgs() {
        return dmlssCustomerOrgDao.findAll();
    }

    public List<EhrSiteCustomer> getCustomerOrgsBySite(String siteId) {
        return dmlssCustomerOrgDao.getCustomerOrgsBySite(siteId);
    }

    public EhrSiteCustomer saveCustomerOrg(EhrSiteCustomer ehrSiteCustomer) {
        EhrSiteCustomer dbEhrSiteCustomer = dmlssCustomerOrgDao.findById(ehrSiteCustomer.getId());
        if (dbEhrSiteCustomer != null) {
            dbEhrSiteCustomer.sendEquipmentCatalogEnabledFlag = ehrSiteCustomer.sendEquipmentCatalogEnabledFlag;
            dbEhrSiteCustomer.sendItemCatalogEnabledFlag = ehrSiteCustomer.sendItemCatalogEnabledFlag;
            dbEhrSiteCustomer = dmlssCustomerOrgDao.update(dbEhrSiteCustomer);
        }

        return dbEhrSiteCustomer;
    }

    public List<DmlssHost> getDmlssHosts() {
        return dmlssHostDao.findAll();
    }

    public DmlssHost getDmlssHostById(@NotNull String id) {
        return dmlssHostDao.findById(id);
    }

    public List<String> getOrgLabelsNotInDmlssHost() {
        List<String> orgIdentifiers = new ArrayList<>();
        List<Organization> orgs = organizationDao.findOrganizationsByType(OrganizationType.SITE_TYPE_NAME);
        List<DmlssHost> dmlssHosts = dmlssHostDao.findAll();
        List<String> dmlssHostDodaacs = new ArrayList<>();
        dmlssHosts.forEach(dmlssHost -> dmlssHostDodaacs.add(dmlssHost.dodaac));

        for (Organization org : orgs) {
            if (!StringUtil.isEmptyOrNull(org.nodeIdentifier) && !dmlssHostDodaacs.contains(org.nodeIdentifier)) {
                orgIdentifiers.add(org.nodeIdentifier);
            }
        }

        return orgIdentifiers;
    }

    public List<String> getOrganizationIdsByMilServiceIdAndType(String milServiceId, String type) {
        List<String> orgIdentifiers = new ArrayList<>();

        List<Organization> orgs = organizationDao.findOrganizationsByMilServiceIdAndType(milServiceId, type);

        for (Organization org : orgs) {
            orgIdentifiers.add(org._id.toString());
        }

        return orgIdentifiers;
    }

    public void deleteDmlssHost(String id) {
        dmlssHostDao.deleteById(id);
    }

    public void updateDmlssHostLastSyncTime(String dodaac, Date siteCatalogLastSyncTime) {
        DmlssHost dmlssHost = dmlssHostDao.getHostByDodaac(dodaac);
        dmlssHost.siteCatalogLastSyncTime = siteCatalogLastSyncTime;
        dmlssHostDao.update(dmlssHost);
    }

    public DmlssHost saveDmlssHost(DmlssHost dmlssHost) {
        DmlssHost dmlssHostUpdate;
        String id = dmlssHost.getId();

        if (!StringUtil.isBlankOrNull(id)) {
            dmlssHostUpdate = dmlssHostDao.findById(id);
            if (dmlssHostUpdate != null) {
                DmlssHost duplicateDmlssHost = getDmlssHostByDodaac(dmlssHost.dodaac);
                if (duplicateDmlssHost != null && !(duplicateDmlssHost.getId().equals(id))) {
                    throw new ApplicationException("Update Failed - DODAAC already exists.");
                }

                dmlssHostDao.updateHostInfo(dmlssHost);
            } else {
                throw new ApplicationException("Update Failed - DMLSS Host not found.");
            }
        } else {
            dmlssHostUpdate = getDmlssHostByDodaac(dmlssHost.dodaac);
            if (dmlssHostUpdate != null) {
                throw new ApplicationException("Create Failed - DODAAC already exists.");
            }

            dmlssHostUpdate = new DmlssHost();

            if (!DateUtil.safeDateEquals(dmlssHost.siteCatalogLastSyncTime, DateUtil.getMinValue())) {
                dmlssHost.siteCatalogLastSyncTime = DateUtil.getMinValue();
            }

            if (!StringUtil.isEmptyOrNull(dmlssHost.dodaac)) {
                dmlssHostUpdate.dodaac = dmlssHost.dodaac;
            }
            if (!StringUtil.isEmptyOrNull(dmlssHost.hostname)) {
                dmlssHostUpdate.hostname = dmlssHost.hostname;
            }
            if (!StringUtil.isEmptyOrNull(dmlssHost.ip)) {
                dmlssHostUpdate.ip = dmlssHost.ip;
            }
            dmlssHostUpdate.isFacilitySyncEnabled = dmlssHost.isFacilitySyncEnabled;
            dmlssHostUpdate.isRPFuncEnabled = dmlssHost.isRPFuncEnabled;

            Organization organization = organizationDao.findByOrganizationIdentifier(dmlssHost.dodaac);
            if (organization != null) {
                dmlssHostUpdate.nodeRef = organization.getRef();
            }

            dmlssHostUpdate = dmlssHostDao.insert(dmlssHostUpdate);
        }
        return dmlssHostUpdate;
    }

    public Boolean isSiteAndCustomerOrgIdValid(String dodaac, String customerOrgId) {
        return dmlssCustomerOrgDao.isSiteAndCustomerValid(dodaac, customerOrgId);
    }

    public List<EhrSiteCustomer> getEhrSiteCustomers(String type) {
        return dmlssCustomerOrgDao.getEhrSiteCustomers(type);
    }

    public EhrSiteCustomer findBySiteCustomerOrgId(String siteOrgId, String customerOrgId) {
        return dmlssCustomerOrgDao.findBySiteCustomerOrgId(siteOrgId, customerOrgId);
    }

    public void updateLastEquipmentDate(EhrSiteCustomer customer, Date updateDate) {
        dmlssCustomerOrgDao.updateLastEquipmentDate(customer.getId(), updateDate);
    }

    public void updateLastItemCatalogDate(EhrSiteCustomer siteCustomer, Date updateDate) {
        dmlssCustomerOrgDao.updateLastItemCatalogDate(siteCustomer.getId(), updateDate);

    }

    public List<EhrSiteCustomer> getItemMasterEnabledCustomerOrgs() {
        return dmlssCustomerOrgDao.getItemMasterEnabledCustomerOrgs();
    }

    public EhrSiteCustomer resetItemCatalogSyncDate(String id) {
        dmlssCustomerOrgDao.resetItemCatalogSyncDate(id);
        return dmlssCustomerOrgDao.findById(id);
    }

    public EhrSiteCustomer resetEquipmentCatalogSyncDate(String id) {
        dmlssCustomerOrgDao.resetEquipmentCatalogSyncDate(id);
        return dmlssCustomerOrgDao.findById(id);
    }

    public EhrSiteCustomer getEhrSiteCustmer(String siteId, String customerId) {
        return dmlssCustomerOrgDao.getEhrSiteCustomer(siteId, customerId);
    }

    public List<String> getNodeIdentifiersByScopeAndOrganizationType(String scopeNodeId, String organizationType) {
        List<Organization> nodeIdentifiers = organizationDao.getOrganizationsByScopeAndOrganizationType(scopeNodeId, organizationType);
        return nodeIdentifiers.stream()
                .filter(o -> !o.nodeIdentifier.isEmpty())
                .map(o -> o.nodeIdentifier)
                .distinct()
                .collect(Collectors.toList());
    }

    public List<OrganizationType> getOrganizationTypesBelow(String organizationId, boolean realPropertyTypes) {
        Organization parentOrganization = organizationDao.findById(organizationId);
        return organizationTypeDao.getLevelsBelow(parentOrganization.getOrganizationTypeRef().getId(), realPropertyTypes);
    }

    public List<Organization> getOrganizationsByAncestry(String ancestry) {
        List<String> ids = getAncestryListOfIDs(ancestry);
        return organizationDao.findByIds(ids);
    }

    public List<String> getAllOrganizationIdentifiersAtOrBelow(String organizationId) {
        return organizationDao.getAllOrganizationIdentifiersAtOrBelow(organizationId);
    }

    public List<Configuration> getAllConfigurations() {
        return configurationManagerFactory.buildConfigurationManager().getAllConfigurations();
    }

    public Configuration addUpdateConfiguration(Configuration configuration) {
        return configurationManagerFactory.buildConfigurationManager().addUpdateConfiguration(configuration);
    }

    public Configuration getConfiguration(String id) {
        return configurationManagerFactory.buildConfigurationManager().getConfiguration(id);
    }

    public Configuration getConfigurationByName(String name) {
        return configurationManagerFactory.buildConfigurationManager().getConfigurationByName(name);
    }

    public Organization findByDmlssKey(String dmlssKey) {
        return organizationDao.findByDmlssKey(dmlssKey);
    }

    public Organization findByParentIdAndNodeIdentifier(String parentId, String nodeIdentifier) {
        return organizationDao.findByParentIdAndNodeIdentifier(parentId, nodeIdentifier);
    }

    public List<Organization> findByNodeTypeIdAndParentId(String nodeTypeId, String parentId) {
        return organizationDao.findByNodeTypeIdAndParentId(nodeTypeId, parentId);
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        if ("RoleRef".equals(dataReferenceUpdate.getRefObjectName())) {
            RoleRef roleRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), RoleRef.class);
            if (dataReferenceUpdate.getEntityDeleted()) {
                serviceProviderDao.deleteRoleRefs(roleRef);
            } else {
                serviceProviderDao.updateRoleRefs(roleRef);
            }
        }
    }

    public List<String> getOrgLabelsRPDisabledInDmlssHost() {
        List<DmlssHost> dmlssHosts = dmlssHostDao.findRPDisabledHosts();

        if (!ListUtil.isEmpty(dmlssHosts)) {
            return dmlssHosts.stream().map(host -> host.nodeRef.nodeIdentifier).distinct().collect(Collectors.toList());
        }
        return new ArrayList<>();
    }

    public List<OrganizationRef> getOrganizationRefByAgencyAndType(String targetTypeName, String ancestry) {
        return organizationDao.getOrganizationsByAgencyAndType(organizationDao.getAgencyOrganizationForUser(ancestry)._id.toString(),
                targetTypeName).stream().map(Organization::getRef).collect(Collectors.toList());
    }

    public List<Organization> getOrganizationsWithBusinessServiceDefinition(String businessServiceDefinitionId) {
        return organizationDao.getOrganizationsWithBusinessServiceDefinition(businessServiceDefinitionId);
    }

    public Organization addBusinessServiceDefinition(String organizationId, BusinessServiceDefinitionRef businessService) {
        Organization organization = organizationDao.findById(organizationId);
        if (Objects.nonNull(organization)) {
            if (Objects.isNull(organization.businessServices)) {
                organization.businessServices = new ArrayList<>();
            }
            organization.businessServices.add(businessService);
            organization = organizationDao.update(organization);
        }
        return organization;
    }

    public Organization removeBusinessServiceDefinition(String organizationId, String businessServiceId) {
        Organization organization = organizationDao.findById(organizationId);
        BusinessServiceDefinition businessServiceDefinition = businessServiceDefinitionManager.getBusinessServiceDefinition(businessServiceId);
        if (Objects.nonNull(organization) && Objects.nonNull(businessServiceDefinition) &&
                Objects.nonNull(organization.businessServices)) {
            BusinessServiceDefinitionRef ref = businessServiceDefinition.getRef();
            if (organization.businessServices.contains(ref)) {
                organization.businessServices.remove(ref);
                organization = this.organizationDao.update(organization);
            } else {
                throw new ApplicationException("Business service not found");
            }
        } else {
            throw new ApplicationException("Organization or Business service not found");
        }
        return organization;
    }

    public Organization addUpdateBusinessServiceDefinitions(String organizationId,
                                                            List<BusinessServiceDefinitionRef> businessServices) {
        return organizationDao.addUpdateOrganizationBusinessServiceDefinitions(organizationId, businessServices);
    }


    public int updateEffectiveBusinessServiceDefinitions(String ancestorNodeId) {
        int updateCount = 0;
        Organization ancestorOrg = organizationDao.findById(ancestorNodeId);
        // and check the effective business services of any org pointed to?

        if (Objects.nonNull(ancestorOrg)) {
            if (Objects.nonNull(ancestorOrg.businessServices) && !ancestorOrg.businessServices.isEmpty()) {
                List<Organization> organizations = organizationDao.getScopeUsingAncestry(ancestorNodeId);
                for (Organization org : organizations) {
                    if (org.getId().equalsIgnoreCase(ancestorNodeId)) {
                        org.effectiveBusinessServices = Stream.concat(org.businessServices.stream(),
                                org.effectiveBusinessServices.stream()).distinct().collect(Collectors.toList());
                        this.organizationDao.update(org);
                    } else {
                        this.updateOrganizationEffectiveBusinessServiceDefinitions(org, ancestorOrg.businessServices);
                        updateCount++;
                    }
                }
            }
        } else {
            throw new ApplicationException("Organization not found");
        }
        return updateCount;
    }


    private void updateOrganizationEffectiveBusinessServiceDefinitions(Organization organization,
                                                                       List<BusinessServiceDefinitionRef> ancestorBusinessServices) {
        if ((Objects.isNull(organization.businessServices) || organization.businessServices.isEmpty()) &&
                (Objects.isNull(organization.effectiveBusinessServices) || organization.effectiveBusinessServices.isEmpty())) {
            organization.effectiveBusinessServices = ancestorBusinessServices;
        } else {
            organization.effectiveBusinessServices = this.updateOrganizationEffectiveBusinessServices(organization.businessServices,
                    organization.effectiveBusinessServices, ancestorBusinessServices);
        }
        organizationDao.update(organization);
    }

    public List<BusinessServiceDefinitionRef> updateOrganizationEffectiveBusinessServices(
            List<BusinessServiceDefinitionRef> organizationBusinessServices,
            List<BusinessServiceDefinitionRef> currentEffectiveBusinessServices,
            List<BusinessServiceDefinitionRef> ancestorBusinessServices) {


        final List<BusinessServiceDefinitionRef> effectiveBusinessServiceDefinitionRefs = new ArrayList<>();
        for (BusinessServiceDefinitionRef bs : ancestorBusinessServices) {
            organizationBusinessServices.stream()
                    .filter(b -> b.id.equalsIgnoreCase(bs.id))
                    .findFirst()
                    .ifPresentOrElse(b -> {
                        // already have one no need for an effective one
                    }, () -> {
                        effectiveBusinessServiceDefinitionRefs.add(bs);
                    });
        }
        List<BusinessServiceDefinitionRef> eCopy = effectiveBusinessServiceDefinitionRefs;
        if (!currentEffectiveBusinessServices.isEmpty()) {
            eCopy = Stream.concat(eCopy.stream(),
                    currentEffectiveBusinessServices.stream()).distinct().collect(Collectors.toList());
        }
        return eCopy;

    }

    public boolean consumerHasProviderRef(String providerId) {
        return organizationDao.consumerHasProviderRef(providerId);
    }

    public void updateProviderReferences(ProviderRef providerRef) {
        organizationDao.updateConsumerProviderRefs(providerRef);
    }

    public boolean isRootOrDevOrganization(String organizationId) {
        return isDevOrganization(organizationId) || isRootOrganization(organizationId);
    }

    public Organization getLogiColeRootOrganization() {
        return organizationDao.getLogiColeOrganizationRoot();
    }

    public List<Organization> getAllOrganizationsByNodeTypeIds(List<String> organizationTypeIds) {
        return organizationDao.getOrganizationsByOrganizationTypeIds(organizationTypeIds);
    }

    public List<OrganizationRef> getCurrentUserScopedOrganizationRefs(String orgId) {
        return organizationDao.getScopeUsingAncestry(orgId).stream().map(Organization::getRef).collect(Collectors.toList());
    }

    public Organization addOrganizationConsumer(String organizationId, Consumer consumer) {
        Organization org = organizationDao.findById(organizationId);
        org.consumers.add(consumer);
        return organizationDao.save(org);
    }

    public Organization removeOrganizationConsumer(String organizationId, Consumer consumer) {
        Organization org = organizationDao.findById(organizationId);
        return organizationDao.save(org);
    }

    public boolean consumerExistsAtOrganization(String organizationId, Consumer consumer) {
        return organizationDao.consumerExistsAtOrganization(organizationId, consumer);
    }

    public boolean doesNodeIdentifierExistUnderParentOrganization(String orgId, String parentId, String nodeIdentifier) {
        return organizationDao.nodeIdentifierExistsUnderParentOrganization(orgId, parentId, nodeIdentifier);

    }

    public void saveOrganizationHierData(Organization organization) {
        organizationDao.saveHierData(organization);
    }

    public Organization addUpdateOrganizationMarketInfo(String organizationId,
                                                        MarketInfo marketInfo) {
        return organizationDao.addUpdateOrganizationMarketInfo(organizationId, marketInfo);
    }

    public Integer getMaxNodeImportAttachmentSize() {
        return organizationConfigurationManager.getMaxNodeImportAttachmentSize();
    }

    public NodeImportStatus processImportFile(String absolutePath, String purpose, String parentNodeTypeName, Attachment nodeImportRequest) {
        return nodeImportManager.processImportFile(absolutePath, purpose, parentNodeTypeName, nodeImportRequest);
    }

    public Organization getOrganizationByTypeRefIdAndOrgName(String typeRefId, String name) {
        return organizationDao.getOrganizationByTypeRefIdAndOrgName(typeRefId, name);
    }

    public List<OrganizationRef> getOrganizationRefByTypeAndAncestryId(String targetTypeName, String ancestry) {
        return organizationDao.getOrganizationRefByTypeAndAncestryId(ancestry,
                targetTypeName).stream().map(Organization::getRef).collect(Collectors.toList());

    }

    public DmlssHost getDmlssHostByNodeId(String nodeId) {
        return dmlssHostDao.getDmlssHostByNodeId(nodeId);
    }

    public Organization saveOrganizationMiscDetails(String id, String newStationId, String newFacilitiesEnterpriseRegion) {
        return organizationDao.saveOrganizationMiscDetails(id, newStationId, newFacilitiesEnterpriseRegion);
    }

    public TreeVersion updateOrganizationTree(String purpose, List<TreeChangeRequest> changeRequests) {
        final TreeVersion treeVersion = createNewTreeVersion(purpose);

        VersionRef versionRef = treeVersion.getRef();

        changeRequests.forEach(changeRequest -> {
            TreeChange treeChange = makeTreeChange(versionRef, changeRequest);
            treeVersion.changes.add(treeChange);
        });

        TreeVersion updatedTreeVersion = treeVersionDao.update(treeVersion);
        return updatedTreeVersion;
    }

    private TreeChange makeTreeChange(VersionRef versionRef, TreeChangeRequest changeRequest) {
        TreeChange treeChange = TreeChange.empty;

        switch (changeRequest.changeType) {
            case Move:
                treeChange = moveOrganization(versionRef, changeRequest.orgId, changeRequest.newParentId);
                break;
        }

        return treeChange;
    }

    private void removeChildOrganization(VersionRef versionRef, String childId, String parentId) {
        Organization parent = organizationDao.findById(parentId);
        List<String> newParentChildIds = parent.getChildIds().asList();
        newParentChildIds.remove(childId);
        TreeLocation newParentTreeLocation = new TreeLocation(parent.getParentId(), parent.getAncestry(), newParentChildIds);
        parent.setCurrentTreeLocation(versionRef, newParentTreeLocation);
        organizationDao.update(parent);
    }

    private void addChildOrganization(VersionRef versionRef, String childId, String parentId) {
        Organization parent = organizationDao.findById(parentId);

        // List<OrganizationType> allowedChildOrgTypes = getAllowedChildOrgTypes(parentId);


        List<String> newParentChildIds = parent.getChildIds().asList();
        newParentChildIds.add(childId);
        TreeLocation newParentUpdatedTreeLocation = new TreeLocation(parent.getParentId(), parent.getAncestry(), newParentChildIds);
        parent.setCurrentTreeLocation(versionRef, newParentUpdatedTreeLocation);
        organizationDao.update(parent, BaseMongoDao.ERefUpdateOptions.DO_NOT_SEND_REF_UPDATES);
    }

    public TreeChange moveOrganization(String purpose, String orgId, String newParentId) {
        TreeVersion newTreeVersion = createNewTreeVersion(purpose);
        return moveOrganization(newTreeVersion.getRef(), orgId, newParentId);
    }

    public TreeChange moveOrganization(VersionRef versionRef, String orgId, String newParentId) {
        TreeChange treeChange = new TreeChange();
        treeChange.changeType = Change.EChangeType.Move;

        Organization originalOrg = organizationDao.findById(orgId);

        validateOrganization(originalOrg, newParentId);

        TreeLocation originalOrgCurrentTreeLocation = originalOrg.getCurrentTreeLocation();
        treeChange.changingObject = originalOrg.getRef();

        Organization newParent = organizationDao.findById(newParentId);

        TreeLocation.Builder originalOrgBuilder = originalOrgCurrentTreeLocation.getBuilder();
        treeChange.before = originalOrg.getCurrentTreeLocation();

        removeChildOrganization(versionRef, orgId, originalOrg.getParentId());

        addChildOrganization(versionRef, orgId, newParentId);

        String newAncestry = newParent.getAncestry() + String.format("%s,", orgId);

        originalOrgBuilder.ancestry = newAncestry;
        originalOrgBuilder.parentId = newParentId;
        TreeLocation newOrgTreeLocation = originalOrgBuilder.build();

        originalOrg.setCurrentTreeLocation(versionRef, newOrgTreeLocation);
        originalOrg = organizationDao.update(originalOrg);

        // update all child ancestry strings
        List<Organization> childOrgs = organizationDao.getChildOrganizations(originalOrg.getId());
        childOrgs.forEach(org -> {
            String childOrgId = org.getId();
            TreeLocation.Builder builder = org.getCurrentTreeLocation().getBuilder();
            String oldChildAncestry = org.getAncestry();
            String newChildAncestry = newAncestry + String.format("%s,", childOrgId);
            builder.ancestry = builder.ancestry.replace(oldChildAncestry, newChildAncestry);
            TreeLocation newTreeLocation = builder.build();
            org.setCurrentTreeLocation(versionRef, newTreeLocation);
            organizationDao.update(org);
        });

        treeChange.after = originalOrg.getCurrentTreeLocation();
        return treeChange;
    }

    public void deleteOrganization(String purpose, String organizationId) {
        TreeVersion treeVersion = createNewTreeVersion(purpose);
        deleteOrganization(treeVersion.getRef(), organizationId);
    }

    private TreeVersion createNewTreeVersion(String purpose) {
        TreeVersion treeVersion = new TreeVersion();
        treeVersion.purpose = purpose;
        treeVersion = treeVersionDao.createNewVersion(treeVersion);
        return treeVersion;
    }

    public void deleteOrganization(VersionRef versionRef, String organizationId) {
        Organization organization = organizationDao.findById(organizationId);

        if (Objects.isNull(organization)) {
            throw new ApplicationException("Organization not found", new RuntimeException(String.format("Organization %s was not found", organizationId)));
        } else if (!organization.getChildIds().isEmpty()) {
            // don't remove a parent organization until children are moved or removed.
            throw new ApplicationException("Parent organization can't be removed until all children have been removed.");
        }

        String childId = organization.getId();
        String parentId = organization.getParentId();

        this.organizationDao.delete(organization);

        // remove the reference to the child in the parent
        this.removeChildOrganization(versionRef, childId, parentId);
    }

    public Organization createOrganization(String purpose, Organization organization, String parentId) {
        TreeVersion treeVersion = createNewTreeVersion(purpose);
        return createOrganization(treeVersion.getRef(), organization, parentId);
    }

    public Organization createOrganization(VersionRef versionRef, Organization organization, String parentId) {
        String errorOrganizationTypeRequired = "Organizations must have a Type.";

        // use the structures defined in OrganizationTreeStructure to set the org type.
        if (StringUtil.isEmptyOrNull(organization.getOrganizationTypeRef().getId())) {
            organization.nodeTypeRef = getNextOrganizationTypeForCreate(organization.getParentId()).getRef();
        }

        if (StringUtil.isEmptyOrNull(organization.getOrganizationTypeRef().name)) {
            throw new ApplicationException(errorOrganizationTypeRequired);
        }

        // validate the assignment of this organization to the parent
        this.validateOrganization(organization, parentId);

        if (StringUtil.isEmptyOrNull(organization.getId())) {
            organization = organizationDao.insert(organization);
        } else {
            organization = organizationDao.insert(organization, false);
        }
        String newOrgId = organization.getId();


        Organization parentOrg = organizationDao.findById(parentId);
        TreeLocation treeLocation = new TreeLocation(parentId, parentOrg.getAncestry() + newOrgId + ",", Collections.EMPTY_LIST);

        organization.setCurrentTreeLocation(versionRef, treeLocation);
        organization = organizationDao.update(organization, BaseMongoDao.ERefUpdateOptions.DO_NOT_SEND_REF_UPDATES);


        addChildOrganization(versionRef, newOrgId, parentId);
        return organization;
    }

}
