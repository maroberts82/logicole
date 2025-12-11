package logicole.servers.system.dao;


import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.servers.persistence.query.Query;
import logicole.common.servers.persistence.query.Sort;
import logicole.common.servers.persistence.query.UpdateOperations;
import org.bson.types.ObjectId;

import javax.enterprise.context.Dependent;
import java.util.Date;
import java.util.List;

@Dependent
public class ApplicationNotificationDao extends BaseSystemDao<ApplicationNotification> {

    private static final String COLLECTION_NAME = "ApplicationNotification";
    private static final String PROFILES_PROFILEID = "profiles.profileId";
    private static final String PROFILES_ISREAD = "profiles.isRead";

    public ApplicationNotificationDao() {
        super(ApplicationNotification.class, COLLECTION_NAME);
    }

    public List<ApplicationNotification> getUnreadNotifications(String id) {
        Query<ApplicationNotification> query = getQuery();
        query.field(PROFILES_PROFILEID).equal(id);
        query.or(
                query.criteria(PROFILES_ISREAD).doesNotExist(),
                query.criteria(PROFILES_ISREAD).equal(false)
        );
        query.order(Sort.ascending("priority"), Sort.ascending("startDate"));

        return query.asList();
    }

    private Query<ApplicationNotification> getQueryForActive(String id) {
        Date now = new Date();
        Query<ApplicationNotification> query = getQuery();
        query.field("profiles.profileId").equal(id);
        query.field("isActive").equal(true);
        query.field("startDate").lessThanOrEqual(now);
        query.or(
                query.criteria("endDate").doesNotExist(),
                query.criteria("endDate").greaterThanOrEq(now));
        return query;
    }

    public void markNotificationAsRead(String notificationId, String profileId) {
        Query<ApplicationNotification> query = getQuery();
        query.field("_id").equal(new ObjectId(notificationId));
        query.field("profiles.profileId").equal(profileId);

        UpdateOperations<ApplicationNotification> ops = getDatabaseOperation();
        ops.set("profiles.$.isRead", true);

        this.update(query, ops);
    }

    public Long getUnreadNotificationCount(String profileId) {
        Query<ApplicationNotification> query = getQuery();
        query.field("profiles.profileId").equal(profileId);
        query.or(
                query.criteria("profiles.isRead").doesNotExist(),
                query.criteria("profiles.isRead").equal(false)
        );

        return this.count(query.getFilter());
    }

    public List<ApplicationNotification> getAllNotifications(String id) {
        Query<ApplicationNotification> query = getQueryForActive(id);

        return query.asList();
    }
}
