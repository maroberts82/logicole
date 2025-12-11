package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Contract {
    public String contractorName;
    public String contractNumber;
    public String contractType;
    public String phoneNumber;
    public boolean oneTime;
}
