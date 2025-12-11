package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.List;

public class MmcItem extends PersistedEntity {
    public Integer productSeqId;
    public String busPartnerNm;
    public String productCatalogNum;
    public String ndc;
    public String itemShortDescTx;
    public String itemLongDescTx;
    public String latexFreeProductInd;
    public String commodityCd;
    public String coldChainMgmtInd;
    public String hazardousMaterialInd;
    public String manufacturerPhone;
    public String cageCd;
    public Integer preferredProductSeqId;
    public String genericSequenceNum;
    public String slProductCd;
    public List<MmcSource> sources = new ArrayList<>();

    @JsonIgnore
    public String id;
    @JsonIgnore
    public String _metadata;
}
