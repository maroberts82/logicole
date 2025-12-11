package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Task {
    public String taskId;
    public String statement;
    public String text;
}
