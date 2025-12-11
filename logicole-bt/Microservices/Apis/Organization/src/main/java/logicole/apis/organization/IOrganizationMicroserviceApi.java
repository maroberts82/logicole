package logicole.apis.organization;

import logicole.common.api.IConfigurationMicroserviceApi;
import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.general.TreeNode;
import logicole.common.datamodels.general.tree.TreeChange;
import logicole.common.datamodels.general.tree.TreeChangeRequest;
import logicole.common.datamodels.general.tree.TreeVersion;
import logicole.common.datamodels.organization.*;

import javax.validation.constraints.NotNull;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.Date;
import java.util.List;

@Path("/organization")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IOrganizationMicroserviceApi extends IConfigurationMicroserviceApi {

    @POST
    @Path("/updateOrgRefs")
    void updateOrgRefs(OrganizationRef organizationRef);

    @GET
    @Path("/findLogisticsDescendants")
    List<Organization> findLogisticsDescendants(@QueryParam("orgId") String orgId);

    @GET
    @Path("/getArchiveOrganizations")
    List<ArchiveOrganization> getArchiveOrganizations();

    @GET
    @Path("/getScopedOrganizationIdList")
    List<String> getScopedOrganizationIdList(@QueryParam("startingOrgId") String startingOrgId);

    @GET
    @Path("/getServiceProvidersAsRef")
    List<ServiceProviderRef> getServiceProvidersAsRef();

    @GET
    @Path("/findLowerNodeTypes")
    List<OrganizationType> findLowerNodeTypes(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getServiceProviders")
    List<ServiceProvider> getServiceProviders();

    @GET
    @Path("/getServiceProviderById")
    ServiceProvider getServiceProviderById(@QueryParam("id") String id);

    @GET
    @Path("/getServiceProviderByName")
    ServiceProvider getServiceProviderByName(@QueryParam("name") String name);

    @POST
    @Path("/saveProviderConsumer")
    ServiceProvider saveProviderConsumer(ServiceProvider provider);

    @POST
    @Path("/saveServiceProviderRoles")
    ServiceProvider saveServiceProviderRoles(ServiceProvider provider);

    @GET
    @Path("/getStandardStructureCodeNode")
    StandardStructureCode getStandardStructureCodeNode(@QueryParam("type") String type, @QueryParam("code") String code);

    @GET
    @Path("/getStandardStructureTypes")
    List<String> getStandardStructureTypes();

    @GET
    @Path("/getProvider")
    ProviderRef getProvider(@QueryParam("startOrgId") String startOrgId, @QueryParam("providerName") String providerName);

    @POST
    @Path("/saveProvider")
    Provider saveProvider(Provider provider);

    @GET
    @Path("/findProviderById")
    Provider findProviderById(@QueryParam("id") String id);

    @GET
    @Path("/getOrganizationChildren")
    List<Organization> getOrganizationChildren(@QueryParam("parentId") String parentId);

    @GET
    @Path("/getOrganizationTreeChildren")
    List<TreeNode<Organization>> getOrganizationTreeChildren(@QueryParam("parentId") String parentId);


    @GET
    @Path("/getParentOrganization")
    Organization getParentOrganization(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getOrganization")
    Organization getOrganization(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getOrganizationByOrganizationIdentifier")
    Organization getOrganizationByOrganizationIdentifier(@QueryParam("organizationIdentifier") String organizationIdentifier);

    @POST
    @Path("/getOrganizationRoleIds")
    List<String> getOrganizationRoleIds(List<String> organizationIds);

    @POST
    @Path("/getOrganizationIdsByMilServiceIdAndType")
    List<String> getOrganizationIdsByMilServiceIdAndType(@QueryParam("milServiceId") String milServiceId, @QueryParam("type") String type);

    @GET
    @Path("/getOrganizationTypes")
    List<OrganizationType> getOrganizationTypes();

    @GET
    @Path("/getAllNonRootOrganizationTypes")
    List<OrganizationType> getAllNonRootOrganizationTypes();

    @GET
    @Path("/getOrganizationTypeById")
    OrganizationType getOrganizationTypeById(@QueryParam("organizationTypeId") String organizationTypeId);

    @GET
    @Path("/getOrganizationTypeRef")
    OrganizationTypeRef getOrganizationTypeRef(@QueryParam("organizationId") String organizationId);

    @POST
    @Path("/getOrganizationsInScope")
    List<Organization> getOrganizationsInScope(ScopeQuery scopeNode);

    @POST
    @Path("/getOrganizationIdsByScopeAndNodeTypes")
    List<String> getOrganizationIdsByScopeAndNodeTypes(ScopeNodeTypeQuery scopeNodeTypeQuery);

    @POST
    @Path("/getOrganizationsInScopeByOrganizationTypeName")
    List<Organization> getOrganizationsInScopeByOrganizationTypeName(ScopeQuery scopeNode);

    @GET
    @Path("/getOrganizationOrgIdsForParent")
    List<String> getOrganizationOrgIdsForParent(@QueryParam("startingOrganizationId") String startingOrganizationId);

    @GET
    @Path("/getOrganizationTypeRefByName")
    OrganizationTypeRef getOrganizationTypeRefByName(@QueryParam("typeName") String typeName);

    @GET
    @Path("/getOrganizationAncestryTreeById")
    TreeNode<Organization> getOrganizationAncestryTreeById(@QueryParam("organizationId") String organizationId,
                                                           @QueryParam("includeSiblings") boolean includeSiblings);

    @GET
    @Path("/getOrganizationTreeById")
    TreeNode<Organization> getOrganizationTreeById(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getDescendantOrganizationRefs")
    List<OrganizationRef> getDescendantOrganizationRefs(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/reSyncOrganizationAncestry")
    void reSyncOrganizationAncestry();

    @GET
    @Path("/reSyncOrganizationAncestryById")
    void reSyncOrganizationAncestryById(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getOrganizationRefById")
    OrganizationRef getOrganizationRefById(@QueryParam("organizationId") String organizationId);

    @POST
    @Path("/saveOrgServiceProviders")
    Organization saveOrgServiceProviders(Organization organization);

    @POST
    @Path("/saveOrganization")
    Organization saveOrganization(Organization organization);

    @GET
    @Path("/deleteOrganization")
    void deleteOrganization(@QueryParam("purpose") String purpose, @QueryParam("organizationId") String organizationId);

    @Produces(MediaType.TEXT_PLAIN)
    @GET
    @Path("/refreshOrganizationTree")
    Boolean refreshOrganizationTree();

    @GET
    @Path("/findOrganizationsByIdentifier")
    List<Organization> findOrganizationsByIdentifier(@QueryParam("searchString") String searchString);

    @GET
    @Path("/getOrganizationHierarchyAsString")
    String getOrganizationHierarchyAsString(@QueryParam("organizationId") String organizationId, @QueryParam("delimiter") String delimiter);

    @POST
    @Path("/getScopeUsingAncestry")
    List<Organization> getScopeUsingAncestry(AncestryQuery ancestryQuery);

    @POST
    @Path("/getOrganizationRefsByIdList")
    List<OrganizationRef> getOrganizationRefsByIdList(List<String> organizationIds);

    @GET
    @Path("/getOrganizationTypesReduced")
    List<OrganizationType> getOrganizationTypesReduced();

    @GET
    @Path("/getDmlssHostList")
    List<DmlssHost> getDmlssHostList();

    @POST
    @Path("/createOrganization")
    Organization createOrganization(@QueryParam("purpose") String purpose, @QueryParam("parentId") String parentId, Organization organization);

    @GET
    @Path("/getDmlssHostByDodaac")
    DmlssHost getDmlssHostByDodaac(@QueryParam("dodaac") String dodaac);

    @GET
    @Path("/getServiceProvidersByRole")
    List<ServiceProvider> getServiceProvidersByRole(@QueryParam("roleId") String roleId);

    @GET
    @Path("/getAllowedChildOrgTypes")
    List<OrganizationType> getAllowedChildOrgTypes(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getAncestorOrgOfOrgType")
    Organization getAncestorOrgOfOrgType(@QueryParam("organizationId") String organizationId, @QueryParam("targetOrgTypeId") String targetOrgTypeId);

    @GET
    @Path("/getOrganizationIdsAtAndBelow")
    List<String> getOrganizationIdsAtAndBelow(@NotNull @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getOrganizationIdsBelow")
    List<String> getOrganizationIdsBelow(@NotNull @QueryParam("organizationId") String organizationId);

    @GET
    @Path("/isDoDOrganization")
    boolean isDoDOrganization(@NotNull @QueryParam("organizationId") String organizationId);

    @POST
    @Path("/addUpdateDmlssCustomers")
    void addUpdateDmlssCustomers(List<EhrSiteCustomer> customers);

    @GET
    @Path("/getCustomerOrgs")
    List<EhrSiteCustomer> getCustomerOrgs();

    @GET
    @Path("/getCustomerOrgsBySite")
    List<EhrSiteCustomer> getCustomerOrgsBySite(@QueryParam("siteId") String siteId);

    @POST
    @Path("/saveCustomerOrg")
    EhrSiteCustomer saveCustomerOrg(EhrSiteCustomer ehrSiteCustomer);

    @GET
    @Path("/getDmlssHosts")
    List<DmlssHost> getDmlssHosts();

    @GET
    @Path("/getDmlssHostById")
    DmlssHost getDmlssHostById(@QueryParam("id") String id);

    @GET
    @Path("/getOrgLabelsNotInDmlssHost")
    List<String> getOrgLabelsNotInDmlssHost();

    @GET
    @Path("/deleteDmlssHost")
    boolean deleteDmlssHost(@QueryParam("id") String id);

    @POST
    @Path("/updateDmlssHostLastSyncTime")
    void updateDmlssHostLastSyncTime(@QueryParam("dodaac") String dodaac,
                                     @QueryParam("siteCatalogLastSyncTime") Date siteCatalogLastSyncTime);

    @POST
    @Path("/saveDmlssHost")
    DmlssHost saveDmlssHost(DmlssHost dmlssHost);

    @GET
    @Path("/isSiteAndCustomerValid")
    Boolean isSiteAndCustomerValid(@QueryParam("dodaac") String dodaac,
                                   @QueryParam("customerOrgId") String customerOrgId);

    @GET
    @Path("/getEhrSiteCustomers")
    List<EhrSiteCustomer> getEhrSiteCustomers(@QueryParam("type") String type);

    @GET
    @Path("/findBySiteCustomerOrgId")
    EhrSiteCustomer findBySiteCustomerOrgId(@QueryParam("siteOrgId") String siteOrgId, @QueryParam("customerOrgId") String customerOrgId);

    @POST
    @Path("/updateLastEquipmentDate")
    void updateLastEquipmentDate(EhrSiteCustomer customer, @QueryParam("updateDate") Date updateDate);

    @POST
    @Path("/updateLastItemCatalogDate")
    void updateLastItemCatalogDate(EhrSiteCustomer siteCustomer, @QueryParam("updateDate") Date updateDate);

    @GET
    @Path("/getItemMasterEnabledCustomerOrgs")
    List<EhrSiteCustomer> getItemMasterEnabledCustomerOrgs();

    @GET
    @Path("/resetItemCatalogSyncDate")
    EhrSiteCustomer resetItemCatalogSyncDate(@QueryParam("id") String id);

    @GET
    @Path("/resetEquipmentCatalogSyncDate")
    EhrSiteCustomer resetEquipmentCatalogSyncDate(@QueryParam("id") String id);

    @GET
    @Path("/getEhrSiteCustmer")
    EhrSiteCustomer getEhrSiteCustmer(@QueryParam("siteId") String siteId, @QueryParam("customerId") String customerId);

    @GET
    @Path("/getNodeIdentifiersByScopeAndOrganizationType")
    List<String> getNodeIdentifiersByScopeAndOrganizationType(@QueryParam("scopeNodeId") String scopeNodeId, @QueryParam("organizationType") String organizationType);

    @GET
    @Path("/getOrganizationTypesBelow")
    List<OrganizationType> getOrganizationTypesBelow(@QueryParam("organizationId") String organizationId, @QueryParam("realPropertyTypes") boolean realPropertyTypes);

    @GET
    @Path("/getOrganizationsByAncestry")
    List<Organization> getOrganizationsByAncestry(@QueryParam("ancestry") String ancestry);

    @GET
    @Path("/getAllOrganizationIdentifiersAtOrBelow")
    List<String> getAllOrganizationIdentifiersAtOrBelow(@QueryParam("organizationId") String organizationId);

    @GET
    @Path("/getOrgLabelsRPDisabledInDmlssHost")
    List<String> getOrgLabelsRPDisabledInDmlssHost();

    @GET
    @Path("/findByDmlssKey")
    Organization findByDmlssKey(@QueryParam("dmlssKey") String dmlssKey);

    @GET
    @Path("/findByParentIdAndNodeIdentifier")
    Organization findByParentIdAndNodeIdentifier(@QueryParam("parentId") String parentId, @QueryParam("nodeIdentifier") String nodeIdentifier);

    @GET
    @Path("/findByNodeTypeIdAndParentId")
    List<Organization> findByNodeTypeIdAndParentId(@QueryParam("nodeTypeId") String nodeTypeId, @QueryParam("parentId") String parentId);

    @GET
    @Path("/getOrganizationRefByAgencyAndType")
    List<OrganizationRef> getOrganizationRefByAgencyAndType(@QueryParam("targetTypeName") String targetTypeName, @QueryParam("ancestry") String ancestry);

    @GET
    @Path("/getOrganizationsWithBusinessServiceDefinition")
    List<Organization> getOrganizationsWithBusinessServiceDefinition(@QueryParam("businessServiceDefinitionId") String businessServiceDefinitionId);

    @GET
    @Path("/removeBusinessServiceDefinition")
    Organization removeBusinessServiceDefinition(@QueryParam("organizationId") String organizationId,
                                                 @QueryParam("businessServiceId") String businessServiceId);

    @POST
    @Path("/addBusinessServiceDefinition")
    Organization addBusinessServiceDefinition(@QueryParam("organizationId") String organizationId,
                                              BusinessServiceDefinitionRef businessService);

    @POST
    @Path("/updateBusinessServiceDefinitions")
    Organization addUpdateBusinessServiceDefinitions(@QueryParam("organizationId") String organizationId,
                                                     List<BusinessServiceDefinitionRef> businessServices);

    @GET
    @Path("/updateEffectiveBusinessServiceDefinitions")
    int updateEffectiveBusinessServiceDefinitions(@QueryParam("ancestorNodeId") String ancestorOrgId);

    @GET
    @Path("/consumerHasProviderRef")
    boolean consumerHasProviderRef(@QueryParam("providerId") String providerId);

    @GET
    @Path("/isRootOrDevOrganization")
    boolean isRootOrDevOrganization(@QueryParam("nodeId") String nodeId);

    @POST
    @Path("/getAllOrganizationsByNodeTypeIds")
    List<Organization> getAllOrganizationsByNodeTypeIds(List<String> nodeTypeIds);

    @GET
    @Path("/getArchiveOrganizationByIdentifier")
    ArchiveOrganization getArchiveOrganizationByIdentifier(@QueryParam("identifier") String identifier);


    @GET
    @Path("/getCurrentUserScopedOrganizationRefs")
    List<OrganizationRef> getCurrentUserScopedOrganizationRefs(@QueryParam("orgId") String orgId);

    @POST
    @Path("/addOrganizationConsumer")
    Organization addOrganizationConsumer(@QueryParam("organizationId") String organizationId, Consumer consumer);

    @POST
    @Path("/consumerExistsAtOrganization")
    boolean consumerExistsAtOrganization(@QueryParam("organizationId") String organizationId, Consumer consumer);

    @GET
    @Path("/doesNodeIdentifierExistUnderParentOrganization")
    boolean doesNodeIdentifierExistUnderParentOrganization(@QueryParam("orgId") String orgId,
                                                           @QueryParam("parentId") String parentId,
                                                           @QueryParam("nodeIdentifier") String nodeIdentifier);

    @POST
    @Path("/addUpdateOrganizationMarketInfo")
    Organization addUpdateOrganizationMarketInfo(@QueryParam("organizationId") String organizationId,
                                                 MarketInfo marketInfo);

    @GET
    @Path("/getMaxNodeImportAttachmentSize")
    Integer getMaxNodeImportAttachmentSize();

    @POST
    @Path("/processImportFile")
    NodeImportStatus processImportFile(@QueryParam("absolutePath") String absolutePath, @QueryParam("purpose") String purpose,
                                       @QueryParam("parentNodeTypeName") String parentNodeTypeName, Attachment nodeImportRequest);

    @GET
    @Path("/getOrganizationByTypeRefIdAndOrgName")
    Organization getOrganizationByTypeRefIdAndOrgName(@QueryParam("typeRefId") String typeRefId, @QueryParam("name") String name);

    @GET
    @Path("/getOrganizationRefByTypeAndAncestryId")
    List<OrganizationRef> getOrganizationRefByTypeAndAncestryId(@QueryParam("targetTypeName") String targetTypeName, @QueryParam("ancestry") String ancestry);

    @GET
    @Path("/getDmlssHostByNodeId")
    DmlssHost getDmlssHostByNodeId(@QueryParam("nodeId") String nodeId);

    @GET
    @Path("/saveOrganizationMiscDetails")
    Organization saveOrganizationMiscDetails(@QueryParam("id") String id, @QueryParam("newStationId") String newStationId, @QueryParam("newFacilitiesEnterpriseRegion") String newFacilitiesEnterpriseRegion);

    @POST
    @Path("/moveOrganization")
    public TreeChange moveOrganization(@QueryParam("purpose") String purpose, @QueryParam("orgId") String orgId, @QueryParam("newParentId") String newParentId) ;

    @POST
    @Path("/updateOrganizationTree")
    TreeVersion updateOrganizationTree(@QueryParam("purpose") String purpose, List<TreeChangeRequest> changeReqeusts);
}
