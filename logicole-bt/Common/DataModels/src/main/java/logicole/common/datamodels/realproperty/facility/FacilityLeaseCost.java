package logicole.common.datamodels.realproperty.facility;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

@JsonIgnoreProperties(ignoreUnknown = true)
public class FacilityLeaseCost {
    public String leaseYear;                // Fiscal Year.
    public MonetaryValue rentCost;         // Rent
    public MonetaryValue feeCost;          // Fees
    public MonetaryValue improveCosts;      //Tennant Improvements.
}
