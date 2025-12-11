package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

import java.util.ArrayList;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Packaging {
    public String id;
    public Integer ipPackSerial;
    public String ipPackCd;
    public Integer ipPackQty;
    public MonetaryValue packPriceAmt;
    public MonetaryValue burdenedPriceAmt;
    public MonetaryValue taxAmt;
    public String ipGtin;
    public String nsn;
    public String priceEffDt;
    public String priceExpDt;
    public Long ecatItemId;
    public Integer maximumOrderQty;
    public Integer minimumOrderQty;
    public Integer multipleOrderQty;

    public Integer productSourcePriceSeqId;
    public String packCubeUomCd;
    public Float packCubeVol;
    public Float packLengthDm;
    public String packLengthUomCd;
    public Float packGrossWeight;
    public String packGrossWeightUomCd;
    public Float packHeightDm;
    public String packHeightUomCd;
    public Float packWidthDm;
    public String packWidthUomCd;

    public List<String> barcodes = new ArrayList<>();
}
