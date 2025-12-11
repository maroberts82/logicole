package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.notification.ENotificationType;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InstallationEmailWrapper {
    public ENotificationType notificationType;
    public Installation installation;
    public String name;
    public List<String> emails = new ArrayList<>();
}
