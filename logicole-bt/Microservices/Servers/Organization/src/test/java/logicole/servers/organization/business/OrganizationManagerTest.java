package logicole.servers.organization.business;

import logicole.common.datamodels.organization.*;
import logicole.common.general.exception.ApplicationException;
import logicole.servers.organization.business.finder.ESearchDirection;
import logicole.servers.organization.business.finder.IOrganizationMatcher;
import logicole.servers.organization.dao.DmlssHostDao;
import logicole.servers.organization.dao.OrganizationDao;
import logicole.servers.organization.dao.OrganizationTypeDao;
import logicole.servers.organization.dao.ServiceProviderDao;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static junit.framework.TestCase.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class OrganizationManagerTest {

    @Mock
    private OrganizationDao organizationDao;

    @Mock
    private OrganizationTypeDao organizationTypeDao;

    @Mock
    private ServiceProviderDao serviceProviderDao;

    @Mock
    private DmlssHostDao dmlssHostDao;

    @Mock
    private Organization organization;

    @Mock
    private ServiceProvider serviceProvider;

    @Mock
    private DmlssHost dmlssHost;

    @Spy
    @InjectMocks
    private OrganizationManager organizationManager;

    @Before
    public void setUp() throws Exception {
        organization = new Organization();
        organization.nodeIdentifier = "TEST";
        organization.serviceProviderRefs = new ArrayList<>();

        serviceProvider = new ServiceProvider();
        serviceProvider.consumer = new ServiceRoles();
        serviceProvider.consumer.roleRefs = new ArrayList<>();

        dmlssHost = new DmlssHost();
    }

    @Test
    public void getScopeUsingAncestry() {
    }

    @Test
    public void getServiceProviderByName() {
        String name = "test";

        doReturn(serviceProvider).when(serviceProviderDao).findByName(name);

        organizationManager.getServiceProviderByName(name);
    }

    @Test
    public void saveProviderConsumer_update() {
        String id = "5ce85395dd67e823e83bc176";
        serviceProvider.setId(id);

        doReturn(serviceProvider).when(serviceProviderDao).findById(id);
        doReturn(serviceProvider).when(serviceProviderDao).update(any(ServiceProvider.class));

        organizationManager.saveProviderConsumer(serviceProvider);
    }

    @Test
    public void saveProviderConsumer_insert() {
        String id = "5ce85395dd67e823e83bc176";
        serviceProvider.setId(id);

        doReturn(null).when(serviceProviderDao).findById(id);
        doReturn(serviceProvider).when(serviceProviderDao).insert(any(ServiceProvider.class));

        organizationManager.saveProviderConsumer(serviceProvider);
    }

    @Test
    public void saveServiceProviderRoles() throws ApplicationException {
        String id = "5ce85395dd67e823e83bc176";
        serviceProvider.setId(id);

        doReturn(serviceProvider).when(serviceProviderDao).findById(id);
        doReturn(serviceProvider).when(serviceProviderDao).update(any(ServiceProvider.class));

        organizationManager.saveServiceProviderRoles(serviceProvider);
    }

    @Test(expected = ApplicationException.class)
    public void saveServiceProviderRoles_notFound() throws ApplicationException {
        String id = "5ce85395dd67e823e83bc176";
        serviceProvider.setId(id);

        doReturn(null).when(serviceProviderDao).findById(id);

        organizationManager.saveServiceProviderRoles(serviceProvider);
    }

    @Test
    public void findConsumer() {
    }

    @Test
    public void saveConsumers() {
    }

    @Test
    public void saveOrgProviders() {
    }

    @Test
    public void getStandardStructureHierarchy() {
    }

    @Test
    public void getStandardStructureTypes() {
    }

    @Test
    public void getStandardStructureCodeNode() {
    }

    @Test
    public void buildStandardCodeTree() {
    }

    @Test
    public void getStdStructureCodeRef() {
    }

    @Test
    public void getOrgProvider() {
    }

    @Test
    public void findOrganizationsByIdentifier() {
    }

    @Test
    public void getOrganizationTreeById() {
    }

    @Test
    public void getOrganizationChildren() {
    }

    @Test
    public void getParentOrganization() {
    }

    @Test
    public void getOrganization() {
    }

    @Test
    public void getOrganizationRoleIds() {
    }

    @Test
    public void getOrganizationTypes() {
    }

    @Test
    public void getOrganizationTypeRefByName() {
    }

    @Test
    public void getOrganizationsInScopeByOrganizationTypeName() {
    }

    @Test
    public void getOrganizationsInScope() {
    }

    @Test
    public void findOrganizationsInScope() {
    }

    @Test
    public void getOrganizationOrgIdsForParent() {
    }

    @Test
    public void reSyncOrganizationAncestry() {
    }

    @Test
    public void getOrganizationRefById() {
    }

    @Test
    public void findParentOrgWithFinder() {
    }

    @Test
    public void saveOrganizationProviders() {
    }

    @Test
    public void saveOrgServiceProviders() throws ApplicationException {
        String id = "5ce85395dd67e823e83bc176";
        organization.setId(id);

        doReturn(organization).when(organizationDao).findById(id);
        doReturn(organization).when(organizationDao).update(any(Organization.class));

        organizationManager.saveOrgServiceProviders(organization);
    }

    @Test(expected = ApplicationException.class)
    public void saveOrgServiceProviders_notFound() throws ApplicationException {
        String id = "5ce85395dd67e823e83bc176";
        organization.setId(id);

        doReturn(null).when(organizationDao).findById(id);

        organizationManager.saveOrgServiceProviders(organization);
    }

    @Test
    public void saveOrganization() {
    }

    @Test
    public void getOrganizationHierarchy() {
    }

//    @Test
//    public void getOrganizationHierarchyAsString() {
//        Organization inOrg = new Organization();
//        inOrg.setAncestry(",org1,org2");
//        String delimiter = " / ";
//        Organization ancestryOrg = new Organization();
//        ancestryOrg.nodeTypeRef = new OrganizationTypeRef();
//        ancestryOrg.nodeTypeRef.id = "58efd84244c0a5e103d6f553";
//
//        doReturn(ancestryOrg).when(organizationDao).findById(any(String.class));
//
//        organizationManager.getOrganizationHierarchyAsString(inOrg, delimiter);
//    }

    @Test
    public void refreshOrganizationTreeData() {
    }

    @Test
    public void createOrganization() {
    }

    @Test
    public void getDmlssHostByDodaac() {
        String dodaac = "test";
        DmlssHost dmlssHost = new DmlssHost();

        doReturn(dmlssHost).when(dmlssHostDao).getHostByDodaac(dodaac);

        organizationManager.getDmlssHostByDodaac(dodaac);
    }

    @Test
    public void getServiceProvidersByRole() {
        String roleId = "1";
        List<ServiceProvider> serviceProviderList = new ArrayList<>();

        doReturn(serviceProviderList).when(serviceProviderDao).getServiceProvidersByRole(roleId);

        organizationManager.getServiceProvidersByRole(roleId);
    }

    @Test
    public void getAllowedChildOrgTypes() {
        String dodId = "58d0581bdf121dce611b71c9";
        List<OrganizationType> orgTypeList = new ArrayList<>();

        doReturn(orgTypeList).when(organizationManager).getAllowedChildOrgTypes(dodId);

        organizationManager.getAllowedChildOrgTypes(dodId);
    }

    @Test
    public void getAncestorOrgOfOrgType() {
        String id = "5b63588ad42dfdb7dc83dd06";
        String agencyId = "58efd61944c0a5e103d6f362";

        doReturn(organization).when(organizationManager).getAncestorOrgOfOrgType(id, agencyId);

        organizationManager.getAncestorOrgOfOrgType(id, agencyId);
    }

    @Test
    public void findOrgByFinderUpTest() {

        String startOrgId = "a";
        IOrganizationMatcher finder = mock(IOrganizationMatcher.class);
        when(finder.getSearchDirection()).thenReturn(ESearchDirection.UP);
        doReturn(null).when(organizationManager).findParentOrgWithFinder(startOrgId, finder);

        organizationManager.findOrgWithFinder(startOrgId, finder);

        verify(finder).getSearchDirection();
        verify(organizationManager, times(1)).findParentOrgWithFinder(startOrgId, finder);
        verify(organizationManager, times(0)).findChildTWithFinder(startOrgId, finder);

    }

    @Test
    public void findOrgByFinderDownTest() {

        String startOrgId = "a";
        Organization org = new Organization();
        IOrganizationMatcher finder = mock(IOrganizationMatcher.class);
        when(finder.getSearchDirection()).thenReturn(ESearchDirection.UP);
        doReturn(null).when(organizationManager).findParentOrgWithFinder(startOrgId, finder);

        organizationManager.findOrgWithFinder(startOrgId, finder);

        verify(finder).getSearchDirection();
        verify(organizationManager, times(1)).findParentOrgWithFinder(startOrgId, finder);
        verify(organizationManager, times(0)).findChildTWithFinder(startOrgId, finder);

    }

//    @Test
//    public void findParentOrgWithFinderMatchesNoParentTest() {
//        String startOrgId = "a";
//        Organization org = new Organization();
//        org.setParentId("b");
//
//        IOrganizationMatcher finder = mock(IOrganizationMatcher.class);
//        doReturn(org).when(organizationManager).getOrganization(startOrgId);
//
//        Organization org2 = new Organization();
//        doReturn(org2).when(organizationManager).getOrganization(org.getParentId());
//
//        when(finder.checkStartOrgMatch()).thenReturn(false);
//
//        organizationManager.findParentOrgWithFinder(startOrgId, finder);
//
//        verify(organizationManager).getOrganization(startOrgId);
//        verify(finder, times(1)).checkStartOrgMatch();
//        verify(finder, times(0)).matches(org);
//    }

//    @Test
//    public void findParentOrgWithFinderMatchesParentTest() {
//        String startOrgId = "a";
//        Organization org = new Organization();
//        org.setParentId("b");
//
//        IOrganizationMatcher finder = mock(IOrganizationMatcher.class);
//
//        Organization org2 = new Organization();
//        org2.setParentId("c");
//        doReturn(org).when(organizationManager).getOrganization(startOrgId);
//        doReturn(org2).when(organizationManager).getOrganization(org.getParentId());
//
//        when(finder.matches(org2)).thenReturn(new Organization());
//        when(finder.checkStartOrgMatch()).thenReturn(false);
//
//        organizationManager.findParentOrgWithFinder(startOrgId, finder);
//
//        verify(organizationManager).getOrganization(startOrgId);
//        verify(organizationManager).getOrganization(org.getParentId());
//        verify(finder, times(1)).checkStartOrgMatch();
//        verify(finder, times(1)).matches(org2);
//    }

    @Test
    public void getDmlssHosts() {
        List<DmlssHost> dmlssHostList = new ArrayList<>();

        doReturn(dmlssHostList).when(dmlssHostDao).findAll();

        organizationManager.getDmlssHosts();
    }

    @Test
    public void getDmlssHostById() {
        String id = "1";

        doReturn(dmlssHost).when(dmlssHostDao).findById(id);

        organizationManager.getDmlssHostById(id);
    }

    @Test
    public void getOrgLabelsNotInDmlssHost() {
        List<Organization> orgList = new ArrayList<>();
        organization.nodeIdentifier = "Test";
        orgList.add(organization);
        List<DmlssHost> dmlssHostList = new ArrayList<>();
        dmlssHost.dodaac = "Test";
        dmlssHostList.add(dmlssHost);

        doReturn(orgList).when(organizationDao).findOrganizationsByType(OrganizationType.SITE_TYPE_NAME);
        doReturn(dmlssHostList).when(dmlssHostDao).findAll();

        organizationManager.getOrgLabelsNotInDmlssHost();
    }

    @Test
    public void getOrgLabelsNotInDmlssHost_noLabel() {
        List<Organization> orgList = new ArrayList<>();
        organization.nodeIdentifier = "";
        orgList.add(organization);
        List<DmlssHost> dmlssHostList = new ArrayList<>();
        dmlssHost.dodaac = "Test";
        dmlssHostList.add(dmlssHost);

        doReturn(orgList).when(organizationDao).findOrganizationsByType(OrganizationType.SITE_TYPE_NAME);
        doReturn(dmlssHostList).when(dmlssHostDao).findAll();

        organizationManager.getOrgLabelsNotInDmlssHost();
    }

    @Test
    public void getOrgLabelsNotInDmlssHost_notInList() {
        List<Organization> orgList = new ArrayList<>();
        organization.nodeIdentifier = "NotInList";
        orgList.add(organization);
        List<DmlssHost> dmlssHostList = new ArrayList<>();
        dmlssHost.dodaac = "Test";
        dmlssHostList.add(dmlssHost);

        doReturn(orgList).when(organizationDao).findOrganizationsByType(OrganizationType.SITE_TYPE_NAME);
        doReturn(dmlssHostList).when(dmlssHostDao).findAll();

        organizationManager.getOrgLabelsNotInDmlssHost();
    }

    @Test
    public void deleteDmlssHost() {
        String id = "1";

        doNothing().when(dmlssHostDao).deleteById(id);

        organizationManager.deleteDmlssHost(id);
    }

    @Test
    public void saveDmlssHost_update() throws ApplicationException {
        String id = "5ce85395dd67e823e83bc176";
        String dodaac = "Test";
        dmlssHost.setId(id);
        dmlssHost.hostname = "Test";
        dmlssHost.ip = "0.0.0.1";
        dmlssHost.dodaac = dodaac;

        doReturn(dmlssHost).when(dmlssHostDao).findById(id);
        doReturn(null).when(organizationManager).getDmlssHostByDodaac(dodaac);

        //doReturn(dmlssHost).when(dmlssHostDao).update(any(DmlssHost.class));

        organizationManager.saveDmlssHost(dmlssHost);
    }

    @Test
    public void saveDmlssHost_create() throws ApplicationException {
        String dodaac = "Test";
        dmlssHost.dodaac = dodaac;

        doReturn(null).when(organizationManager).getDmlssHostByDodaac(dodaac);
        doReturn(organization).when(organizationDao).findByOrganizationIdentifier(dodaac);
        doReturn(dmlssHost).when(dmlssHostDao).insert(any(DmlssHost.class));

        organizationManager.saveDmlssHost(dmlssHost);
    }

    @Test(expected = ApplicationException.class)
    public void saveDmlssHost_notExists() throws ApplicationException {
        String id = "5ce85395dd67e823e83bc176";
        dmlssHost.setId(id);

        doReturn(null).when(dmlssHostDao).findById(id);

        organizationManager.saveDmlssHost(dmlssHost);
    }

    @Test(expected = ApplicationException.class)
    public void saveDmlssHost_alreadyExists() throws ApplicationException {
        String dodaac = "Test";
        dmlssHost.dodaac = dodaac;

        doReturn(dmlssHost).when(organizationManager).getDmlssHostByDodaac(dodaac);

        organizationManager.saveDmlssHost(dmlssHost);
    }

    @Test
    public void saveDmlssHost_orgNotExists() throws ApplicationException {
        String dodaac = "Test";
        dmlssHost.dodaac = dodaac;

        doReturn(null).when(organizationManager).getDmlssHostByDodaac(dodaac);
        doReturn(null).when(organizationDao).findByOrganizationIdentifier(dodaac);

        organizationManager.saveDmlssHost(dmlssHost);
    }

    @Test
    public void updateEffectiveBusinessServiceDefinitions() {
        BusinessServiceDefinitionRef refA = new BusinessServiceDefinitionRef();
        refA.id = "123456789";
        refA.name = "RefA";
        BusinessServiceDefinitionRef refB = new BusinessServiceDefinitionRef();
        refB.id = "987654321";
        refB.name = "RefB";
        BusinessServiceDefinitionRef refC = new BusinessServiceDefinitionRef();
        refC.id = "abcdefghi";
        refC.name = "RefC";
        BusinessServiceDefinitionRef refD = new BusinessServiceDefinitionRef();
        refD.id = "abc325ghi";
        refD.name = "RefD";


        List<BusinessServiceDefinitionRef> orgBusinessServices = new ArrayList<>();
        List<BusinessServiceDefinitionRef> orgEffectiveServices = new ArrayList<>();
        List<BusinessServiceDefinitionRef> ancestorBusinessServices = new ArrayList<>();
        List<BusinessServiceDefinitionRef> expectedBusinessServices = new ArrayList<>();

        ancestorBusinessServices.add(refA);
        ancestorBusinessServices.add(refC);
        ancestorBusinessServices.add(refD);

        orgBusinessServices.add(refA);

        orgEffectiveServices.add(refA);
        orgEffectiveServices.add(refB);
        orgEffectiveServices.add(refC);

        expectedBusinessServices.add(refA);
        expectedBusinessServices.add(refB);
        expectedBusinessServices.add(refC);
        expectedBusinessServices.add(refD);


        List<BusinessServiceDefinitionRef> effectiveBusinessServices;
        effectiveBusinessServices = organizationManager.updateOrganizationEffectiveBusinessServices(orgBusinessServices,
                orgEffectiveServices, ancestorBusinessServices);
        assertTrue(compareLists(expectedBusinessServices, effectiveBusinessServices));

    }

    private boolean compareLists(List<BusinessServiceDefinitionRef> a, List<BusinessServiceDefinitionRef> b) {
        boolean areEqual = true;
        if (a.size() == b.size()) {
            for (BusinessServiceDefinitionRef aa : a) {
                areEqual = b.stream().anyMatch(bb -> (aa.id.equalsIgnoreCase(bb.id)));
                if (!areEqual) {
                    break;
                }

            }
        } else {
            areEqual = false;
        }
        return areEqual;
    }
}
