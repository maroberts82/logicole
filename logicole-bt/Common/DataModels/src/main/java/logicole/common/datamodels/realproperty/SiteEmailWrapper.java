package logicole.common.datamodels.realproperty;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.notification.ENotificationType;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SiteEmailWrapper {
    public ENotificationType notificationType;
    public Site site;
    public String name;
    public List<String> emails = new ArrayList<>();
}
