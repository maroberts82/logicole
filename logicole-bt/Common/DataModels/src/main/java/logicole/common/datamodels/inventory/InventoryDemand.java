package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class InventoryDemand {
    @LcJsonFormatDate
    public Date demandDate;
    public String demandDateStr;
    public Integer demandQty;
}
