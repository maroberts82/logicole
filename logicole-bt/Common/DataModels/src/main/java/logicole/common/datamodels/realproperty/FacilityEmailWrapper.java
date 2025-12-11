package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

import logicole.common.datamodels.notification.ENotificationType;
import logicole.common.datamodels.user.UserProfile;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class FacilityEmailWrapper {
    public ENotificationType notificationType;
    public UserProfile operator;
    public String message;
    public boolean operationResult;
    public Date opStartTime;
    public String site;
    public List<String> emails = new ArrayList<>();
}
