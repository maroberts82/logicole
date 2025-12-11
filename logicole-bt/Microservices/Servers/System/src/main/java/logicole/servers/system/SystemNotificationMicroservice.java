package logicole.servers.system;

import logicole.apis.system.ISystemNotificationMicroserviceApi;
import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.system.SystemNotification;
import logicole.common.servers.servers.Microservice;
import logicole.servers.system.business.SystemNotificationManager;

import javax.annotation.PostConstruct;
import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class SystemNotificationMicroservice extends Microservice implements ISystemNotificationMicroserviceApi {
    @Inject
    private SystemNotificationManager systemNotificationManager;


    public SystemNotificationMicroservice() {
        super("System Notification");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = systemNotificationManager;
    }

    @Override
    public List<SystemNotification> getAllSystemNotifications() {
        return systemNotificationManager.getAllSystemNotifications();
    }

    @Override
    public List<SystemNotification> getActiveSystemNotifications() {

        return systemNotificationManager.getActiveSystemNotifications();
    }

    @Override
    public SystemNotification getSystemNotificationById(String notificationId) {

        return systemNotificationManager.getSystemNotificationById(notificationId);
    }

    @Override
    public SystemNotification addSystemNotification(SystemNotification systemNotification) {

        return systemNotificationManager.addSystemNotification(systemNotification);
    }

    @Override
    public SystemNotification saveSystemNotification(SystemNotification systemNotification) {

        return systemNotificationManager.saveSystemNotification(systemNotification);
    }

}
