package logicole.common.datamodels.organization;

import com.fasterxml.jackson.annotation.JsonProperty;

public enum ECustomerType {
        @JsonProperty("Buyer")
        Buyer,
        @JsonProperty("Inventory")
        Inventory,
        @JsonProperty("Seller")
        Seller
}
