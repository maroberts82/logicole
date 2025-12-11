package logicole.common.datamodels.inventory;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PotentialExcessItemStorage {
    public String itemStorageId;
    public Integer onHandQty;
    public Integer potentialExcessQty;
    public Integer reportedExcessQty;
    public String lotNumber;
    @LcJsonFormatDate
    public Date expirationDate;
    @LcJsonFormatDate
    public Date revisedExpirationDate;
    @LcJsonFormatDate
    public Date manufacturedDate;
}
