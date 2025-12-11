package logicole.servers.system.business;

import logicole.common.datamodels.system.SystemNotification;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.SystemNotificationDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class SystemNotificationManager extends BaseManager {

    @Inject
    private SystemNotificationDao systemNotificationDao;

    @PostConstruct
    public void postConstruct() {
        baseMongoDao = systemNotificationDao;
    }

    public List<SystemNotification> getAllSystemNotifications() {
        return systemNotificationDao.findAll();
    }

    public List<SystemNotification> getActiveSystemNotifications() {
        return systemNotificationDao.getActiveSystemNotifications();
    }

    public SystemNotification getSystemNotificationById(String notificationId) {
        return systemNotificationDao.findById(notificationId);
    }

    public SystemNotification addSystemNotification(SystemNotification systemNotification) {
        CurrentUserBtRef currentUserBtRef = getCurrentUser();
        systemNotification.updateBy = currentUserBtRef.fullName;
        systemNotification.updateDate = new Date();
        return systemNotificationDao.insert(systemNotification);
    }

    public SystemNotification saveSystemNotification(SystemNotification systemNotification) {

        SystemNotification systemNotificationUpdated = null;
        if (systemNotification != null) {
            CurrentUserBtRef currentUserBtRef =  getCurrentUser();
            systemNotification.updateBy = currentUserBtRef.fullName;
            systemNotification.updateDate = new Date();
            systemNotificationUpdated = systemNotificationDao.update(systemNotification);
        }

        return systemNotificationUpdated;
    }


}
