package logicole.servers.system.business;

import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.servers.business.BaseManager;
import logicole.servers.system.dao.ApplicationNotificationDao;

import java.util.List;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class ApplicationNotificationManager extends BaseManager {

    @Inject
    private ApplicationNotificationDao notificationDao;

    public void createNotification(ApplicationNotification notification) {
        notificationDao.insert(notification);
    }

    public List<ApplicationNotification> getUnreadNotifications() {
        CurrentUserBtRef currentUserBT = getCurrentUser();
        String id = currentUserBT.id;
        return notificationDao.getUnreadNotifications(id);
    }

    public List<ApplicationNotification> markNotificationAsRead(String notificationId) {
        CurrentUserBtRef currentUserBT = getCurrentUser();
        String profileId = currentUserBT.id;
        notificationDao.markNotificationAsRead(notificationId, profileId);
        return getUnreadNotifications();
    }

    public Long getUnreadNotificationCount() {
        CurrentUserBtRef currentUserBT = getCurrentUser();
        String id = currentUserBT.id;
        return notificationDao.getUnreadNotificationCount(id);
    }

    public List<ApplicationNotification> getAllNotifications() {
        CurrentUserBtRef currentUserBT = getCurrentUser();
        String id = currentUserBT.id;
        return notificationDao.getAllNotifications(id);
    }
}
