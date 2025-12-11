package logicole.common.datamodels.equipment.workflow.process;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;
import java.util.List;

public class RequestCompletionOptions {
    public List<String> completionOptions = new ArrayList<>();
    public String message;
    @JsonIgnore
    public Integer higherApprovalLevel;
    @JsonIgnore
    public boolean optionsSet;
}
