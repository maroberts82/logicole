package logicole.common.datamodels.user;

import logicole.common.datamodels.notification.EmailMessage;

import java.util.ArrayList;
import java.util.List;

public class UserProfileWrapper {
    public UserProfile profile;
    public List<EmailMessage> messages = new ArrayList<>();
}
