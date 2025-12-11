package logicole.common.datamodels.notification;

public class NotificationProfile {
    public String profileId;
    public boolean isRead = false;

    public NotificationProfile() {}
    public NotificationProfile(String id) {
        this.profileId = id;
    }
}
