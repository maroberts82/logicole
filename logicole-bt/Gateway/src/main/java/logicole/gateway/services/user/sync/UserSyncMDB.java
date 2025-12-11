package logicole.gateway.services.user.sync;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.user.UserService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "UserSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "UserSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "UserSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'OrganizationRef' " +
                        "OR UpdateType = 'RoleRef' " +
                        "OR UpdateType = 'PermissionRef' " +
                        "OR UpdateType = 'StateRef' " +
                        "OR UpdateType = 'ElementRef' " +
                        "OR UpdateType = 'EndpointRef' " +
                        "OR UpdateType = 'FeatureFlagRef' " +
                        "OR UpdateType = 'UserRequirementRef' " +
                        "OR UpdateType = 'BiReportRef' "
        )
})
public class UserSyncMDB extends DataReferenceMDB {

    @Inject
    private UserRoleSyncProcessor userRoleSyncProcessor;
    @Inject
    private UserPermissionSyncProcessor userPermissionSyncProcessor;
    @Inject
    private UserStateSyncProcessor userStateSyncProcessor;
    @Inject
    private UserElementSyncProcessor userElementSyncProcessor;
    @Inject
    private UserEndpointSyncProcessor userEndpointSyncProcessor;
    @Inject
    private UserReportSyncProcessor userReportSyncProcessor;
    @Inject
    private UserFeatureFlagSyncProcessor userFeatureFlagSyncProcessor;
    @Inject
    private UserRequestRequirementSyncProcessor userRequestRequirementSyncProcessor;

    @Inject
    UserService userService;

    @PostConstruct
    protected void setupProcessors() {
        this.gatewayService = userService;

        this.syncManager.addProcessor(EReferences.ROLE.toString(), userRoleSyncProcessor);
        this.syncManager.addProcessor(EReferences.PERMISSION.toString(), userPermissionSyncProcessor);
        this.syncManager.addProcessor(EReferences.STATE.toString(), userStateSyncProcessor);
        this.syncManager.addProcessor(EReferences.ELEMENT.toString(), userElementSyncProcessor);
        this.syncManager.addProcessor(EReferences.ENDPOINT.toString(), userEndpointSyncProcessor);
        this.syncManager.addProcessor(EReferences.REPORT.toString(), userReportSyncProcessor);
        this.syncManager.addProcessor(EReferences.FEATURE_FLAG.toString(), userFeatureFlagSyncProcessor);
        this.syncManager.addProcessor(EReferences.USER_REQUEST_REQUIREMENT.toString(), userRequestRequirementSyncProcessor);
    }
}
