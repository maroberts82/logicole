package logicole.common.datamodels.assemblage.postgres;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ProductSourcePrice {
    public String packCd = "";
    public String packPriceAmt = "";
}