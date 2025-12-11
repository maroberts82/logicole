package logicole.servers.system.dao;

import logicole.common.datamodels.system.SystemNotification;
import logicole.common.servers.persistence.query.Query;

import javax.enterprise.context.Dependent;
import java.time.LocalDate;
import java.util.Date;
import java.util.List;

@Dependent
public class SystemNotificationDao extends BaseSystemDao<SystemNotification> {

    private static final String COLLECTION_NAME = "SystemNotification";

    public SystemNotificationDao() {
        super(SystemNotification.class, COLLECTION_NAME);
    }

    public List<SystemNotification> findUpdatedByNotifications(String name) {
        Query<SystemNotification> query = getQuery();
        query.field("updateBy").equal(name);
        return query.asList();
    }

    public List<SystemNotification> getActiveSystemNotifications() {

        Date today = new Date();
        Query<SystemNotification> query = getQuery();
        query.field("isActive").equal(true);
        query.field("startDate").lessThan(today);
        query.field("endDate").greaterThanOrEq(today);
        return query.asList();
    }
}
