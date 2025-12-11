package logicole.common.datamodels.space.cobie.staging;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class COBieErrorMessageIdList {
    public String processErrorMessage;
    public List<String> idList = new ArrayList<>();
}
