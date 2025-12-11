package logicole.servers.abi.dao;

import logicole.common.datamodels.abi.UdrTransaction;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.datamodels.abi.PackagingDetail;
import org.apache.ibatis.annotations.*;

import java.util.List;

public interface IMmcMapper {

    @Select("SELECT DISTINCT p.product_seq_id,\n" +
            "       bp.bus_partner_nm,\n" +
            "       p.product_catalog_num,\n" +
            "       p.ndc,\n" +
            "       p.item_short_desc_tx,\n" +
            "       p.item_long_desc_tx,\n" +
            "       p.product_url_tx,\n" +
            "       p.preferred_product_seq_id,\n" +
            "       pa.prod_noun_tx,\n" +
            "       pa.prod_type_tx,\n" +
            "       pa.prod_brand_name_tx,\n" +
            "       pa.prod_composition_tx,\n" +
            "       pa.prod_age_tx,\n" +
            "       pa.prod_gender_tx,\n" +
            "       pa.prod_size_tx,\n" +
            "       pa.prod_primary_lwh_tx,\n" +
            "       pa.prod_second_lwh_tx,\n" +
            "       pa.prod_diameter_tx,\n" +
            "       pa.prod_volume_tx,\n" +
            "       pa.prod_weight_tx,\n" +
            "       pa.prod_location_tx,\n" +
            "       pa.prod_properties_tx,\n" +
            "       pa.prod_sterility_tx,\n" +
            "       pa.prod_latex_free_tx,\n" +
            "       pa.prod_dispose_reuse_tx,\n" +
            "       pa.prod_color_tx,\n" +
            "       pa.prod_flavor_tx,\n" +
            "       pa.prod_fragrance_tx,\n" +
            "       pa.prod_hazardous_tx,\n" +
            "       COALESCE(ppd.generic_sequence_num, npd.generic_sequence_num) genericId,\n" +
            "       CASE ppd.brand_type_cd WHEN 'B' THEN 'Brand' WHEN 'G' THEN 'Generic' WHEN 'N' THEN 'Non-drug' WHEN 'U' THEN 'Unknown' ELSE null END brandGeneric,\n" +
            "       CASE ppd.dea_cd WHEN '2' THEN 'C-II' WHEN '3' THEN 'C-III' WHEN '4' THEN 'C-IV' WHEN '5' THEN 'CI-V' ELSE null END deaCode,\n" +
            "       uc.unspsc_commodity_cd,\n" +
            "       'MMC' catalogSource,\n" +
            "       CASE npd.expiration_type_cd WHEN '1' THEN TRUE WHEN '2' THEN TRUE ELSE FALSE END hasExpirationDate,\n" +
            "       CASE npd.expiration_type_cd WHEN '2' THEN TRUE ELSE FALSE END isExtendableExpirationDate\n" +
            "  FROM master.product p\n" +
            "       INNER JOIN master.business_partner bp ON (p.bus_partner_seq_id = bp.bus_partner_seq_id)\n" +
            "       LEFT OUTER JOIN master.med_product_detail mpd ON (p.product_seq_id = mpd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.unspsc_commodity uc ON (mpd.unspsc_commodity_seq_id = uc.unspsc_commodity_seq_id)\n" +
            "       LEFT OUTER JOIN master.nsn_product_detail npd ON (p.product_seq_id = npd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.pharm_product_detail ppd ON (p.product_seq_id = ppd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.product_attribute pa ON (p.product_seq_id = pa.product_seq_id)\n" +
            " WHERE (bp.bus_partner_nm LIKE #{manufacturerName} OR #{manufacturerName}::text IS NULL) AND\n" +
            "       ((p.product_catalog_num LIKE #{manufacturerCatalogNumber} OR #{manufacturerCatalogNumber}::text IS NULL) OR\n" +
            "       (p.search_prod_catalog_num LIKE #{searchProdCatalogNum} OR #{searchProdCatalogNum}::text IS NULL)) AND\n" +
            "       (p.ndc LIKE #{ndc} OR #{ndc}::text IS NULL)" +
            "       LIMIT 100")
    @Results(id="itemResultMap", value = {
            @Result(property = "mmcProductIdentifiers", column = "product_seq_id", javaType = List.class, many = @Many(select = "getMmcProductIdentifiers")),
            @Result(property = "manufacturer", column = "bus_partner_nm"),
            @Result(property = "manufacturerCatalogNumber", column = "product_catalog_num"),
            @Result(property = "ndc", column = "ndc"),
            @Result(property = "shortItemDescription", column = "item_short_desc_tx"),
            @Result(property = "longItemDescription", column = "item_long_desc_tx"),
            @Result(property = "productUrl", column = "product_url_tx"),
            @Result(property = "mmcPreferredProductIdentifier", column = "preferred_product_seq_id"),
            @Result(property = "productNoun", column = "prod_noun_tx"),
            @Result(property = "productType", column = "prod_type_tx"),
            @Result(property = "brandName", column = "prod_brand_name_tx"),
            @Result(property = "age", column = "prod_age_tx"),
            @Result(property = "gender", column = "prod_gender_tx"),
            @Result(property = "sizeShape", column = "prod_size_tx"),
            @Result(property = "lengthWidthHeight", column = "prod_primary_lwh_tx"),
            @Result(property = "lengthWidthHeight2", column = "prod_second_lwh_tx"),
            @Result(property = "diameter", column = "prod_diameter_tx"),
            @Result(property = "volume", column = "prod_volume_tx"),
            @Result(property = "weight", column = "prod_weight_tx"),
            @Result(property = "sterileNonsterile", column = "prod_sterility_tx"),
            @Result(property = "latexCode", column = "prod_latex_free_tx"),
            @Result(property = "disposableReusable", column = "prod_dispose_reuse_tx"),
            @Result(property = "color", column = "prod_color_tx"),
            @Result(property = "flavor", column = "prod_flavor_tx"),
            @Result(property = "fragrance", column = "prod_fragrance_tx"),
            @Result(property = "hazardCode", column = "prod_hazardous_tx"),
            @Result(property = "genericId", column = "genericId"),
            @Result(property = "brandGeneric", column = "brandGeneric"),
            @Result(property = "deaCode", column = "deaCode"),
            @Result(property = "unspscCommodity", column = "unspsc_commodity_cd"),
            @Result(property = "catalogSource", column = "catalogSource"),
            @Result(property = "hasExpirationDate", column = "hasExpirationDate"),
            @Result(property = "isExtendableExpirationDate", column = "isExtendableExpirationDate"),
            @Result(property = "productComposition", column = "product_seq_id", javaType = List.class, many = @Many(select = "getProductComposition")),
            @Result(property = "locations", column = "product_seq_id", javaType = List.class, many = @Many(select = "getLocations")),
            @Result(property = "productProperties", column = "product_seq_id", javaType = List.class, many = @Many(select = "getProductProperties")),
            @Result(property = "trademarkBrandnames", column = "product_seq_id", javaType = List.class, many = @Many(select = "getTrademarkBrandnames")),
            @Result(property = "packaging", column = "product_seq_id", javaType = List.class, many = @Many(select = "getPackaging"))
    })
    List<Item> findMmcItems(@Param("manufacturerName") String manufacturerName,
                            @Param("manufacturerCatalogNumber") String manufacturerCatalogNumber,
                            @Param("ndc") String ndc,
                            @Param("searchProdCatalogNum") String searchProdCatalogNum);

