package logicole.gateway.services.system.mdb;

import logicole.gateway.common.DataReferenceMDB;
import logicole.common.datamodels.ref.EReferences;
import logicole.gateway.services.system.sync.ElementSyncProcessor;
import logicole.gateway.services.system.sync.EndpointSyncProcessor;
import logicole.gateway.services.system.sync.PermissionSyncProcessor;
import logicole.gateway.services.system.sync.RoleSyncProcessor;
import logicole.gateway.services.system.sync.StateSyncProcessor;
import logicole.gateway.services.user.UserService;

import javax.annotation.PostConstruct;
import javax.ejb.ActivationConfigProperty;
import javax.ejb.MessageDriven;
import javax.inject.Inject;

@MessageDriven(name = "SystemSyncMDB", activationConfig = {
        @ActivationConfigProperty(propertyName = "destinationLookup", propertyValue = "java:/topic/DataReferenceTopic"),
        @ActivationConfigProperty(propertyName = "destinationType", propertyValue = "javax.jms.Topic"),
        @ActivationConfigProperty(propertyName = "subscriptionDurability", propertyValue = "Durable"),
        @ActivationConfigProperty(propertyName = "shareSubscriptions", propertyValue = "true"),
        @ActivationConfigProperty(propertyName = "acknowledgeMode", propertyValue = "Auto-acknowledge"),

        @ActivationConfigProperty(propertyName = "subscriptionName", propertyValue = "SystemSyncMDB"),
        @ActivationConfigProperty(propertyName = "clientId", propertyValue = "SystemSyncMDB"),

        @ActivationConfigProperty(propertyName = "messageSelector", propertyValue =
                "UpdateType = 'RoleRef' " +
                        "OR UpdateType = 'PermissionRef' " +
                        "OR UpdateType = 'StateRef' " +
                        "OR UpdateType = 'ElementRef' " +
                        "OR UpdateType = 'EndpointRef' "
        )
})
public class SystemSyncMDB extends DataReferenceMDB {

    @Inject
    private RoleSyncProcessor roleSyncProcessor;
    @Inject
    private PermissionSyncProcessor permissionSyncProcessor;
    @Inject
    private StateSyncProcessor stateSyncProcessor;
    @Inject
    private ElementSyncProcessor elementSyncProcessor;
    @Inject
    private EndpointSyncProcessor endpointSyncProcessor;

    @Inject
    UserService userService;

    @PostConstruct
    protected void setupProcessors() {

        this.syncManager.addProcessor(EReferences.ROLE.toString(), roleSyncProcessor);
        this.syncManager.addProcessor(EReferences.PERMISSION.toString(), permissionSyncProcessor);
        this.syncManager.addProcessor(EReferences.STATE.toString(), stateSyncProcessor);
        this.syncManager.addProcessor(EReferences.ELEMENT.toString(), elementSyncProcessor);
        this.syncManager.addProcessor(EReferences.ENDPOINT.toString(), endpointSyncProcessor);
    }
}
