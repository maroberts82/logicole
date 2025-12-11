package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class CleaningRequirementContact {
    public String firstName;
    public String lastName;
    public String phone;
    public String email;
}