    @Select("SELECT p.product_seq_id FROM master.product p WHERE p.product_seq_id = #{productSeqId}")
    @Results({@Result(property = "mmcProductIdentifiers", column = "product_seq_id")})
    List<Integer> getMmcProductIdentifiers(Integer productSeqId);

    @Select("SELECT p.composition_attr_tx FROM master.product_composition p WHERE p.product_seq_id = #{productSeqId}")
    @Results({@Result(property = "productComposition", column = "composition_attr_tx")})
    List<String> getProductComposition(Integer productSeqId);

    @Select("SELECT p.use_location_attr_tx FROM master.product_use_location p WHERE p.product_seq_id = #{productSeqId}")
    @Results({@Result(property = "locations", column = "use_location_attr_tx")})
    List<String> getLocations(Integer productSeqId);

    @Select("SELECT p.property_attr_tx FROM master.product_property p WHERE p.product_seq_id = #{productSeqId}")
    @Results({@Result(property = "productProperties", column = "property_attr_tx")})
    List<String> getProductProperties(Integer productSeqId);

    @Select("SELECT p.brand_name_attr_tx FROM master.product_brand_name p WHERE p.product_seq_id = #{productSeqId}")
    @Results({@Result(property = "trademarkBrandnames", column = "brand_name_attr_tx")})
    List<String> getTrademarkBrandnames(Integer productSeqId);

    @Select("SELECT ppi.prod_pack_identifier_val FROM master.product_pack_identifier ppi WHERE ppi.product_pack_seq_id = #{productPackSeqId} AND ppi.prod_item_num_type_cd = 'NSN'")
    @Results({@Result(property = "nsn", column = "prod_pack_identifier_val")})
    List<String> getNsns(Integer productPackSeqId);

