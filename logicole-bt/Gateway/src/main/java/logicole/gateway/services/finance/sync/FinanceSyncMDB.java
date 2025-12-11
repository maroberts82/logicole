package logicole.gateway.services.finance.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.gateway.services.finance.FinanceAdminService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "FinanceSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "FinanceSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "FinanceSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrderRef' " +
                        "OR UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'FundingSourceRef' " +
                        "OR UpdateType = 'FundingNodeRef'"
        )
})
public class FinanceSyncMDB extends DataReferenceMDB<FinanceAdminService> {
    @Inject
    FinanceAdminService financeAdminService;

    @PostConstruct
    public void postConstruct() {
        this.gatewayService = financeAdminService;
    }
}
