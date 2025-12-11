package logicole.servers.organization.business.finder;

import logicole.common.datamodels.organization.*;

public class ConsumerMatcher implements IOrganizationMatcher<Consumer> {

    private String startNodeId;
    private String providerType;
    private ESearchDirection searchDirection;
    private boolean doStartOrgMatch;

    public ConsumerMatcher(String startNodeId, String providerType, ESearchDirection direction, boolean doStartOrgMatch) {
        this.startNodeId = startNodeId;
        this.providerType = providerType;
        this.searchDirection = direction;
        this.doStartOrgMatch = doStartOrgMatch;
    }

    @Override
    public Consumer matches(Organization org) {
        Consumer atOrBelowConsumer = null;
        Consumer belowConsumer = null;
        if (org.consumers != null) {
            for (Consumer consumer : org.consumers) {
                if (consumer.providerRef != null) {
                    String consumerProviderType = consumer.providerRef.type;
                    if (consumerProviderType.equalsIgnoreCase(this.providerType)) {
                        if (EConsumerScope.AT_NODE.equals(consumer.scope)) {
                            atOrBelowConsumer = consumer;
                        } else {
                            belowConsumer = consumer;
                        }
                    }
                }
            }
        }
        Consumer retVal = null;
        if (startNodeId.equalsIgnoreCase(org.getId())) {
            if (atOrBelowConsumer != null) {
                retVal = atOrBelowConsumer;
            }
        } else {
            if (belowConsumer != null) {
                retVal = belowConsumer;
            } else if (atOrBelowConsumer != null) {
                retVal = atOrBelowConsumer;
            }
        }
        return retVal;
    }

    @Override
    public ESearchDirection getSearchDirection() {
        return  searchDirection;
    }

    @Override
    public boolean checkStartOrgMatch() {
        return doStartOrgMatch;
    }
}
