package logicole.servers.organization.finder;

import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.organization.ServiceProviderRef;
import logicole.servers.organization.business.finder.*;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class ServiceProviderRefFinderTest {

    private ServiceProviderRefMatcher finder;
    private String providerType = "providerType1";
    private String orgId = ObjectId.get().toHexString();

    Organization buildOrganization(String organizationId) {
        Organization organization = new Organization();
        organization.setId(organizationId);
        List<ServiceProviderRef> refs = new ArrayList<>();

        organization.serviceProviderRefs = refs;
        return organization;
    }

    ServiceProviderRef buildServiceProviderRef(String id) {
        ServiceProviderRef ref = new ServiceProviderRef();
        ref.id = id;
        ref.name = "Provider Ref";
        return ref;
    }

    private ServiceProviderRefMatcher buildFinder(ESearchDirection direction) {
        finder = new ServiceProviderRefMatcher(orgId, providerType, direction, true);
        return finder;
    }

    @Test
    public void matchesNodeTest() {

        finder = buildFinder(ESearchDirection.UP);
        Organization org = buildOrganization(orgId);

        ServiceProviderRef ref = buildServiceProviderRef(providerType);
        org.serviceProviderRefs.add(ref);

        ServiceProviderRef result = finder.matches(org);
        Assert.assertEquals(ref, result);
    }

    @Test
    public void notMatchesStartTest() {

        finder = buildFinder(ESearchDirection.DOWN);
        Organization org = buildOrganization(orgId);

        ServiceProviderRef ref = buildServiceProviderRef("aaa");
        org.serviceProviderRefs.add(ref);

        ServiceProviderRef result = finder.matches(org);
        Assert.assertNull(result);
    }

}
