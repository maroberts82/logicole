package logicole.common.datamodels.communications.maximo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaximoWorkPerformed {
    public MonetaryValue actEqCost;
    public MonetaryValue actLabCost;
    public MonetaryValue actMatCost;
    public String eorCode;
    public Float hoursSpent;
    public String leadcraft;
    public String performedService;
    public Date performedServiceDate;
    public String rpieIndexNum;
}
