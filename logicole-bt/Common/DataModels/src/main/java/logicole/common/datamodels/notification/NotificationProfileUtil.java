package logicole.common.datamodels.notification;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class NotificationProfileUtil {

    public List<NotificationProfile> buildProfiles(List<String> userIds) {
        List<NotificationProfile> list = new ArrayList<>();
        for (String id: userIds) {
            list.add(buildProfile(id));
        }
        return list;
    }

    public NotificationProfile buildProfile(String id) {
        NotificationProfile pro = new NotificationProfile();
        pro.profileId = id;
        pro.isRead = false;
        return pro;
    }
}
