package logicole.common.datamodels.assemblage.postgres;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class NsnProductDetail {
    public int productSeqId;
    public String itemShortNomenclatureTx = "";
    public String acqAdvCd = "";
    public String nsn = "";
    public String unitPackCd = "";
    public String sosCd = "";
    public String ndc = "";
    public String shelfLifeDescTx = "";
    public String commodityDescTx = "";
}