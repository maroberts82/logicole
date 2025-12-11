package logicole.common.datamodels.assemblage;

import java.util.Date;

public class ChangeLog {
    public String id;
    public String changedBy;
    public String fieldChanged;
    public String oldValue;
    public String newValue;
    public Date dateTime;
}
