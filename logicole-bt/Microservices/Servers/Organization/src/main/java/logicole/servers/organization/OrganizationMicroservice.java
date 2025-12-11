package logicole.servers.organization;

import logicole.apis.organization.IOrganizationMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.Configuration;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.general.tree.TreeChange;
import logicole.common.datamodels.general.tree.TreeChangeRequest;
import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.organization.AncestryQuery;
import logicole.common.datamodels.organization.ArchiveOrganization;
import logicole.common.datamodels.organization.BusinessServiceDefinitionRef;
import logicole.common.datamodels.organization.Consumer;
import logicole.common.datamodels.organization.DmlssHost;
import logicole.common.datamodels.organization.MarketInfo;
import logicole.common.datamodels.organization.NodeImportStatus;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationType;
import logicole.common.datamodels.organization.OrganizationTypeRef;
import logicole.common.datamodels.organization.Provider;
import logicole.common.datamodels.organization.ProviderRef;
import logicole.common.datamodels.organization.ScopeNodeTypeQuery;
import logicole.common.datamodels.organization.ScopeQuery;
import logicole.common.datamodels.organization.ServiceProvider;
import logicole.common.datamodels.organization.ServiceProviderRef;
import logicole.common.datamodels.organization.StandardStructureCode;
import logicole.common.servers.servers.Microservice;
import logicole.servers.organization.business.OrganizationManager;
import logicole.servers.organization.business.ProviderManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class OrganizationMicroservice extends Microservice<OrganizationManager> implements IOrganizationMicroserviceApi {

    @Inject
    private OrganizationManager orgManager;

    @Inject
    private ProviderManager providerManager;

    public OrganizationMicroservice() {
        super("Organization");
    }

    @PostConstruct
    public void postConstruct() {
        manager = orgManager;
    }

    @Override
    public void updateOrgRefs(OrganizationRef organizationRef) {
        orgManager.updateOrgRefs(organizationRef);
    }

    @Override
    public TreeNode<Organization> getOrganizationAncestryTreeById(String organizationId, boolean includeSiblings) {
        return orgManager.getOrganizationAncestryTreeById(organizationId, includeSiblings);
    }

    @Override
    public TreeNode<Organization> getOrganizationTreeById(String organizationId) {
        return orgManager.getOrganizationTreeById(organizationId);
    }

    @Override
    public List<OrganizationRef> getDescendantOrganizationRefs(String organizationId) {
        return orgManager.getDescendantOrganizationRefs(organizationId);
    }

    @Override
    public void reSyncOrganizationAncestry() {
        orgManager.reSyncOrganizationAncestry();
    }

    @Override
    public void reSyncOrganizationAncestryById(String organizationId) {
        orgManager.reSyncOrganizationAncestryById(organizationId);
    }

    @Override
    public OrganizationRef getOrganizationRefById(String organizationId) {
        return orgManager.getOrganizationRefById(organizationId);
    }

    @Override
    public Organization saveOrgServiceProviders(Organization organization) {
        return orgManager.saveOrgServiceProviders(organization);
    }

    @Override
    public Organization saveOrganization(Organization organization) {
        return orgManager.saveOrganization(organization);
    }

    @Override
    public void deleteOrganization(String purpose, String organizationId) {
        orgManager.deleteOrganization(purpose, organizationId);
    }

    @Override
    public List<String> getScopedOrganizationIdList(String startingOrgId) {
        return orgManager.getScopedOrganizationIdList(startingOrgId);
    }

    @Override
    public List<ServiceProviderRef> getServiceProvidersAsRef() {
        return orgManager.getServiceProvidersAsRef();
    }

    @Override
    public List<OrganizationType> findLowerNodeTypes(String organizationId) {
        return orgManager.findLowerNodeTypes(organizationId);
    }

    @Override
    public List<ServiceProvider> getServiceProviders() {
        return orgManager.getServiceProviders();
    }

    @Override
    public ServiceProvider getServiceProviderById(String id) {
        return orgManager.getServiceProviderById(id);
    }

    @Override
    public ServiceProvider getServiceProviderByName(String name) {
        return orgManager.getServiceProviderByName(name);
    }

    @Override
    public ServiceProvider saveProviderConsumer(ServiceProvider provider) {
        return orgManager.saveProviderConsumer(provider);
    }

    @Override
    public ServiceProvider saveServiceProviderRoles(ServiceProvider provider) {
        return orgManager.saveServiceProviderRoles(provider);
    }

    @Override
    public List<Organization> getScopeUsingAncestry(AncestryQuery ancestryQuery) {
        return orgManager.getScopeUsingAncestry(ancestryQuery);
    }

    @Override
    public List<OrganizationRef> getOrganizationRefsByIdList(List<String> organizationIds) {
        return orgManager.getOrganizationRefsByIdList(organizationIds);
    }

    @Override
    public List<OrganizationType> getOrganizationTypesReduced() {
        return orgManager.getOrganizationTypesReduced();
    }

    @Override
    public List<DmlssHost> getDmlssHostList() {
        return orgManager.getDmlssHostList();
    }

    @Override
    public Organization createOrganization(String purpose, String parentId, Organization organization) {
        return orgManager.createOrganization(purpose, organization, parentId);
    }

    @Override
    public StandardStructureCode getStandardStructureCodeNode(String type, String code) {
        return orgManager.getStandardStructureCodeNode(type, code);
    }

    @Override
    public List<String> getStandardStructureTypes() {
        return orgManager.getStandardStructureTypes();
    }

    @Override
    public ProviderRef getProvider(String startOrgId, String providerType) {
        return orgManager.getProvider(startOrgId, providerType);
    }

    @Override
    public Provider saveProvider(Provider provider) {
        return providerManager.saveProvider(provider);
    }

    @Override
    public Provider findProviderById(String id) {
        return providerManager.findProviderById(id);
    }

    @Override
    public List<Organization> getOrganizationChildren(String parentId) {
        return orgManager.getOrganizationChildren(parentId);
    }

    @Override
    public List<TreeNode<Organization>> getOrganizationTreeChildren(String parentId) {
        return orgManager.getOrganizationTreeChildren(parentId);
    }

    @Override
    public Organization getParentOrganization(String organizationId) {
        return orgManager.getParentOrganization(organizationId);
    }

    @Override
    public Organization getOrganization(String organizationId) {
        return orgManager.getOrganization(organizationId);
    }

    @Override
    public Organization getOrganizationByOrganizationIdentifier(String organizationIdentifier) {
        return orgManager.getOrganizationByOrgIdentifier(organizationIdentifier);
    }

    @Override
    public List<String> getOrganizationRoleIds(List<String> organizationIds) {
        return orgManager.getOrganizationRoleIds(organizationIds);
    }

    @Override
    public OrganizationTypeRef getOrganizationTypeRef(String organizationId) {
        return orgManager.getOrganizationTypeRef(organizationId);
    }

    @Override
    public List<OrganizationType> getOrganizationTypes() {
        return orgManager.getOrganizationTypes();
    }

    @Override
    public List<OrganizationType> getAllNonRootOrganizationTypes() {
        return orgManager.getAllNonRootOrganizationTypes();
    }

    @Override
    public OrganizationType getOrganizationTypeById(String organizationTypeId) {
        return orgManager.getOrganizationTypeById(organizationTypeId);
    }

    @Override
    public List<Organization> getOrganizationsInScope(ScopeQuery scopeNode) {
        return orgManager.getOrganizationsInScope(scopeNode.nodeTypeId, scopeNode.scopeList);
    }

    @Override
    public List<String> getOrganizationIdsByScopeAndNodeTypes(ScopeNodeTypeQuery scopeNodeTypeQuery) {
        return orgManager.getOrganizationIdsByScopeAndNodeTypes(scopeNodeTypeQuery.orgTypeList, scopeNodeTypeQuery.scopeList);
    }

    @Override
    public List<Organization> getOrganizationsInScopeByOrganizationTypeName(ScopeQuery scopeNode) {
        return orgManager.getOrganizationsInScopeByOrganizationTypeName(scopeNode.nodeTypeName, scopeNode.scopeList);
    }

    @Override
    public List<String> getOrganizationOrgIdsForParent(String startingOrganizationId) {
        return orgManager.getOrganizationOrgIdsForParent(startingOrganizationId);
    }

    @Override
    public OrganizationTypeRef getOrganizationTypeRefByName(String typeName) {
        return orgManager.getOrganizationTypeRefByName(typeName);
    }

    @Override
    public Boolean refreshOrganizationTree() {
        orgManager.refreshOrganizationTreeData();
        return true;
    }

    @Override
    public List<Organization> findLogisticsDescendants(String orgId) {
        return orgManager.findLogisticsDescendants(orgId);
    }

    @Override
    public List<ArchiveOrganization> getArchiveOrganizations() {
        return orgManager.getArchiveOrganizations();
    }

    @Override
    public ArchiveOrganization getArchiveOrganizationByIdentifier(String identifier) {
        return orgManager.getArchiveOrganizationByIdentifier(identifier);
    }

    @Override
    public List<OrganizationRef> getCurrentUserScopedOrganizationRefs(String orgId) {
        return orgManager.getCurrentUserScopedOrganizationRefs(orgId);
    }

    @Override
    public Organization addOrganizationConsumer(String organizationId, Consumer consumer) {
        return orgManager.addOrganizationConsumer(organizationId, consumer);
    }

    public boolean consumerExistsAtOrganization(String organizationId, Consumer consumer) {
        return orgManager.consumerExistsAtOrganization(organizationId, consumer);
    }

    @Override
    public boolean doesNodeIdentifierExistUnderParentOrganization(String orgId, String parentId, String nodeIdentifier) {
        return orgManager.doesNodeIdentifierExistUnderParentOrganization(orgId, parentId, nodeIdentifier);
    }

    @Override
    public List<Organization> findOrganizationsByIdentifier(String searchString) {
        return orgManager.findOrganizationsByIdentifier(searchString);
    }

    @Override
    public String getOrganizationHierarchyAsString(String organizationId, String delimiter) {
        Organization organization = orgManager.getOrganization(organizationId);
        if (organization != null) {
            return orgManager.getOrganizationHierarchyAsString(organization, delimiter);
        } else {
            return "";
        }
    }




    @Override
    public DmlssHost getDmlssHostByDodaac(String dodaac) {
        return orgManager.getDmlssHostByDodaac(dodaac);
    }

    @Override
    public List<ServiceProvider> getServiceProvidersByRole(String roleId) {
        return orgManager.getServiceProvidersByRole(roleId);
    }

    @Override
    public List<OrganizationType> getAllowedChildOrgTypes(String organizationId) {
        return orgManager.getAllowedChildOrgTypes(organizationId);
    }

    @Override
    public Organization getAncestorOrgOfOrgType(String organizationId, String targetOrgTypeId) {
        return orgManager.getAncestorOrgOfOrgType(organizationId, targetOrgTypeId);
    }

    @Override
    public List<String> getOrganizationIdsAtAndBelow(String organizationId) {
        return orgManager.getOrganizationIdsAtAndBelow(organizationId);
    }

    @Override
    public List<String> getOrganizationIdsBelow(String organizationId) {
        return orgManager.getOrganizationIdsBelow(organizationId);
    }

    public boolean isDoDOrganization(@NotNull String organizationId) {
        return orgManager.isDoDOrganization(organizationId);
    }

    @Override
    public void addUpdateDmlssCustomers(List<EhrSiteCustomer> customers) {
        orgManager.addUpdateDmlssCustomers(customers);
    }

    @Override
    public List<EhrSiteCustomer> getCustomerOrgs() {
        return orgManager.getCustomerOrgs();
    }

    @Override
    public List<EhrSiteCustomer> getCustomerOrgsBySite(String siteId) {
        return orgManager.getCustomerOrgsBySite(siteId);
    }

    @Override
    public EhrSiteCustomer saveCustomerOrg(EhrSiteCustomer ehrSiteCustomer) {
        return orgManager.saveCustomerOrg(ehrSiteCustomer);
    }

    @Override
    public List<DmlssHost> getDmlssHosts() {
        return orgManager.getDmlssHosts();
    }

    @Override
    public DmlssHost getDmlssHostById(String id) {
        return orgManager.getDmlssHostById(id);
    }

    @Override
    public List<String> getOrgLabelsNotInDmlssHost() {
        return orgManager.getOrgLabelsNotInDmlssHost();
    }

    @Override
    public List<String> getOrganizationIdsByMilServiceIdAndType(String milServiceId, String type) {
        return orgManager.getOrganizationIdsByMilServiceIdAndType(milServiceId, type);
    }

    @Override
    public boolean deleteDmlssHost(String id) {
        orgManager.deleteDmlssHost(id);
        return true;
    }

    public void updateDmlssHostLastSyncTime(String dodaac, Date siteCatalogLastSyncTime) {
        orgManager.updateDmlssHostLastSyncTime(dodaac, siteCatalogLastSyncTime);
    }

    @Override
    public DmlssHost saveDmlssHost(DmlssHost dmlssHost) {
        return orgManager.saveDmlssHost(dmlssHost);
    }

    @Override
    public Boolean isSiteAndCustomerValid(String dodaac, String customerOrgId) {
        return orgManager.isSiteAndCustomerOrgIdValid(dodaac, customerOrgId);
    }

    @Override
    public List<EhrSiteCustomer> getEhrSiteCustomers(String type) {
        return orgManager.getEhrSiteCustomers(type);
    }

    @Override
    public EhrSiteCustomer findBySiteCustomerOrgId(String siteOrgId, String customerOrgId) {
        return orgManager.findBySiteCustomerOrgId(siteOrgId, customerOrgId);
    }

    @Override
    public void updateLastEquipmentDate(EhrSiteCustomer customer, Date updateDate) {
        orgManager.updateLastEquipmentDate(customer, updateDate);
    }

    @Override
    public void updateLastItemCatalogDate(EhrSiteCustomer siteCustomer, Date updateDate) {
        orgManager.updateLastItemCatalogDate(siteCustomer, updateDate);
    }

    @Override
    public List<EhrSiteCustomer> getItemMasterEnabledCustomerOrgs() {
        return orgManager.getItemMasterEnabledCustomerOrgs();
    }

    @Override
    public EhrSiteCustomer resetItemCatalogSyncDate(String id) {
        return orgManager.resetItemCatalogSyncDate(id);
    }

    @Override
    public EhrSiteCustomer resetEquipmentCatalogSyncDate(String id) {
        return orgManager.resetEquipmentCatalogSyncDate(id);
    }

    @Override
    public EhrSiteCustomer getEhrSiteCustmer(String siteId, String customerId) {
        return orgManager.getEhrSiteCustmer(siteId, customerId);
    }

    @Override
    public List<String> getNodeIdentifiersByScopeAndOrganizationType(String scopeNodeId, String organizationType) {
        return orgManager.getNodeIdentifiersByScopeAndOrganizationType(scopeNodeId, organizationType);
    }

    @Override
    public List<Organization> getOrganizationsByAncestry(String ancestry) {
        return orgManager.getOrganizationsByAncestry(ancestry);
    }

    @Override
    public List<String> getAllOrganizationIdentifiersAtOrBelow(String organizationId) {
        return orgManager.getAllOrganizationIdentifiersAtOrBelow(organizationId);
    }

    @Override
    public List<OrganizationType> getOrganizationTypesBelow(String organizationId, boolean realPropertyTypes) {
        return orgManager.getOrganizationTypesBelow(organizationId, realPropertyTypes);
    }

    @Override
    public List<Configuration> getAllConfigurations() {
        return orgManager.getAllConfigurations();
    }

    @Override
    public Configuration addUpdateConfiguration(Configuration configuration) {
        return orgManager.addUpdateConfiguration(configuration);
    }

    @Override
    public Configuration getConfiguration(String id) {
        return orgManager.getConfiguration(id);
    }

    @Override
    public Configuration getConfigurationByName(String name) {
        return orgManager.getConfigurationByName(name);
    }

    @Override
    public Organization findByDmlssKey( String dmlssKey) {
        return orgManager.findByDmlssKey(dmlssKey);
    }

    @Override
    public Organization findByParentIdAndNodeIdentifier(String parentId, String nodeIdentifier) {
        return orgManager.findByParentIdAndNodeIdentifier(parentId, nodeIdentifier);
    }

    @Override
    public List<Organization> findByNodeTypeIdAndParentId(String nodeTypeId, String parentId) {
        return orgManager.findByNodeTypeIdAndParentId(nodeTypeId, parentId);
    }

	@Override
	public List<String> getOrgLabelsRPDisabledInDmlssHost() {
		return orgManager.getOrgLabelsRPDisabledInDmlssHost();
	}

    @Override
    public List<OrganizationRef> getOrganizationRefByAgencyAndType(String targetTypeName, String ancestry) {
        return orgManager.getOrganizationRefByAgencyAndType(targetTypeName, ancestry);
    }



    @Override
    public List<Organization> getOrganizationsWithBusinessServiceDefinition(String businessServiceDefinitionId) {
        return orgManager.getOrganizationsWithBusinessServiceDefinition(businessServiceDefinitionId);
    }

    @Override
    public Organization removeBusinessServiceDefinition(String organizationId, String businessServiceId) {
        return orgManager.removeBusinessServiceDefinition(organizationId, businessServiceId);
    }

    @Override
    public Organization addBusinessServiceDefinition(String organizationId, BusinessServiceDefinitionRef businessService) {
        return orgManager.addBusinessServiceDefinition(organizationId, businessService);
    }

    @Override
    public Organization addUpdateBusinessServiceDefinitions(String organizationId, List<BusinessServiceDefinitionRef> businessServices) {
        return orgManager.addUpdateBusinessServiceDefinitions(organizationId, businessServices);
    }

    @Override
    public int updateEffectiveBusinessServiceDefinitions(String ancestorNodeId) {
        return orgManager.updateEffectiveBusinessServiceDefinitions(ancestorNodeId);
    }

    @Override
    public boolean consumerHasProviderRef(String providerId) {
        return orgManager.consumerHasProviderRef(providerId);
    }

    @Override
    public boolean isRootOrDevOrganization(String nodeId) {
        return manager.isRootOrDevOrganization(nodeId);
    }

    @Override
    public List<Organization> getAllOrganizationsByNodeTypeIds(List<String> nodeTypeIds) {
        return manager.getAllOrganizationsByNodeTypeIds(nodeTypeIds);
    }

    @Override
    public Organization addUpdateOrganizationMarketInfo(String organizationId,
                                                        MarketInfo marketInfo) {
        return orgManager.addUpdateOrganizationMarketInfo(organizationId, marketInfo);
    }

    public Integer getMaxNodeImportAttachmentSize() {
        return manager.getMaxNodeImportAttachmentSize();
    }

    @Override
    public NodeImportStatus processImportFile(String absolutePath, String purpose, String parentNodeTypeName, Attachment nodeImportRequest) {
        return manager.processImportFile(absolutePath, purpose, parentNodeTypeName, nodeImportRequest);
    }

    @Override
    public Organization getOrganizationByTypeRefIdAndOrgName(String typeRefId, String name) {
        return manager.getOrganizationByTypeRefIdAndOrgName(typeRefId,name);
    }

    @Override
    public List<OrganizationRef> getOrganizationRefByTypeAndAncestryId(String targetTypeName, String ancestry) {
        return orgManager.getOrganizationRefByTypeAndAncestryId(targetTypeName, ancestry);
    }

    @Override
    public DmlssHost getDmlssHostByNodeId(String nodeId) {
        return orgManager.getDmlssHostByNodeId(nodeId);
    }

    @Override
    public Organization saveOrganizationMiscDetails(String id, String newStationId, String newFacilitiesEnterpriseRegion) {
        return orgManager.saveOrganizationMiscDetails(id, newStationId, newFacilitiesEnterpriseRegion);
    }

    @Override
    public TreeChange moveOrganization(String purpose, String orgId, String newParentId) {
        return orgManager.moveOrganization(purpose, orgId, newParentId);
    }

    @Override
    public TreeVersion updateOrganizationTree(String purpose, List<TreeChangeRequest> changeRequests) {
        return orgManager.updateOrganizationTree(purpose, changeRequests);
    }
}
