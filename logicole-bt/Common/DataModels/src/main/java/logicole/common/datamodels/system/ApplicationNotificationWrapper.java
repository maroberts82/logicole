package logicole.common.datamodels.system;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.notification.ApplicationNotification;
import logicole.common.datamodels.notification.EmailMessage;
import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.user.UserProfile;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class ApplicationNotificationWrapper {
    public UserProfile submitterProfile;
    public ENotificationType notificationType;
    public List<UserProfile> usersToNotify = new ArrayList<>();
    public int errorCount;
    public Date opStartTime;
    public Map<String,String> messageData = new HashMap<>();
    public List<String> emailAddresses = new ArrayList<>();
    public List<String> applicationNotificationIds = new ArrayList<>();
    public EmailMessage emailMessage;
    public ApplicationNotification notification;

}