    @Select("SELECT ppi.prod_pack_identifier_val FROM master.product_pack_identifier ppi WHERE ppi.product_pack_seq_id = #{productPackSeqId} AND ppi.prod_item_num_type_cd = 'NDC'")
    @Results({@Result(property = "otherPackageIdentifiers", column = "prod_pack_identifier_val")})
    List<String> getOtherPackageIdentifiers(Integer productPackSeqId);

    @Select("SELECT ppi.prod_pack_identifier_val barcode\n" +
            "  FROM master.product_pack_identifier ppi\n" +
            " WHERE ppi.prod_item_num_type_cd = 'GTIN' AND\n" +
            "       ppi.product_pack_seq_id = #{productPackSeqId}\n" +
            " UNION ALL\n" +
            "SELECT CASE SUBSTRING(ppi.prod_pack_identifier_val, 1, 1) WHEN '0' THEN SUBSTRING(ppi.prod_pack_identifier_val, 2) ELSE '' END barcode\n" +
            "  FROM master.product_pack_identifier ppi\n" +
            " WHERE ppi.prod_item_num_type_cd = 'GTIN' AND\n" +
            "       SUBSTRING(ppi.prod_pack_identifier_val, 1, 1) = '0' AND\n" +
            "       ppi.product_pack_seq_id = #{productPackSeqId}\n" +
            " UNION ALL\n" +
            "SELECT CASE SUBSTRING(ppi.prod_pack_identifier_val, 1, 2) WHEN '00' THEN SUBSTRING(ppi.prod_pack_identifier_val, 3) ELSE '' END barcode\n" +
            "  FROM master.product_pack_identifier ppi\n" +
            " WHERE ppi.prod_item_num_type_cd = 'GTIN' AND\n" +
            "       SUBSTRING(ppi.prod_pack_identifier_val, 1, 2) = '00' AND\n" +
            "       ppi.product_pack_seq_id = #{productPackSeqId}\n" +
            " UNION ALL\n" +
            "SELECT ppi.prod_pack_identifier_val barcode\n" +
            "  FROM master.product_pack_identifier ppi\n" +
            " WHERE ppi.prod_item_num_type_cd = 'HIBCC' AND\n" +
            "       ppi.product_pack_seq_id = #{productPackSeqId}\n" +
            " UNION ALL\n" +
            "SELECT ppi.prod_pack_identifier_val barcode\n" +
            "  FROM master.product_pack_identifier ppi\n" +
            " WHERE ppi.prod_item_num_type_cd = 'ICCBBA' AND\n" +
            "       ppi.product_pack_seq_id = #{productPackSeqId}")
    @Results({@Result(property = "barcodes", column = "barcode")})
    List<String> getBarcodes(Integer productPackSeqId);

    @Select("SELECT p.pack_cd, \n" +
            "       p.pack_qty, \n" +
            "       p.pack_inner_qty, \n" +
            "       uom.uom_desc_tx, \n" +
            "       p.pack_short_desc_tx, \n" +
            "       p.pack_inner_qty,\n" +
            "       p.pack_gross_weight_num,\n" +
            "       p.pack_gross_weight_uom_cd,\n" +
            "       p.pack_height_dm,\n" +
            "       p.pack_height_uom_cd,\n" +
            "       p.pack_length_dm,\n" +
            "       p.pack_length_uom_cd,\n" +
            "       p.pack_width_dm,\n" +
            "       p.pack_width_uom_cd,\n" +
            "       p.product_pack_seq_id,\n" +
            "       ppi.prod_item_num_type_cd,\n" +
            "       CASE ppi.prod_item_num_type_cd WHEN 'GTIN' THEN ppi.prod_pack_identifier_val ELSE null END gtin,\n" +
            "       CASE WHEN ppi.prod_item_num_type_cd IN ('GTIN', 'HIBCC', 'ICCBBA', 'NDC') THEN ppi.prod_pack_identifier_val ELSE null END enterprisePackageIdentifier\n" +
            "  FROM master.product_packaging p\n" +
            "       INNER JOIN master.unit_of_measure uom ON (p.pack_cd = uom.ansi_uom_cd)\n" +
            "       LEFT OUTER JOIN master.product_pack_identifier ppi ON (p.product_pack_seq_id = ppi.product_pack_seq_id)\n" +
            " WHERE p.product_seq_id = #{productSeqId}")
    @Results({
            @Result(property = "packageUnit", column = "pack_cd"),
            @Result(property = "packageQuantity", column = "pack_qty"),
            @Result(property = "innerPackMultiple", column = "pack_inner_qty"),
            @Result(property = "packageUnitText", column = "uom_desc_tx"),
            @Result(property = "packageUnitDescription", column = "pack_short_desc_tx"),
            @Result(property = "packGrossWeight", column = "pack_gross_weight_num"),
            @Result(property = "packGrossWeightUomCd", column = "pack_gross_weight_uom_cd"),
            @Result(property = "packHeightDm", column = "pack_height_dm"),
            @Result(property = "packHeightUomCd", column = "pack_height_uom_cd"),
            @Result(property = "packLengthDm", column = "pack_length_dm"),
            @Result(property = "packLengthUomCd", column = "pack_length_uom_cd"),
            @Result(property = "packWidthDm", column = "pack_width_dm"),
            @Result(property = "packWidthUomCd", column = "pack_width_uom_cd"),
            @Result(property = "gudidIdentifierType", column = "prod_item_num_type_cd"),
            @Result(property = "gtin", column = "gtin"),
            @Result(property = "enterprisePackageIdentifier", column = "enterprisePackageIdentifier"),
            @Result(property = "nsn", column = "product_pack_seq_id", javaType = List.class, many = @Many(select = "getNsns")),
            @Result(property = "otherPackageIdentifiers", column = "product_pack_seq_id", javaType = List.class, many = @Many(select = "getOtherPackageIdentifiers")),
            @Result(property = "barcodes", column = "product_pack_seq_id", javaType = List.class, many = @Many(select = "getBarcodes"))
    })
    List<PackagingDetail> getPackaging(Integer productSeqId);

