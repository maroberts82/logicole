package logicole.common.datamodels.communications.dcamstocklist;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "documentHeader",
        "documentContent"
})
@XmlRootElement(name = "XmlInterfaceDocument")
public class StockListDocument {

    @XmlElement(name = "DocumentHeader", required = true)
    public StockListDocument.DocumentHeader documentHeader;
    @XmlElement(name = "DocumentContent", required = true)
    public StockListDocument.DocumentContent documentContent;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "JMLFDC";


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "catalogEntries"
    })
    public static class DocumentContent {

        @XmlElement(name = "CatalogEntries", required = true)
        public StockListDocument.DocumentContent.CatalogEntries catalogEntries;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "catalogEntry"
        })
        public static class CatalogEntries {

            @XmlElement(name = "CatalogEntry")
            public List<StockListDocument.DocumentContent.CatalogEntries.CatalogEntry> catalogEntry;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "productItemNum",
                    "manufacturerNm",
                    "manufacturerCatalogNum",
                    "commodityClassCd",
                    "hazardousMaterielCd",
                    "coldChainMgmtCd",
                    "vendorItemNum",
                    "vendorItemNumType",
                    "controlledInventoryItemCd",
                    "nomenclature",
                    "packCd",
                    "packPriceAmt",
                    "activeBalanceQty",
                    "stockedCd",
                    "maxReleaseQty"
            })
            public static class CatalogEntry {

                @XmlElement(name = "ProductItemNum", required = true)
                public String productItemNum;
                @XmlElement(name = "ManufacturerNm")
                public String manufacturerNm;
                @XmlElement(name = "ManufacturerCatalogNum")
                public String manufacturerCatalogNum;
                @XmlElement(name = "CommodityClassCd")
                public String commodityClassCd;
                @XmlElement(name = "HazardousMaterielCd")
                public String hazardousMaterielCd;
                @XmlElement(name = "ColdChainMgmtCd")
                public String coldChainMgmtCd;
                @XmlElement(name = "VendorItemNum")
                public String vendorItemNum;
                @XmlElement(name = "VendorItemNumType")
                public String vendorItemNumType;
                @XmlElement(name = "ControlledInventoryItemCd")
                public String controlledInventoryItemCd;
                @XmlElement(name = "Nomenclature")
                public String nomenclature;
                @XmlElement(name = "PackCd")
                public String packCd;
                @XmlElement(name = "PackPriceAmt")
                public MonetaryValue packPriceAmt;
                @XmlElement(name = "ActiveBalanceQty")
                public Integer activeBalanceQty;
                @XmlElement(name = "StockedCd")
                public String stockedCd;
                @XmlElement(name = "MaxReleaseQty")
                public Integer maxReleaseQty;
            }
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "contentVersion"
    })
    public static class DocumentHeader {

        @XmlElement(name = "ContentVersion", required = true)
        public StockListDocument.DocumentHeader.ContentVersion contentVersion;
        @XmlAttribute(name = "interfaceVersionNumber")
        public String interfaceVersionNumber = "1.0";


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "value"
        })
        public static class ContentVersion {

            @XmlValue
            public String value;
            @XmlAttribute(name = "interfaceName")
            public String interfaceName = "StockList";
            @XmlAttribute(name = "interfaceVersionNumber")
            public String interfaceVersionNumber = "1.0";

        }
    }
}