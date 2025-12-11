package logicole.common.datamodels.maintenance.activity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class LaborRate {
    public String id;
    public boolean isShop;
    public boolean isEmployeeType;
    public MonetaryValue shopRate;
    public MonetaryValue militaryRate;
    public MonetaryValue civilianRate;
    public MonetaryValue contractorRate;
    public MonetaryValue localNationalRate;
}
