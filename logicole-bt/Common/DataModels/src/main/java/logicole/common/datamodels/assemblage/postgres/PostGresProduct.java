package logicole.common.datamodels.assemblage.postgres;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PostGresProduct {

    public String acqAdvCd = "";                     // PostGres -> nsn_product_detail -> acq_adv_cd
    public String itemShortNomenclatureTx = "";      // PostGres -> nsn_product_detail -> item_short_nomenclature_tx
    public String packCd = "";                       // PostGres -> product_source_price -> pack_cd
    public String packPriceAmt = "";                 // PostGres -> product_source_price -> pack_price_amt
}