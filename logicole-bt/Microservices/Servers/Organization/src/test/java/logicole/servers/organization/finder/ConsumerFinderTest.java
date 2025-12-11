package logicole.servers.organization.finder;

import logicole.common.datamodels.organization.*;
import logicole.servers.organization.business.finder.ConsumerMatcher;
import logicole.servers.organization.business.finder.ESearchDirection;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

public class ConsumerFinderTest {

    private ConsumerMatcher finder;

    Organization buildOrganization(String organizationId) {
        Organization organization = new Organization();
        organization.setId(organizationId);
        List<Consumer> consumers = new ArrayList<>();

        organization.consumers = consumers;
        return organization;
    }

    Consumer buildConsumer(String providerType, EConsumerScope scope) {
        Consumer consumer = new Consumer();
        ProviderRef providerRef = new ProviderRef();
        consumer.providerRef = providerRef;
        consumer.providerRef.type = providerType;
        consumer.scope = scope;
        return consumer;
    }

    @Test
    public void matchesStartNodeAtOrBelowTest() {

        String providerType = "providerType1";
        String orgId = ObjectId.get().toHexString();
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);
        Organization org = buildOrganization(orgId);

        Consumer consumer = buildConsumer(providerType, EConsumerScope.AT_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertEquals(consumer, result);
    }

    @Test
    public void matchesStartNodeAtOrBelowWithBelowTest() {

        String providerType = "providerType1";
        String orgId = ObjectId.get().toHexString();
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);
        Organization org = buildOrganization(orgId);

        Consumer consumer2 = buildConsumer(providerType, EConsumerScope.BELOW_NODE);
        org.consumers.add(consumer2);
        Consumer consumer = buildConsumer(providerType, EConsumerScope.AT_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertEquals(consumer, result);
    }

    @Test
    public void notMatchStartNodeAtOrBelowTest() {
        String providerType = "providerType";
        String providerType2 = "providerType2";
        String orgId = ObjectId.get().toHexString();
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);
        Organization org = buildOrganization(orgId);

        Consumer consumer = buildConsumer(providerType2, EConsumerScope.AT_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertNull(result);

    }

    @Test
    public void notMatchStartNodeBelowTest() {
        String providerType = "providerType";
        String orgId = ObjectId.get().toHexString();
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);
        Organization org = buildOrganization(orgId);

        Consumer consumer = buildConsumer(providerType, EConsumerScope.BELOW_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertNull(result);

    }

    @Test
    public void matchParentNodeBelowTest() {
        String providerType = "providerType";
        String orgId = ObjectId.get().toHexString();
        String b = ObjectId.get().toHexString();
        Organization org = buildOrganization(b);
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);

        Consumer consumer = buildConsumer(providerType, EConsumerScope.BELOW_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertEquals(consumer, result);
    }

    @Test
    public void matchParentNodeAtOrBelowTest() {
        String providerType = "providerType";
        String orgId = ObjectId.get().toHexString();
        String b = ObjectId.get().toHexString();

        Organization org = buildOrganization(b);
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);

        Consumer consumer = buildConsumer(providerType, EConsumerScope.AT_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertEquals(consumer, result);

    }

    @Test
    public void matchParentNodeBelowWithAtTest() {
        String providerType = "providerType";
        String orgId = ObjectId.get().toHexString();
        String b = ObjectId.get().toHexString();

        Organization org = buildOrganization(b);
        finder = new ConsumerMatcher(orgId, providerType, ESearchDirection.UP, true);

        Consumer consumer2 = buildConsumer(providerType, EConsumerScope.AT_NODE);
        org.consumers.add(consumer2);
        Consumer consumer = buildConsumer(providerType, EConsumerScope.BELOW_NODE);
        org.consumers.add(consumer);

        Consumer result = finder.matches(org);
        Assert.assertEquals(consumer, result);

    }
}
