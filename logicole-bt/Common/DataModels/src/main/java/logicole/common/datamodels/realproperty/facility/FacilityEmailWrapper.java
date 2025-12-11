package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.notification.ENotificationType;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityEmailWrapper {
    public ENotificationType notificationType;
    public Facility facility;
    public String name;
    public List<String> emails = new ArrayList<>();
}
