package logicole.servers.assemblage.dao;

import logicole.common.datamodels.assemblage.postgres.NsnProductDetail;
import logicole.common.datamodels.assemblage.postgres.ProductSourcePrice;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface IMasterAssemblageMapper {

    // PostGres -> product_source_price -> pack_cd
    // PostGres -> product_source_price -> pack_price_amt

    @Select("SELECT pack_cd, pack_price_amt FROM master.product_source_price WHERE product_source_seq_id = #{productSourceSeqId}")
    @Results({
        @Result(property = "packCd", column = "pack_cd"),
        @Result(property = "packPriceAmt", column = "pack_price_amt"),
    })
    ProductSourcePrice queryProductSourcePrice(@Param("productSourceSeqId") int productSourceSeqId);



    // PostGres -> nsn_product_detail -> acq_adv_cd
    // PostGres -> nsn_product_detail -> item_short_nomenclature_tx
    // PostGres -> nsn_product_detail -> product_seq_id

    @Select("SELECT item_short_nomenclature_tx, acq_adv_cd, product_seq_id FROM master.nsn_product_detail WHERE nsn = #{nsn}")
    @Results({
        @Result(property = "acqAdvCd", column = "acq_adv_cd"),
        @Result(property = "itemShortNomenclatureTx", column = "item_short_nomenclature_tx"),
        @Result(property = "productSeqId", column = "product_seq_id")
    })
    NsnProductDetail queryNsnProductDetail(@Param("nsn") String nsn);

    @Select(" SELECT DISTINCT npd.nsn , npd.item_short_nomenclature_tx, ps.unit_pack_cd, ps.sos_cd,\n" +
            "               case when p.commodity_cd = 'P' then p.ndc \n" +
            "                        else p.product_catalog_num \n " +
            "                         end as product_catalog_num_ndc, \n " +
            "                           sl.shelf_life_desc_tx, npd.acq_adv_cd , c.commodity_desc_tx\n" +
            "              FROM master.nsn_product_detail npd\n" +
            "              inner join master.product_source ps ON (ps.product_seq_id = npd.product_seq_id)\n" +
            "              inner join master.product p on (p.product_seq_id = npd.product_seq_id)\n" +
            "              inner join master.shelf_life sl on (sl.shelf_life_cd = npd.shelf_life_cd)\n" +
            "              inner join master.commodity c on (c.commodity_cd = p.commodity_cd)\n" +
            "              where npd.nsn like #{nsn} \n" +
            "              or npd.item_short_nomenclature_tx like #{nsn} \n" +
            "              or p.ndc like #{nsn} \n" +
            "              or p.product_catalog_num like #{nsn}")
    @Results(id="itemResults", value =  { @Result(property = "nsn", column = "nsn"),
            @Result(property = "itemShortNomenclatureTx", column = "item_short_nomenclature_tx"),
            @Result(property = "unitPackCd", column = "unit_pack_cd"),
            @Result(property = "sosCd", column = "sos_cd"),
            @Result(property = "ndc", column = "product_catalog_num_ndc"),
            @Result(property = "shelfLifeDescTx", column = "shelf_life_desc_tx"),
            @Result(property = "acqAdvCd", column = "acq_adv_cd"),
            @Result(property = "commodityDescTx", column = "commodity_desc_tx"),
    })
    List<NsnProductDetail> findAuthoritativeAssemblageItem(@Param("nsn") String nsn);


    @Select("SELECT t.transaction_tx FROM master.udr_transaction t WHERE t.transaction_num > #{lastUdrTransaction} AND \n" +
            "t.transaction_tx->>'tableName' is not null AND (t.transaction_tx ->>'tableName' = 'ASSEMBLAGE_MASTER' OR t.transaction_tx ->>'tableName' = 'ASSEMBLAGE_MASTER_ITEM') \n" +
            "ORDER BY t.transaction_num ")
    @Results({@Result(property = "udrTransactionTx", column = "transaction_tx")})
    List<String> getUdrTransactionsForMasterAssemblageAndItems(Integer lastUdrTransaction);

}
