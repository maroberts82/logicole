package logicole.common.datamodels.system;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SystemNotification extends PersistedEntity {
    public String displayType;
    public String name;
    public String content;
    public Date startDate;
    public Date endDate;
    public String updateBy;
    public Date updateDate;
    public Boolean isActive;
}
