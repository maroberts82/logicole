package logicole.common.datamodels.notification;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ApplicationNotification extends PersistedEntity {
    public String displayType;
    public String priority;
    public String subSystem;
    public String name;
    public String content;
    public Date startDate = new Date();
    public Date endDate;
    public String updateBy;
    public Date updateDate;
    public Boolean isActive = true;
    public List<NotificationProfile> profiles = new ArrayList<>();
}
