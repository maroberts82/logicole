package logicole.common.datamodels.communications.equipmentexport;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "CatalogRecordType", propOrder = {
        "itemID",
        "longItemDesc",
        "shortItemDesc",
        "uopCd",
        "commodClsSerial",
        "typeItemID",
        "hazardousMaterialInd",
        "hazmatCd",
        "cogCd",
        "ricc",
        "dDaySignificant",
        "ciiCd",
        "demilCd",
        "acqAdvCd",
        "manufCatNum",
        "manufacturerNm",
        "nsn",
        "commodityClsNm",
        "commClassCapitalEquip",
        "deviceCd",
        "equipItemAEC",
        "equipItemMRI",
        "eiLogsControlCd",
        "eiLineItemNum",
        "eiVoltageRate",
        "eiHertzRate",
        "eiPhaseRate",
        "systemTypeCd",
        "eiEqpmtSrc",
        "eiTMDEInd",
        "endItemCd",
        "eqpmtCategoryCd",
        "eqpmtModelNum",
        "sosCd",
        "supplierNm",
        "sosTypeCd",
        "sosTypeDesc",
        "uosCd",
        "uosQty",
        "priceFactor",
        "sosCatTypeItemID",
        "dapaNum",
        "dmTypeCd",
        "intermedPackQty",
        "maxOrderQty",
        "minOrderQty",
        "vendItemNum",
        "supplierID",
        "catalogID",
        "uopPrice",
        "uopQty",
        "uosPrice"
})
public class CatalogRecordType {

    @XmlElement(name = "ItemID", required = true)
    public String itemID;
    @XmlElement(name = "LongItemDesc", required = true)
    public String longItemDesc;
    @XmlElement(name = "ShortItemDesc", required = true)
    public String shortItemDesc;
    @XmlElement(name = "UOPCd", required = true)
    public String uopCd;
    @XmlElement(name = "CommodClsSerial", required = true)
    public Long commodClsSerial;
    @XmlElement(name = "TypeItemID", required = true)
    public String typeItemID;
    @XmlElement(name = "HazardousMaterialInd")
    public String hazardousMaterialInd;
    @XmlElement(name = "HazmatCd")
    public String hazmatCd;
    @XmlElement(name = "COGCd")
    public String cogCd;
    @XmlElement(name = "RICC")
    public String ricc;
    @XmlElement(name = "DDaySignificant", required = true)
    public String dDaySignificant;
    @XmlElement(name = "CIICd")
    public String ciiCd;
    @XmlElement(name = "DemilCd")
    public String demilCd;
    @XmlElement(name = "AcqAdvCd")
    public String acqAdvCd;
    @XmlElement(name = "ManufCatNum")
    public String manufCatNum;
    @XmlElement(name = "ManufacturerNm")
    public String manufacturerNm;
    @XmlElement(name = "NSN")
    public String nsn;
    @XmlElement(name = "CommodityClsNm", required = true)
    public String commodityClsNm;
    @XmlElement(name = "CommClassCapitalEquip", required = true)
    public String commClassCapitalEquip;
    @XmlElement(name = "DeviceCd", required = true)
    public String deviceCd;
    @XmlElement(name = "EquipItemAEC", required = true)
    public String equipItemAEC;
    @XmlElement(name = "EquipItemMRI", required = true)
    public String equipItemMRI;
    @XmlElement(name = "EILogsControlCd")
    public String eiLogsControlCd;
    @XmlElement(name = "EiLineItemNum")
    public String eiLineItemNum;
    @XmlElement(name = "EiVoltageRate")
    public String eiVoltageRate;
    @XmlElement(name = "EiHertzRate")
    public String eiHertzRate;
    @XmlElement(name = "EiPhaseRate")
    public String eiPhaseRate;
    @XmlElement(name = "SystemTypeCd", required = true)
    public String systemTypeCd;
    @XmlElement(name = "EiEqpmtSrc")
    public String eiEqpmtSrc;
    @XmlElement(name = "EiTMDEInd")
    public String eiTMDEInd;
    @XmlElement(name = "EndItemCd")
    public String endItemCd;
    @XmlElement(name = "EqpmtCategoryCd")
    public String eqpmtCategoryCd;
    @XmlElement(name = "EqpmtModelNum")
    public String eqpmtModelNum;
    @XmlElement(name = "SOSCd", required = true)
    public String sosCd;
    @XmlElement(name = "SupplierNm", required = true)
    public String supplierNm;
    @XmlElement(name = "SOSTypeCd", required = true)
    public String sosTypeCd;
    @XmlElement(name = "SOSTypeDesc", required = true)
    public String sosTypeDesc;
    @XmlElement(name = "UOSCd", required = true)
    public String uosCd;
    @XmlElement(name = "UOSQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long uosQty;
    @XmlElement(name = "PriceFactor")
    @XmlSchemaType(name = "unsignedInt")
    public Long priceFactor;
    @XmlElement(name = "SOSCatTypeItemID", required = true)
    public String sosCatTypeItemID;
    @XmlElement(name = "DAPANum")
    public String dapaNum;
    @XmlElement(name = "DMTypeCd")
    public String dmTypeCd;
    @XmlElement(name = "IntermedPackQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long intermedPackQty;
    @XmlElement(name = "MaxOrderQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long maxOrderQty;
    @XmlElement(name = "MinOrderQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long minOrderQty;
    @XmlElement(name = "VendItemNum")
    public String vendItemNum;
    @XmlElement(name = "SupplierID")
    @XmlSchemaType(name = "unsignedInt")
    public Long supplierID;
    @XmlElement(name = "CatalogID")
    @XmlSchemaType(name = "unsignedInt")
    public Long catalogID;
    @XmlElement(name = "UOPPrice", required = true)
    public MonetaryValue uopPrice;
    @XmlElement(name = "UOPQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long uopQty;
    @XmlElement(name = "UOSPrice")
    public MonetaryValue uosPrice;
}
