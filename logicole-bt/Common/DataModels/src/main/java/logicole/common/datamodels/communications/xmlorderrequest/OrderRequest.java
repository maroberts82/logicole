package logicole.common.datamodels.communications.xmlorderrequest;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "daascRoute",
        "payload"
})
@XmlRootElement(name = "DaascEnvelope")
public class OrderRequest {

    @XmlAttribute(name = "RemoveEnvelope")
    public boolean removeEnvelope = false;
    @XmlElement(name = "DaascRoute", required = true)
    public OrderRequest.DaascRoute daascRoute;
    @XmlElement(name = "Payload", required = true)
    public OrderRequest.Payload payload;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "JMLFDC";


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "sender",
            "senderType",
            "receiver",
            "receiverType",
            "applicationSender",
            "applicationReceiver",
            "document"
    })
    public static class DaascRoute {

        @XmlElement(name = "Sender")
        public String sender;
        @XmlElement(name = "SenderType")
        public String senderType;
        @XmlElement(name = "Receiver", required = true)
        public String receiver;
        @XmlElement(name = "ReceiverType")
        public String receiverType;
        @XmlElement(name = "ApplicationSender")
        public String applicationSender;
        @XmlElement(name = "ApplicationReceiver", required = true)
        public String applicationReceiver;
        @XmlElement(name = "Document", required = true)
        public String document;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "xmlInterfaceDocument"
    })
    public static class Payload {

        @XmlElement(name = "XmlInterfaceDocument", required = true)
        public OrderRequest.Payload.XmlInterfaceDocument xmlInterfaceDocument;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "documentHeader",
                "documentContent"
        })
        public static class XmlInterfaceDocument {

            @XmlElement(name = "DocumentHeader", required = true)
            public OrderRequest.Payload.XmlInterfaceDocument.DocumentHeader documentHeader;
            @XmlElement(name = "DocumentContent", required = true)
            public OrderRequest.Payload.XmlInterfaceDocument.DocumentContent documentContent;
            @XmlAttribute(name = "xmlns")
            public String xmlns = "JMLFDC";


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "milstripRecords"
            })
            public static class DocumentContent {

                @XmlElement(name = "MilstripRecords", required = true)
                public OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords milstripRecords;


                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "", propOrder = {
                        "milstripRecord"
                })
                public static class MilstripRecords {

                    @XmlElement(name = "MilstripRecord", required = true)
                    public List<OrderRequest.Payload.XmlInterfaceDocument.DocumentContent.MilstripRecords.MilstripRecord> milstripRecord;


                    @XmlAccessorType(XmlAccessType.FIELD)
                    @XmlType(name = "", propOrder = {
                            "acquisitionCost",
                            "acquisitionDt",
                            "adviceCd",
                            "callNum",
                            "catalogNum",
                            "commodityClass",
                            "commonModel",
                            "conditionCd",
                            "contractNum",
                            "controlledItemInd",
                            "demandCd",
                            "demilitarizationCd",
                            "deviceCd",
                            "deviceTx",
                            "dic",
                            "dimensions",
                            "distributionCd",
                            "dlaRejectCd",
                            "documentNum",
                            "equipmentControlNum",
                            "equipmentStatus",
                            "estimatedShipDt",
                            "expectedCreditAmt",
                            "expectedReplyDt",
                            "expenseCenter",
                            "expirationDt",
                            "federalSupplyClass",
                            "foaDocumentNum",
                            "fundCd",
                            "lastHolderRIC",
                            "longDescription",
                            "longNomenclature",
                            "maintenanceAssessment",
                            "manufactureDt",
                            "manufacturerNm",
                            "manufacturerPartNum",
                            "materielCategoryStructCd",
                            "mediaStatusCd",
                            "nameplateModel",
                            "ndc",
                            "nsn",
                            "packageInfo",
                            "packCd",
                            "packPriceAmt",
                            "phase",
                            "portOfEmbarkation",
                            "priorityCd",
                            "productItemNum",
                            "productItemNumTypeCd",
                            "projectCd",
                            "quantity",
                            "receiptDt",
                            "receivingDepotRIC",
                            "releaseDt",
                            "requestor",
                            "requiredDeliveryDt",
                            "requisitionerDocumentNum",
                            "ric",
                            "shipmentHoldCd",
                            "shipmentModeCd",
                            "shortDescription",
                            "signalCd",
                            "size",
                            "sourceOfSupplyRIC",
                            "statusCd",
                            "statusDt",
                            "suffixCd",
                            "supplierNm",
                            "supplementalAddress",
                            "supplyCategory",
                            "tcn",
                            "transactionDt",
                            "upn",
                            "vendorItemNum",
                            "vendorNm",
                            "voltage",
                            "lineNum"
                    })
                    public static class MilstripRecord {

                        @XmlElement(name = "AcquisitionCost")
                        public MonetaryValue acquisitionCost;
                        @XmlElement(name = "AcquisitionDt")
                        @XmlSchemaType(name = "dateTime")
                        public String acquisitionDt;
                        @XmlElement(name = "AdviceCd")
                        public String adviceCd;
                        @XmlElement(name = "CallNum")
                        public String callNum;
                        @XmlElement(name = "CatalogNum")
                        public String catalogNum;
                        @XmlElement(name = "CommodityClass")
                        public String commodityClass;
                        @XmlElement(name = "CommonModel")
                        public String commonModel;
                        @XmlElement(name = "ConditionCd")
                        public String conditionCd;
                        @XmlElement(name = "ContractNum")
                        public String contractNum;
                        @XmlElement(name = "ControlledItemInd")
                        public Boolean controlledItemInd;
                        @XmlElement(name = "DemandCd")
                        public String demandCd;
                        @XmlElement(name = "DemilitarizationCd")
                        public String demilitarizationCd;
                        @XmlElement(name = "DeviceCd")
                        public String deviceCd;
                        @XmlElement(name = "DeviceTx")
                        public String deviceTx;
                        @XmlElement(name = "DIC", required = true)
                        public String dic;
                        @XmlElement(name = "Dimensions")
                        public String dimensions;
                        @XmlElement(name = "DistributionCd")
                        public String distributionCd;
                        @XmlElement(name = "DLARejectCd")
                        public String dlaRejectCd;
                        @XmlElement(name = "DocumentNum", required = true)
                        public String documentNum;
                        @XmlElement(name = "EquipmentControlNum")
                        public String equipmentControlNum;
                        @XmlElement(name = "EquipmentStatus")
                        public String equipmentStatus;
                        @XmlElement(name = "EstimatedShipDt")
                        @XmlSchemaType(name = "dateTime")
                        public String estimatedShipDt;
                        @XmlElement(name = "ExpectedCreditAmt")
                        public MonetaryValue expectedCreditAmt;
                        @XmlElement(name = "ExpectedReplyDt")
                        @XmlSchemaType(name = "dateTime")
                        public String expectedReplyDt;
                        @XmlElement(name = "ExpenseCenter")
                        public String expenseCenter;
                        @XmlElement(name = "ExpirationDt")
                        @XmlSchemaType(name = "dateTime")
                        public String expirationDt;
                        @XmlElement(name = "FederalSupplyClass")
                        public String federalSupplyClass;
                        @XmlElement(name = "FOADocumentNum")
                        public String foaDocumentNum;
                        @XmlElement(name = "FundCd")
                        public String fundCd;
                        @XmlElement(name = "LastHolderRIC")
                        public String lastHolderRIC;
                        @XmlElement(name = "LongDescription")
                        public String longDescription;
                        @XmlElement(name = "LongNomenclature")
                        public String longNomenclature;
                        @XmlElement(name = "MaintenanceAssessment")
                        public String maintenanceAssessment;
                        @XmlElement(name = "ManufactureDt")
                        @XmlSchemaType(name = "dateTime")
                        public String manufactureDt;
                        @XmlElement(name = "ManufacturerNm")
                        public String manufacturerNm;
                        @XmlElement(name = "ManufacturerPartNum")
                        public String manufacturerPartNum;
                        @XmlElement(name = "MaterielCategoryStructCd")
                        public String materielCategoryStructCd;
                        @XmlElement(name = "MediaStatusCd")
                        public String mediaStatusCd;
                        @XmlElement(name = "NameplateModel")
                        public String nameplateModel;
                        @XmlElement(name = "NDC")
                        public String ndc;
                        @XmlElement(name = "NSN")
                        public String nsn;
                        @XmlElement(name = "PackageInfo")
                        public String packageInfo;
                        @XmlElement(name = "PackCd")
                        public String packCd;
                        @XmlElement(name = "PackPriceAmt")
                        public MonetaryValue packPriceAmt;
                        @XmlElement(name = "Phase")
                        public String phase;
                        @XmlElement(name = "PortOfEmbarkation")
                        public String portOfEmbarkation;
                        @XmlElement(name = "PriorityCd")
                        public String priorityCd;
                        @XmlElement(name = "ProductItemNum")
                        public String productItemNum;
                        @XmlElement(name = "ProductItemNumTypeCd")
                        public String productItemNumTypeCd;
                        @XmlElement(name = "ProjectCd")
                        public String projectCd;
                        @XmlElement(name = "Quantity")
                        public Integer quantity;
                        @XmlElement(name = "ReceiptDt")
                        @XmlSchemaType(name = "dateTime")
                        public String receiptDt;
                        @XmlElement(name = "ReceivingDepotRIC")
                        public String receivingDepotRIC;
                        @XmlElement(name = "ReleaseDt")
                        @XmlSchemaType(name = "dateTime")
                        public String releaseDt;
                        @XmlElement(name = "Requestor")
                        public String requestor;
                        @XmlElement(name = "RequiredDeliveryDt")
                        @XmlSchemaType(name = "dateTime")
                        public String requiredDeliveryDt;
                        @XmlElement(name = "RequisitionerDocumentNum")
                        public String requisitionerDocumentNum;
                        @XmlElement(name = "RIC")
                        public String ric;
                        @XmlElement(name = "ShipmentHoldCd")
                        public String shipmentHoldCd;
                        @XmlElement(name = "ShipmentModeCd")
                        public String shipmentModeCd;
                        @XmlElement(name = "ShortDescription")
                        public String shortDescription;
                        @XmlElement(name = "SignalCd")
                        public String signalCd;
                        @XmlElement(name = "Size")
                        public String size;
                        @XmlElement(name = "SourceOfSupplyRIC")
                        public String sourceOfSupplyRIC;
                        @XmlElement(name = "StatusCd")
                        public String statusCd;
                        @XmlElement(name = "StatusDt")
                        @XmlSchemaType(name = "dateTime")
                        public String statusDt;
                        @XmlElement(name = "SuffixCd")
                        public String suffixCd;
                        @XmlElement(name = "SupplierNm")
                        public String supplierNm;
                        @XmlElement(name = "SupplementalAddress")
                        public String supplementalAddress;
                        @XmlElement(name = "SupplyCategory")
                        public String supplyCategory;
                        @XmlElement(name = "TCN")
                        public String tcn;
                        @XmlElement(name = "TransactionDt")
                        @XmlSchemaType(name = "dateTime")
                        public String transactionDt;
                        @XmlElement(name = "UPN")
                        public String upn;
                        @XmlElement(name = "VendorItemNum")
                        public String vendorItemNum;
                        @XmlElement(name = "VendorNm")
                        public String vendorNm;
                        @XmlElement(name = "Voltage")
                        public String voltage;
                        @XmlElement(name = "LineNum")
                        public String lineNum;
                    }
                }
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "contentVersion"
            })
            public static class DocumentHeader {

                @XmlElement(name = "ContentVersion", required = true)
                public OrderRequest.Payload.XmlInterfaceDocument.DocumentHeader.ContentVersion contentVersion;
                @XmlAttribute(name = "interfaceVersionNumber")
                public String interfaceVersionNumber = "1.0";


                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "")
                public static class ContentVersion {

                    @XmlAttribute(name = "interfaceName")
                    public String interfaceName = "MILSTRIP";
                    @XmlAttribute(name = "interfaceVersionNumber")
                    public String interfaceVersionNumber = "1.0";
                }

            }

        }

    }
}