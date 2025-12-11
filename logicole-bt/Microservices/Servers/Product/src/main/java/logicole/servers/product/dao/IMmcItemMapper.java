package logicole.servers.product.dao;

import logicole.common.datamodels.product.MmcItem;
import logicole.common.datamodels.product.MmcSource;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface IMmcItemMapper {

    @Select("SELECT 'connected to ' || inet_server_addr() || '/' || inet_server_port() || '/' || current_catalog AS status")
    String testConnectivity();

    @Select("SELECT DISTINCT p.product_seq_id,\n" +
            "       bp.bus_partner_nm,\n" +
            "       p.product_catalog_num,\n" +
            "       p.ndc,\n" +
            "       p.item_short_desc_tx,\n" +
            "       p.item_long_desc_tx,\n" +
            "       p.latex_free_product_ind,\n" +
            "       p.commodity_cd,\n" +
            "       p.cold_chain_mgmt_ind,\n" +
            "       p.hazardous_material_ind,\n" +
            "       bp.bus_partner_phone_num,\n" +
            "       bp.cage_cd,\n" +
            "       p.preferred_product_seq_id,\n" +
            "       ppd.generic_sequence_num,\n" +
            "       npd.sl_product_cd\n" +
            "  FROM master.product p\n" +
            "       INNER JOIN master.business_partner bp ON (p.bus_partner_seq_id = bp.bus_partner_seq_id)\n" +
            "       LEFT OUTER JOIN master.product_source ps ON (p.product_seq_id = ps.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.pricing_agreement pa ON (ps.pricing_agreement_seq_id = pa.pricing_agreement_seq_id)\n" +
            "       LEFT OUTER JOIN master.product_source_price psp ON (ps.product_source_seq_id = psp.product_source_seq_id)\n" +
            "       LEFT OUTER JOIN master.nsn_product_detail npd ON (p.product_seq_id = npd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.pharm_product_detail ppd ON (p.product_seq_id = ppd.product_seq_id)\n" +
            " WHERE (bp.bus_partner_nm LIKE #{manufacturerName} OR #{manufacturerName}::text IS NULL) AND\n" +
            "       (p.product_catalog_num LIKE #{manufacturerCatalogNumber} OR #{manufacturerCatalogNumber}::text IS NULL) AND\n" +
            "       (p.ndc LIKE #{ndc} OR #{ndc}::text IS NULL) AND\n" +
            "       ((p.product_catalog_num LIKE #{itemNumber} OR p.ndc LIKE #{itemNumber} OR ps.order_product_num LIKE #{itemNumber} OR psp.nsn LIKE #{itemNumber} OR #{itemNumber}::text IS NULL)) AND\n" +
            "       ((to_tsvector('english', p.item_long_desc_tx) @@ to_tsquery('english', #{itemDescription}) OR #{itemDescription}::text IS NULL) OR\n" +
            "        (to_tsvector('english', p.item_short_desc_tx) @@ to_tsquery('english', #{itemDescription}) OR #{itemDescription}::text IS NULL)) AND\n" +
            "       (ps.pvon LIKE #{pvon} OR #{pvon}::text IS NULL) AND\n" +
            "       (ppd.generic_sequence_num LIKE #{genericSequenceNum} OR #{genericSequenceNum}::text IS NULL) AND\n" +
            "       (npd.sl_product_cd LIKE #{slProductCd} OR #{slProductCd}::text IS NULL) AND\n" +
            "       (psp.ecat_item_id = #{ecatItemId}::bigint OR #{ecatItemId}::bigint IS NULL)" +
            "       LIMIT 100")
    @Results({
            @Result(property = "productSeqId", column = "product_seq_id"),
            @Result(property = "busPartnerNm", column = "bus_partner_nm"),
            @Result(property = "productCatalogNum", column = "product_catalog_num"),
            @Result(property = "ndc", column = "ndc"),
            @Result(property = "itemShortDescTx", column = "item_short_desc_tx"),
            @Result(property = "itemLongDescTx", column = "item_long_desc_tx"),
            @Result(property = "latexFreeProductInd", column = "latex_free_product_ind"),
            @Result(property = "commodityCd", column = "commodity_cd"),
            @Result(property = "coldChainMgmtInd", column = "cold_chain_mgmt_ind"),
            @Result(property = "hazardousMaterialInd", column = "hazardous_material_ind"),
            @Result(property = "manufacturerPhone", column = "bus_partner_phone_num"),
            @Result(property = "cageCd", column = "cage_cd"),
            @Result(property = "preferredProductSeqId", column = "preferred_product_seq_id"),
            @Result(property = "genericSequenceNum", column = "generic_sequence_num"),
            @Result(property = "slProductCd", column = "sl_product_cd"),
            @Result(property = "sources", javaType = List.class,
                    column = "product_seq_id",
                    many = @Many(select = "getMmcSources"))
    })
    List<MmcItem> getMmcItems(@Param("customerId") String customerId, @Param("manufacturerName") String manufacturerName, @Param("manufacturerCatalogNumber") String manufacturerCatalogNumber, @Param("itemNumber") String itemNumber, @Param("ndc") String ndc, @Param("itemDescription") String itemDescription, @Param("pvon") String pvon, @Param("ecatItemId") Integer ecatItemId, @Param("genericSequenceNum") String genericSequenceNum, @Param("slProductCd") String slProductCd);

    @Select("SELECT DISTINCT ps.product_source_seq_id,\n" +
            "       ps.sos_cd,\n" +
            "       psp.pack_price_amt,\n" +
            "       uom.dod_uom_cd,\n" +
            "       psp.pack_qty_desc_tx,\n" +
            "       pv.prime_vendor_nm,\n" +
            "       psp.gtin,\n" +
            "       ps.pvon,\n" +
            "       pa.pricing_agreement_type_cd,\n" +
            "       ps.order_product_num,\n" +
            "       psp.nsn\n" +
            "  FROM master.product_source ps \n" +
            "       INNER JOIN master.product_source_price psp ON (ps.product_source_seq_id = psp.product_source_seq_id)\n" +
            "       INNER JOIN master.pricing_agreement pa ON (ps.pricing_agreement_seq_id = pa.pricing_agreement_seq_id)\n" +
            "       LEFT OUTER JOIN master.prime_vendor pv ON (ps.prime_vendor_cd = pv.prime_vendor_cd)\n" +
            "       LEFT OUTER JOIN master.unit_of_measure uom ON (psp.pack_cd = uom.ansi_uom_cd)\n" +
            " WHERE ps.product_seq_id = #{productSeqId} AND\n" +
            "       CURRENT_DATE BETWEEN pa.pricing_agreement_eff_dt AND pa.pricing_agreement_exp_dt"
    )
    @Results({
            @Result(property = "productSourceSeqId", column = "product_source_seq_id"),
            @Result(property = "sosCd", column = "sos_cd"),
            @Result(property = "packPriceAmt", column = "pack_price_amt"),
            @Result(property = "dodUomCd", column = "dod_uom_cd"),
            @Result(property = "packQtyDescTx", column = "pack_qty_desc_tx"),
            @Result(property = "primeVendorNm", column = "prime_vendor_nm"),
            @Result(property = "gtin", column = "gtin"),
            @Result(property = "pvon", column = "pvon"),
            @Result(property = "pricingAgreementTypeCd", column = "pricing_agreement_type_cd"),
            @Result(property = "orderProductNum", column = "order_product_num"),
            @Result(property = "nsn", column = "nsn")
    })
    List<MmcSource> getMmcSources(Integer productSeqId, String customerId, String pvon, Integer ecatItemId);

    @Select("SELECT p.product_seq_id,\n" +
            "       bp.bus_partner_nm,\n" +
            "       p.product_catalog_num,\n" +
            "       p.ndc,\n" +
            "       p.item_short_desc_tx,\n" +
            "       p.item_long_desc_tx,\n" +
            "       p.latex_free_product_ind,\n" +
            "       p.commodity_cd,\n" +
            "       p.cold_chain_mgmt_ind,\n" +
            "       p.hazardous_material_ind,\n" +
            "       bp.bus_partner_phone_num,\n" +
            "       bp.cage_cd,\n" +
            "       p.preferred_product_seq_id,\n" +
            "       ppd.generic_sequence_num,\n" +
            "       npd.sl_product_cd\n" +
            "  FROM master.product p\n" +
            "       INNER JOIN master.business_partner bp ON (p.bus_partner_seq_id = bp.bus_partner_seq_id)\n" +
            "       INNER JOIN master.product_source ps ON (p.product_seq_id = ps.product_seq_id)\n" +
            "       INNER JOIN master.pricing_agreement pa ON (ps.pricing_agreement_seq_id = pa.pricing_agreement_seq_id)\n" +
            "       INNER JOIN master.pricing_agreement_type pat ON (pa.pricing_agreement_type_cd = pat.pricing_agreement_type_cd)\n" +
            "       INNER JOIN master.product_source_price psp ON (ps.product_source_seq_id = psp.product_source_seq_id AND ps.unit_pack_cd = psp.pack_cd)\n" +
            "       INNER JOIN master.unit_of_measure uom ON (psp.pack_cd = uom.ansi_uom_cd)\n" +
            "       LEFT OUTER JOIN master.nsn_product_detail npd ON (p.product_seq_id = npd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.pharm_product_detail ppd ON (p.product_seq_id = ppd.product_seq_id)\n" +
            " WHERE CURRENT_DATE BETWEEN pa.pricing_agreement_eff_dt AND pa.pricing_agreement_exp_dt AND\n" +
            "       p.product_seq_id = #{productSeqId}\n" +
            "       ORDER BY pat.source_precedence_num, pat.second_precedence_num\n" +
            "       LIMIT 1;\n")
    @Results({
            @Result(property = "productSeqId", column = "product_seq_id"),
            @Result(property = "busPartnerNm", column = "bus_partner_nm"),
            @Result(property = "productCatalogNum", column = "product_catalog_num"),
            @Result(property = "ndc", column = "ndc"),
            @Result(property = "itemShortDescTx", column = "item_short_desc_tx"),
            @Result(property = "itemLongDescTx", column = "item_long_desc_tx"),
            @Result(property = "latexFreeProductInd", column = "latex_free_product_ind"),
            @Result(property = "commodityCd", column = "commodity_cd"),
            @Result(property = "coldChainMgmtInd", column = "cold_chain_mgmt_ind"),
            @Result(property = "hazardousMaterialInd", column = "hazardous_material_ind"),
            @Result(property = "manufacturerPhone", column = "bus_partner_phone_num"),
            @Result(property = "cageCd", column = "cage_cd"),
            @Result(property = "preferredProductSeqId", column = "preferred_product_seq_id"),
            @Result(property = "genericSequenceNum", column = "generic_sequence_num"),
            @Result(property = "slProductCd", column = "sl_product_cd"),
            @Result(property = "sources", javaType = List.class,
                    column = "product_seq_id",
                    many = @Many(select = "getMmcSources"))
    })
    MmcItem getMmcItem(@Param("customerId") String customerId, @Param("productSeqId") Integer productSeqId);

    @Select("SELECT count(*) AS total FROM (SELECT DISTINCT p.product_seq_id\n" +
            "  FROM master.product p\n" +
            "       INNER JOIN master.business_partner bp ON (p.bus_partner_seq_id = bp.bus_partner_seq_id)\n" +
            "       LEFT OUTER JOIN master.product_item_number pin ON (p.product_seq_id = pin.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.product_source ps ON (p.product_seq_id = ps.product_seq_id)\n" +
            " WHERE (bp.bus_partner_nm LIKE #{manufacturerName} OR #{manufacturerName}::text IS NULL) AND\n" +
            "       (p.product_catalog_num LIKE #{manufacturerCatalogNumber} OR #{manufacturerCatalogNumber}::text IS NULL) AND\n" +
            "       (p.ndc LIKE #{ndc} OR #{ndc}::text IS NULL) AND\n" +
            "       (pin.product_item_num LIKE #{itemNumber} OR #{itemNumber}::text IS NULL) AND\n" +
            "       ((to_tsvector('english', p.item_long_desc_tx) @@ to_tsquery('english', #{itemDescription}) OR #{itemDescription}::text IS NULL) OR\n" +
            "        (to_tsvector('english', p.item_short_desc_tx) @@ to_tsquery('english', #{itemDescription}) OR #{itemDescription}::text IS NULL)) AND\n" +
            "       (ps.pvon LIKE #{pvon} OR #{pvon}::text IS NULL)) AS products")
    @Results({
            @Result(property = "total", column = "total")
    })
    Integer getCount(@Param("customerId") String customerId, @Param("manufacturerName") String manufacturerName, @Param("manufacturerCatalogNumber") String manufacturerCatalogNumber, @Param("itemNumber") String itemNumber, @Param("ndc") String ndc, @Param("itemDescription") String itemDescription, @Param("pvon") String pvon, @Param("ecatItemId") Integer ecatItemId, @Param("genericSequenceNum") String genericSequenceNum, @Param("slProductCd") String slProductCd);
}
