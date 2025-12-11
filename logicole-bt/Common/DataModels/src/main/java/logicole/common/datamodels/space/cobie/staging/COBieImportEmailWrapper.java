package logicole.common.datamodels.space.cobie.staging;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.notification.ENotificationType;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class COBieImportEmailWrapper {
    public ENotificationType notificationType;
    public String uploadedByUserName;
    public String uploadedByUserEmail;
    public Date uploadedDateTime;
    public String uploadedFileName;
}
