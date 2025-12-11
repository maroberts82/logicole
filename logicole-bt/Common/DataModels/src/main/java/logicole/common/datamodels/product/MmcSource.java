package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MmcSource {
    public Integer productSourceSeqId;
    public String sosCd;
    public Double packPriceAmt;
    public String dodUomCd;
    public String packQtyDescTx;
    public String primeVendorNm;
    public String gtin;
    public String pvon;
    public String pricingAgreementTypeCd;
    public String orderProductNum;
    public String nsn;
}