    @Select("SELECT DISTINCT p.product_seq_id,\n" +
            "       bp.bus_partner_nm,\n" +
            "       p.product_catalog_num,\n" +
            "       p.ndc,\n" +
            "       p.item_short_desc_tx,\n" +
            "       p.item_long_desc_tx,\n" +
            "       p.product_url_tx,\n" +
            "       p.preferred_product_seq_id,\n" +
            "       pa.prod_noun_tx,\n" +
            "       pa.prod_type_tx,\n" +
            "       pa.prod_brand_name_tx,\n" +
            "       pa.prod_composition_tx,\n" +
            "       pa.prod_age_tx,\n" +
            "       pa.prod_gender_tx,\n" +
            "       pa.prod_size_tx,\n" +
            "       pa.prod_primary_lwh_tx,\n" +
            "       pa.prod_second_lwh_tx,\n" +
            "       pa.prod_diameter_tx,\n" +
            "       pa.prod_volume_tx,\n" +
            "       pa.prod_weight_tx,\n" +
            "       pa.prod_location_tx,\n" +
            "       pa.prod_properties_tx,\n" +
            "       pa.prod_sterility_tx,\n" +
            "       pa.prod_latex_free_tx,\n" +
            "       pa.prod_dispose_reuse_tx,\n" +
            "       pa.prod_color_tx,\n" +
            "       pa.prod_flavor_tx,\n" +
            "       pa.prod_fragrance_tx,\n" +
            "       pa.prod_hazardous_tx,\n" +
            "       COALESCE(ppd.generic_sequence_num, npd.generic_sequence_num) genericId,\n" +
            "       CASE ppd.brand_type_cd WHEN 'B' THEN 'Brand' WHEN 'G' THEN 'Generic' WHEN 'N' THEN 'Non-drug' WHEN 'U' THEN 'Unknown' ELSE null END brandGeneric,\n" +
            "       CASE ppd.dea_cd WHEN '2' THEN 'C-II' WHEN '3' THEN 'C-III' WHEN '4' THEN 'C-IV' WHEN '5' THEN 'CI-V' ELSE null END deaCode,\n" +
            "       uc.unspsc_commodity_cd,\n" +
            "       'MMC' catalogSource,\n" +
            "       CASE npd.expiration_type_cd WHEN '1' THEN TRUE WHEN '2' THEN TRUE ELSE FALSE END hasExpirationDate,\n" +
            "       CASE npd.expiration_type_cd WHEN '2' THEN TRUE ELSE FALSE END isExtendableExpirationDate\n" +
            "  FROM master.product p\n" +
            "       INNER JOIN master.business_partner bp ON (p.bus_partner_seq_id = bp.bus_partner_seq_id)\n" +
            "       LEFT OUTER JOIN master.med_product_detail mpd ON (p.product_seq_id = mpd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.unspsc_commodity uc ON (mpd.unspsc_commodity_seq_id = uc.unspsc_commodity_seq_id)\n" +
            "       LEFT OUTER JOIN master.nsn_product_detail npd ON (p.product_seq_id = npd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.pharm_product_detail ppd ON (p.product_seq_id = ppd.product_seq_id)\n" +
            "       LEFT OUTER JOIN master.product_attribute pa ON (p.product_seq_id = pa.product_seq_id)\n" +
            " WHERE (p.product_seq_id = #{mmcProductIdentifier} OR #{mmcProductIdentifier}::text IS NULL) AND\n" +
            "       (p.ndc = #{ndc} OR #{ndc}::text IS NULL)" +
            " LIMIT 1")
    @Results(id="itemMap", value = {
            @Result(property = "mmcProductIdentifiers", column = "product_seq_id", javaType = List.class, many = @Many(select = "getMmcProductIdentifiers")),
            @Result(property = "manufacturer", column = "bus_partner_nm"),
            @Result(property = "manufacturerCatalogNumber", column = "product_catalog_num"),
            @Result(property = "ndc", column = "ndc"),
            @Result(property = "shortItemDescription", column = "item_short_desc_tx"),
            @Result(property = "longItemDescription", column = "item_long_desc_tx"),
            @Result(property = "productUrl", column = "product_url_tx"),
            @Result(property = "mmcPreferredProductIdentifier", column = "preferred_product_seq_id"),
            @Result(property = "productNoun", column = "prod_noun_tx"),
            @Result(property = "productType", column = "prod_type_tx"),
            @Result(property = "brandName", column = "prod_brand_name_tx"),
            @Result(property = "age", column = "prod_age_tx"),
            @Result(property = "gender", column = "prod_gender_tx"),
            @Result(property = "sizeShape", column = "prod_size_tx"),
            @Result(property = "lengthWidthHeight", column = "prod_primary_lwh_tx"),
            @Result(property = "lengthWidthHeight2", column = "prod_second_lwh_tx"),
            @Result(property = "diameter", column = "prod_diameter_tx"),
            @Result(property = "volume", column = "prod_volume_tx"),
            @Result(property = "weight", column = "prod_weight_tx"),
            @Result(property = "sterileNonsterile", column = "prod_sterility_tx"),
            @Result(property = "latexCode", column = "prod_latex_free_tx"),
            @Result(property = "disposableReusable", column = "prod_dispose_reuse_tx"),
            @Result(property = "color", column = "prod_color_tx"),
            @Result(property = "flavor", column = "prod_flavor_tx"),
            @Result(property = "fragrance", column = "prod_fragrance_tx"),
            @Result(property = "hazardCode", column = "prod_hazardous_tx"),
            @Result(property = "genericId", column = "genericId"),
            @Result(property = "brandGeneric", column = "brandGeneric"),
            @Result(property = "deaCode", column = "deaCode"),
            @Result(property = "unspscCommodity", column = "unspsc_commodity_cd"),
            @Result(property = "catalogSource", column = "catalogSource"),
            @Result(property = "hasExpirationDate", column = "hasExpirationDate"),
            @Result(property = "isExtendableExpirationDate", column = "isExtendableExpirationDate"),
            @Result(property = "productComposition", column = "product_seq_id", javaType = List.class, many = @Many(select = "getProductComposition")),
            @Result(property = "locations", column = "product_seq_id", javaType = List.class, many = @Many(select = "getLocations")),
            @Result(property = "productProperties", column = "product_seq_id", javaType = List.class, many = @Many(select = "getProductProperties")),
            @Result(property = "trademarkBrandnames", column = "product_seq_id", javaType = List.class, many = @Many(select = "getTrademarkBrandnames")),
            @Result(property = "packaging", column = "product_seq_id", javaType = List.class, many = @Many(select = "getPackaging"))
    })
    Item getMmcItem(@Param("mmcProductIdentifier") Integer mmcProductIdentifier,
                    @Param("ndc") String ndc);

    @Select("SELECT t.transaction_tx FROM master.udr_transaction t WHERE t.transaction_num > #{lastUdrTransaction} AND \n" +
            "t.transaction_tx->>'tableName' is not null \n" +
//            "t.transaction_tx->>'transactionType' <> 'DELETE' \n" +
            "ORDER BY t.transaction_num LIMIT 100")
    @Results({@Result(property = "transactionTx", column = "transaction_tx")})
    List<String> getUdrTransactions(Integer lastUdrTransaction);

    @Select("SELECT b.bus_partner_nm FROM master.business_partner t WHERE b.bus_partner_seq_id = #{busPartnerSeqId} LIMIT 1")
    @Results({@Result(property = "busPartnerNm", column = "bus_partner_nm")})
    String getBusPartnerNm(Integer busPartnerSeqId);

}
