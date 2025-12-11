package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "legacyOrNewCode",
        "version",
        "contact",
        "addItem",
        "updateItem",
        "nonUIIByDocument",
        "nonUIIByContract"
})
@XmlRootElement(name = "UidDocument")
public class UidDocument {

    @XmlElement(name = "LegacyOrNewCode", required = true)
    public LegacyOrNewCode legacyOrNewCode;
    @XmlElement(name = "Version", required = true)
    public String version;
    @XmlElement(name = "Contact", required = true)
    public ContactType contact;
    @XmlElement(name = "AddItem")
    public AddItem addItem;
    @XmlElement(name = "UpdateItem")
    public List<UpdateItem> updateItem;
    @XmlElement(name = "NonUIIByDocument")
    public List<UidDocument.NonUIIByDocument> nonUIIByDocument;
    @XmlElement(name = "NonUIIByContract")
    public List<UidDocument.NonUIIByContract> nonUIIByContract;

    @XmlType(name = "LegacyOrNewCode")
    @XmlEnum
    public enum LegacyOrNewCode {
        @XmlEnumValue("LEGACY")
        LEGACY("LEGACY"),
        @XmlEnumValue("NEW")
        NEW("NEW");
        private final String value;

        LegacyOrNewCode(String v) {
            value = v;
        }

        public String value() {
            return value;
        }

        public static LegacyOrNewCode fromValue(String v) {
            for (LegacyOrNewCode c : LegacyOrNewCode.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "gfpContractNumber",
            "contractNumberType",
            "gfpContractOrderNumber",
            "cage",
            "dodaac",
            "duns",
            "nonUIIByContractDetails"
    })
    public static class NonUIIByContract {

        @XmlElement(name = "GFPContractNumber", required = true)
        public String gfpContractNumber;
        @XmlElement(name = "ContractNumberType", required = true)
        @XmlSchemaType(name = "string")
        public ContractType contractNumberType;
        @XmlElement(name = "GFPContractOrderNumber")
        public String gfpContractOrderNumber;
        @XmlElement(name = "CAGE")
        public String cage;
        @XmlElement(name = "DODAAC")
        public String dodaac;
        @XmlElement(name = "DUNS")
        public Integer duns;
        @XmlElement(name = "NonUIIByContractDetails", required = true)
        public List<UidDocument.NonUIIByContract.NonUIIByContractDetails> nonUIIByContractDetails;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "documentIdentifiers",
                "itemCharacteristics",
                "nonUIIDetails"
        })
        public static class NonUIIByContractDetails {

            @XmlElement(name = "DocumentIdentifiers")
            public UidDocument.NonUIIByContract.NonUIIByContractDetails.DocumentIdentifiers documentIdentifiers;
            @XmlElement(name = "ItemCharacteristics", required = true)
            public UidDocument.NonUIIByContract.NonUIIByContractDetails.ItemCharacteristics itemCharacteristics;
            @XmlElement(name = "NonUIIDetails", required = true)
            public List<UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails> nonUIIDetails;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "contractAttachmentNumber",
                    "documentNumber",
                    "purchaseCardAccountNumber",
                    "shipmentNumber",
                    "transferDocumentNumber",
                    "otherDocumentIdentifiers"
            })
            public static class DocumentIdentifiers {

                @XmlElement(name = "ContractAttachmentNumber")
                public Integer contractAttachmentNumber;
                @XmlElement(name = "DocumentNumber")
                public String documentNumber;
                @XmlElement(name = "PurchaseCardAccountNumber")
                public String purchaseCardAccountNumber;
                @XmlElement(name = "ShipmentNumber")
                public String shipmentNumber;
                @XmlElement(name = "TransferDocumentNumber")
                public String transferDocumentNumber;
                @XmlElement(name = "OtherDocumentIdentifiers")
                public List<OtherDocumentIdentifiersType> otherDocumentIdentifiers;
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "nonUIIIdentifier",
                    "attachmentItemNumber",
                    "description",
                    "manufacturerCAGE",
                    "markingInstructions",
                    "modelNumber",
                    "nationalStockNumber",
                    "nomenclature",
                    "partNumber",
                    "partOrIdentifyingNumber",
                    "typeDesignation",
                    "uniqueItemIdentifier",
                    "unitAcquisitionCost",
                    "useAsIs",
                    "otherItemCharacteristics"
            })
            public static class ItemCharacteristics {

                @XmlElement(name = "NonUIIIdentifier", required = true)
                public UidDocument.NonUIIByContract.NonUIIByContractDetails.ItemCharacteristics.NonUIIIdentifier nonUIIIdentifier;
                @XmlElement(name = "AttachmentItemNumber")
                public Integer attachmentItemNumber;
                @XmlElement(name = "Description", required = true)
                public String description;
                @XmlElement(name = "ManufacturerCAGE")
                public String manufacturerCAGE;
                @XmlElement(name = "MarkingInstructions")
                public String markingInstructions;
                @XmlElement(name = "ModelNumber")
                public String modelNumber;
                @XmlElement(name = "NationalStockNumber")
                public String nationalStockNumber;
                @XmlElement(name = "Nomenclature")
                public String nomenclature;
                @XmlElement(name = "PartNumber")
                public String partNumber;
                @XmlElement(name = "PartOrIdentifyingNumber")
                public String partOrIdentifyingNumber;
                @XmlElement(name = "TypeDesignation")
                public String typeDesignation;
                @XmlElement(name = "UniqueItemIdentifier")
                public String uniqueItemIdentifier;
                @XmlElement(name = "UnitAcquisitionCost")
                public Float unitAcquisitionCost;
                @XmlElement(name = "UseAsIs")
                @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                public YesOrNoType useAsIs;
                @XmlElement(name = "OtherItemCharacteristics")
                public List<OtherItemCharacteristicsType> otherItemCharacteristics;


                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "", propOrder = {
                        "serializedSerialNumber",
                        "nonSerializedNationalStockNumber",
                        "nonSerializedNonNSNManufacturerCAGE",
                        "nonSerializedNonNSNUnitAcquisitionCost"
                })
                public static class NonUIIIdentifier {

                    @XmlElement(name = "SerializedSerialNumber")
                    public String serializedSerialNumber;
                    @XmlElement(name = "NonSerializedNationalStockNumber")
                    public String nonSerializedNationalStockNumber;
                    @XmlElement(name = "NonSerializedNonNSNManufacturerCAGE")
                    public String nonSerializedNonNSNManufacturerCAGE;
                    @XmlElement(name = "NonSerializedNonNSNUnitAcquisitionCost")
                    public Float nonSerializedNonNSNUnitAcquisitionCost;

                    public String getSerializedSerialNumber() {
                        return serializedSerialNumber;
                    }

                    public void setSerializedSerialNumber(String value) {
                        this.serializedSerialNumber = value;
                    }

                    public String getNonSerializedNationalStockNumber() {
                        return nonSerializedNationalStockNumber;
                    }

                    public void setNonSerializedNationalStockNumber(String value) {
                        this.nonSerializedNationalStockNumber = value;
                    }

                    public String getNonSerializedNonNSNManufacturerCAGE() {
                        return nonSerializedNonNSNManufacturerCAGE;
                    }

                    public void setNonSerializedNonNSNManufacturerCAGE(String value) {
                        this.nonSerializedNonNSNManufacturerCAGE = value;
                    }

                    public Float getNonSerializedNonNSNUnitAcquisitionCost() {
                        return nonSerializedNonNSNUnitAcquisitionCost;
                    }

                    public void setNonSerializedNonNSNUnitAcquisitionCost(Float value) {
                        this.nonSerializedNonNSNUnitAcquisitionCost = value;
                    }
                }
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "nonUIIAmounts",
                    "condition",
                    "sentOrReceivedDetails"
            })
            public static class NonUIIDetails {

                @XmlElement(name = "NonUIIAmounts", required = true)
                public NonUIIAmountsType nonUIIAmounts;
                @XmlElement(name = "Condition")
                public List<ConditionType> condition;
                @XmlElement(name = "SentOrReceivedDetails")
                public List<UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails.SentOrReceivedDetails> sentOrReceivedDetails;


                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "", propOrder = {
                        "quantityMoved",
                        "shippingDetails"
                })
                public static class SentOrReceivedDetails {

                    @XmlElement(name = "QuantityMoved")
                    public float quantityMoved;
                    @XmlElement(name = "ShippingDetails", required = true)
                    public List<UidDocument.NonUIIByContract.NonUIIByContractDetails.NonUIIDetails.SentOrReceivedDetails.ShippingDetails> shippingDetails;


                    @XmlAccessorType(XmlAccessType.FIELD)
                    @XmlType(name = "", propOrder = {
                            "shippedOrReceived",
                            "governmentOrContractor",
                            "shippedOrReceivedDate"
                    })
                    public static class ShippingDetails {

                        @XmlElement(name = "ShippedOrReceived", required = true)
                        @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                        public ShippedOrReceived shippedOrReceived;
                        @XmlElement(name = "GovernmentOrContractor", required = true)
                        @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                        public GovernmentOrContractor governmentOrContractor;
                        @XmlElement(name = "ShippedOrReceivedDate", required = true)
                        public EffectiveDateType shippedOrReceivedDate;


                        @XmlType(name = "ShippedOrReceived")
                        @XmlEnum
                        public enum ShippedOrReceived {
                            @XmlEnumValue("RECEIVED")
                            RECEIVED("RECEIVED"),
                            @XmlEnumValue("SHIPPED")
                            SHIPPED("SHIPPED");
                            private final String value;

                            ShippedOrReceived(String v) {
                                value = v;
                            }

                            public String value() {
                                return value;
                            }

                            public static ShippedOrReceived fromValue(String v) {
                                for (ShippedOrReceived c : ShippedOrReceived.values()) {
                                    if (c.value.equals(v)) {
                                        return c;
                                    }
                                }
                                throw new IllegalArgumentException(v);
                            }
                        }


                        @XmlType(name = "GovernmentOrContractor")
                        @XmlEnum
                        public enum GovernmentOrContractor {
                            @XmlEnumValue("CONTRACTOR")
                            CONTRACTOR("CONTRACTOR"),
                            @XmlEnumValue("GOVERNMENT")
                            GOVERNMENT("GOVERNMENT");
                            private final String value;

                            GovernmentOrContractor(String v) {
                                value = v;
                            }

                            public String value() {
                                return value;
                            }

                            public static GovernmentOrContractor fromValue(String v) {
                                for (GovernmentOrContractor c : GovernmentOrContractor.values()) {
                                    if (c.value.equals(v)) {
                                        return c;
                                    }
                                }
                                throw new IllegalArgumentException(v);
                            }
                        }
                    }
                }
            }
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "documentIdentifiers",
            "documentDates",
            "nonUIIByDocumentDetails"
    })
    public static class NonUIIByDocument {

        @XmlElement(name = "DocumentIdentifiers", required = true)
        public UidDocument.NonUIIByDocument.DocumentIdentifiers documentIdentifiers;
        @XmlElement(name = "DocumentDates")
        public List<UidDocument.NonUIIByDocument.DocumentDates> documentDates;
        @XmlElement(name = "NonUIIByDocumentDetails", required = true)
        public List<UidDocument.NonUIIByDocument.NonUIIByDocumentDetails> nonUIIByDocumentDetails;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "documentDateDescription",
                "documentDate"
        })
        public static class DocumentDates {

            @XmlElement(name = "DocumentDateDescription", required = true)
            @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
            public DocumentDateDescription documentDateDescription;
            @XmlElement(name = "DocumentDate", required = true)
            public EffectiveDateType documentDate;


            public enum DocumentDateDescription {
                @XmlEnumValue("ACCEPTANCE DATE")
                ACCEPTANCE_DATE("ACCEPTANCE DATE"),
                @XmlEnumValue("BACKORDER RELEASE DATE")
                BACKORDER_RELEASE_DATE("BACKORDER RELEASE DATE"),
                @XmlEnumValue("DELIVERED ON")
                DELIVERED_ON("DELIVERED ON"),
                @XmlEnumValue("ESTIMATED DELIVERY DATE")
                ESTIMATED_DELIVERY_DATE("ESTIMATED DELIVERY DATE"),
                @XmlEnumValue("ESTIMATED SHIPMENT DATE")
                ESTIMATED_SHIPMENT_DATE("ESTIMATED SHIPMENT DATE"),
                @XmlEnumValue("INSPECTION DATE")
                INSPECTION_DATE("INSPECTION DATE"),
                @XmlEnumValue("MAP EDITION DATE")
                MAP_EDITION_DATE("MAP EDITION DATE"),
                @XmlEnumValue("MAP EFFECTIVE DATE")
                MAP_EFFECTIVE_DATE("MAP EFFECTIVE DATE"),
                @XmlEnumValue("OFFERED FOR DELIVERY")
                OFFERED_FOR_DELIVERY("OFFERED FOR DELIVERY"),
                @XmlEnumValue("ORDERED DATE")
                ORDERED_DATE("ORDERED DATE"),
                @XmlEnumValue("POSTED TO PROPERTY RECORD")
                POSTED_TO_PROPERTY_RECORD("POSTED TO PROPERTY RECORD"),
                @XmlEnumValue("RECEIVED DATE")
                RECEIVED_DATE("RECEIVED DATE"),
                @XmlEnumValue("SHIPPED DATE")
                SHIPPED_DATE("SHIPPED DATE"),
                @XmlEnumValue("TRANSACTION PREPARED")
                TRANSACTION_PREPARED("TRANSACTION PREPARED");
                private final String value;

                DocumentDateDescription(String v) {
                    value = v;
                }

                public String value() {
                    return value;
                }

                public static DocumentDateDescription fromValue(String v) {
                    for (DocumentDateDescription c : DocumentDateDescription.values()) {
                        if (c.value.equals(v)) {
                            return c;
                        }
                    }
                    throw new IllegalArgumentException(v);
                }
            }
        }


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "gfpContractNumber",
                "gfpContractNumberType",
                "gfpContractOrderNumber",
                "contractAttachmentNumber",
                "documentNumber",
                "documentTransmissionDate",
                "documentTransmissionTime",
                "purchaseCardAccountNumber",
                "shipmentNumber",
                "transferDocumentNumber",
                "otherDocumentIdentifiers"
        })
        public static class DocumentIdentifiers {

            @XmlElement(name = "GFPContractNumber")
            public String gfpContractNumber;
            @XmlElement(name = "GFPContractNumberType")
            public ContractType gfpContractNumberType;
            @XmlElement(name = "GFPContractOrderNumber")
            public String gfpContractOrderNumber;
            @XmlElement(name = "ContractAttachmentNumber")
            public Integer contractAttachmentNumber;
            @XmlElement(name = "DocumentNumber")
            public String documentNumber;
            @XmlElement(name = "DocumentTransmissionDate")
            @XmlSchemaType(name = "date")
            public String documentTransmissionDate;
            @XmlElement(name = "DocumentTransmissionTime")
            @XmlSchemaType(name = "time")
            public String documentTransmissionTime;
            @XmlElement(name = "PurchaseCardAccountNumber")
            public String purchaseCardAccountNumber;
            @XmlElement(name = "ShipmentNumber")
            public String shipmentNumber;
            @XmlElement(name = "TransferDocumentNumber")
            public String transferDocumentNumber;
            @XmlElement(name = "OtherDocumentIdentifiers")
            public List<OtherDocumentIdentifiersType> otherDocumentIdentifiers;
        }


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "addresses",
                "custody",
                "itemCharacteristics",
                "nonUIIDetails"
        })
        public static class NonUIIByDocumentDetails {

            @XmlElement(name = "Addresses")
            public List<UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.Addresses> addresses;
            @XmlElement(name = "Custody")
            public List<CustodyType> custody;
            @XmlElement(name = "ItemCharacteristics")
            public UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.ItemCharacteristics itemCharacteristics;
            @XmlElement(name = "NonUIIDetails", required = true)
            public List<UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.NonUIIDetails> nonUIIDetails;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "addressDescription",
                    "cage",
                    "doDAAC",
                    "duns",
                    "dunsPlusFour",
                    "gainingEntity",
                    "losingEntity",
                    "mapac",
                    "routingIdentifierCode",
                    "uniformResourceLocator",
                    "wawf"
            })
            public static class Addresses {

                @XmlElement(name = "AddressDescription", required = true)
                @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                public AddressDescription addressDescription;
                @XmlElement(name = "CAGE")
                public String cage;
                @XmlElement(name = "DoDAAC")
                public String doDAAC;
                @XmlElement(name = "DUNS")
                public String duns;
                @XmlElement(name = "DUNSPlusFour")
                public String dunsPlusFour;
                @XmlElement(name = "GainingEntity")
                @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                public TrueOnlyType gainingEntity;
                @XmlElement(name = "LosingEntity")
                @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                public TrueOnlyType losingEntity;
                @XmlElement(name = "MAPAC")
                public String mapac;
                @XmlElement(name = "RoutingIdentifierCode")
                public String routingIdentifierCode;
                @XmlElement(name = "UniformResourceLocator")
                public String uniformResourceLocator;
                @XmlElement(name = "WAWF")
                @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                public TrueOnlyType wawf;


                public enum AddressDescription {
                    @XmlEnumValue("ACCEPTANCE LOCATION")
                    ACCEPTANCE_LOCATION("ACCEPTANCE LOCATION"),
                    @XmlEnumValue("ACCOUNTABLE PARTY")
                    ACCOUNTABLE_PARTY("ACCOUNTABLE PARTY"),
                    @XmlEnumValue("ASSEMBLY/MAINTENANCE ORGANIZATION")
                    ASSEMBLY_MAINTENANCE_ORGANIZATION("ASSEMBLY/MAINTENANCE ORGANIZATION"),
                    @XmlEnumValue("AUTOMATED DATA PROCESSING POINT")
                    AUTOMATED_DATA_PROCESSING_POINT("AUTOMATED DATA PROCESSING POINT"),
                    @XmlEnumValue("COMPONENT UNIT REGISTRY")
                    COMPONENT_UNIT_REGISTRY("COMPONENT UNIT REGISTRY"),
                    @XmlEnumValue("CONTRACT ADMINISTRATIVE OFFICE")
                    CONTRACT_ADMINISTRATIVE_OFFICE("CONTRACT ADMINISTRATIVE OFFICE"),
                    @XmlEnumValue("CONTRACT ISSUING OFFICE")
                    CONTRACT_ISSUING_OFFICE("CONTRACT ISSUING OFFICE"),
                    @XmlEnumValue("CONTRACTING OFFICER REPRESENTATIVE")
                    CONTRACTING_OFFICER_REPRESENTATIVE("CONTRACTING OFFICER REPRESENTATIVE"),
                    @XmlEnumValue("CONTRACTOR")
                    CONTRACTOR("CONTRACTOR"),
                    @XmlEnumValue("GOVERNMENT PROJECT MANAGER")
                    GOVERNMENT_PROJECT_MANAGER("GOVERNMENT PROJECT MANAGER"),
                    @XmlEnumValue("GOVERNMENT PROPERTY OFFICE")
                    GOVERNMENT_PROPERTY_OFFICE("GOVERNMENT PROPERTY OFFICE"),
                    @XmlEnumValue("INSPECTION LOCATION")
                    INSPECTION_LOCATION("INSPECTION LOCATION"),
                    @XmlEnumValue("MARK FOR PARTY")
                    MARK_FOR_PARTY("MARK FOR PARTY"),
                    @XmlEnumValue("ORGANIZATION SHIPPING MATERIAL")
                    ORGANIZATION_SHIPPING_MATERIAL("ORGANIZATION SHIPPING MATERIAL"),
                    @XmlEnumValue("PARTY TO RECEIVE CREDIT")
                    PARTY_TO_RECEIVE_CREDIT("PARTY TO RECEIVE CREDIT"),
                    @XmlEnumValue("PARTY TO RECEIVE INVOICE")
                    PARTY_TO_RECEIVE_INVOICE("PARTY TO RECEIVE INVOICE"),
                    @XmlEnumValue("PARTY TO RECEIVE REPORTS")
                    PARTY_TO_RECEIVE_REPORTS("PARTY TO RECEIVE REPORTS"),
                    @XmlEnumValue("PAYING OFFICE")
                    PAYING_OFFICE("PAYING OFFICE"),
                    @XmlEnumValue("PRIME CONTRACTOR")
                    PRIME_CONTRACTOR("PRIME CONTRACTOR"),
                    @XmlEnumValue("PURCHASER")
                    PURCHASER("PURCHASER"),
                    @XmlEnumValue("RECEIVING OR DESIGNATED TO RECEIVE ORGANIZATION")
                    RECEIVING_OR_DESIGNATED_TO_RECEIVE_ORGANIZATION("RECEIVING OR DESIGNATED TO RECEIVE ORGANIZATION"),
                    @XmlEnumValue("REPAIR CONTRACTOR")
                    REPAIR_CONTRACTOR("REPAIR CONTRACTOR"),
                    @XmlEnumValue("SERVICE PERFORMANCE SITE")
                    SERVICE_PERFORMANCE_SITE("SERVICE PERFORMANCE SITE"),
                    @XmlEnumValue("SHIP FROM")
                    SHIP_FROM("SHIP FROM"),
                    @XmlEnumValue("SHIP TO")
                    SHIP_TO("SHIP TO"),
                    @XmlEnumValue("SUBMITTER")
                    SUBMITTER("SUBMITTER"),
                    @XmlEnumValue("SUPPLY SOURCE")
                    SUPPLY_SOURCE("SUPPLY SOURCE");
                    private final String value;

                    AddressDescription(String v) {
                        value = v;
                    }

                    public String value() {
                        return value;
                    }

                    public static AddressDescription fromValue(String v) {
                        for (AddressDescription c : AddressDescription.values()) {
                            if (c.value.equals(v)) {
                                return c;
                            }
                        }
                        throw new IllegalArgumentException(v);
                    }
                }


                // This is necessary as the XSD only allows "TRUE" for the values wawf, losingEntity and gainingEntity
                @XmlType(name = "")
                @XmlEnum
                public enum TrueOnlyType {
                    @XmlEnumValue("TRUE")
                    TRUE("TRUE");
                    private final String value;

                    TrueOnlyType(String v) {
                        value = v;
                    }

                    public String value() {
                        return value;
                    }

                    public static TrueOnlyType fromValue(String v) {
                        for (TrueOnlyType c : TrueOnlyType.values()) {
                            if (c.value.equals(v)) {
                                return c;
                            }
                        }
                        throw new IllegalArgumentException(v);
                    }
                }
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "attachmentItemNumber",
                    "description",
                    "manufacturerCAGE",
                    "markingInstructions",
                    "modelNumber",
                    "nationalStockNumber",
                    "nomenclature",
                    "partNumber",
                    "partOrIdentifyingNumber",
                    "serialNumber",
                    "typeDesignation",
                    "uniqueItemIdentifier",
                    "unitAcquisitionCost",
                    "useAsIs",
                    "otherItemCharacteristics"
            })
            public static class ItemCharacteristics {

                @XmlElement(name = "AttachmentItemNumber")
                public Integer attachmentItemNumber;
                @XmlElement(name = "Description")
                public String description;
                @XmlElement(name = "ManufacturerCAGE")
                public String manufacturerCAGE;
                @XmlElement(name = "MarkingInstructions")
                public String markingInstructions;
                @XmlElement(name = "ModelNumber")
                public String modelNumber;
                @XmlElement(name = "NationalStockNumber")
                public String nationalStockNumber;
                @XmlElement(name = "Nomenclature")
                public String nomenclature;
                @XmlElement(name = "PartNumber")
                public String partNumber;
                @XmlElement(name = "PartOrIdentifyingNumber")
                public String partOrIdentifyingNumber;
                @XmlElement(name = "SerialNumber")
                public String serialNumber;
                @XmlElement(name = "TypeDesignation")
                public String typeDesignation;
                @XmlElement(name = "UniqueItemIdentifier")
                public String uniqueItemIdentifier;
                @XmlElement(name = "UnitAcquisitionCost")
                public Float unitAcquisitionCost;
                @XmlElement(name = "UseAsIs")
                @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                public String useAsIs;
                @XmlElement(name = "OtherItemCharacteristics")
                public List<OtherItemCharacteristicsType> otherItemCharacteristics;
            }


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "nonUIIAmounts",
                    "nonUIIRelatedCodes"
            })
            public static class NonUIIDetails {

                @XmlElement(name = "NonUIIAmounts", required = true)
                public NonUIIAmountsType nonUIIAmounts;
                @XmlElement(name = "NonUIIRelatedCodes")
                public List<UidDocument.NonUIIByDocument.NonUIIByDocumentDetails.NonUIIDetails.NonUIIRelatedCodes> nonUIIRelatedCodes;


                @XmlAccessorType(XmlAccessType.FIELD)
                @XmlType(name = "", propOrder = {
                        "nonUIIRelatedCodeDescription",
                        "nonUIIRelatedCodeValue"
                })
                public static class NonUIIRelatedCodes {

                    @XmlElement(name = "NonUIIRelatedCodeDescription", required = true)
                    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
                    public NonUIIRelatedCodeDescription nonUIIRelatedCodeDescription;
                    @XmlElement(name = "NonUIIRelatedCodeValue", required = true)
                    public String nonUIIRelatedCodeValue;


                    @XmlType(name = "NonUIIRelatedCodeDescription")
                    @XmlEnum
                    public enum NonUIIRelatedCodeDescription {
                        @XmlEnumValue("ADVICE CODE")
                        ADVICE_CODE("ADVICE CODE"),
                        @XmlEnumValue("CAV RECEIPT TYPE CODE")
                        CAV_RECEIPT_TYPE_CODE("CAV RECEIPT TYPE CODE"),
                        @XmlEnumValue("COGNIZANCE SYMBOL")
                        COGNIZANCE_SYMBOL("COGNIZANCE SYMBOL"),
                        @XmlEnumValue("CONTROLLED INVENTORY ITEM CODE")
                        CONTROLLED_INVENTORY_ITEM_CODE("CONTROLLED INVENTORY ITEM CODE"),
                        @XmlEnumValue("CUSTOMER SERVICE DESIGNATOR")
                        CUSTOMER_SERVICE_DESIGNATOR("CUSTOMER SERVICE DESIGNATOR"),
                        @XmlEnumValue("DISCREPANCEY INDICATOR CODE")
                        DISCREPANCEY_INDICATOR_CODE("DISCREPANCEY INDICATOR CODE"),
                        @XmlEnumValue("DISTRIBUTION CODE")
                        DISTRIBUTION_CODE("DISTRIBUTION CODE"),
                        @XmlEnumValue("DOCUMENT IDENTIFICATION CODE")
                        DOCUMENT_IDENTIFICATION_CODE("DOCUMENT IDENTIFICATION CODE"),
                        @XmlEnumValue("ESTIMATED TIME OF ARRIVAL CODE")
                        ESTIMATED_TIME_OF_ARRIVAL_CODE("ESTIMATED TIME OF ARRIVAL CODE"),
                        @XmlEnumValue("EXCHANGE PRICING CONVERSION INDICATOR")
                        EXCHANGE_PRICING_CONVERSION_INDICATOR("EXCHANGE PRICING CONVERSION INDICATOR"),
                        @XmlEnumValue("EXCHANGE PRICING INDICATOR")
                        EXCHANGE_PRICING_INDICATOR("EXCHANGE PRICING INDICATOR"),
                        @XmlEnumValue("EXCHANGE PRICING TYPE OF CREDIT")
                        EXCHANGE_PRICING_TYPE_OF_CREDIT("EXCHANGE PRICING TYPE OF CREDIT"),
                        @XmlEnumValue("ITEM MANAGEMENT CODE")
                        ITEM_MANAGEMENT_CODE("ITEM MANAGEMENT CODE"),
                        @XmlEnumValue("MANAGEMENT CODE")
                        MANAGEMENT_CODE("MANAGEMENT CODE"),
                        @XmlEnumValue("MATERIAL CONDITION CODE")
                        MATERIAL_CONDITION_CODE("MATERIAL CONDITION CODE"),
                        @XmlEnumValue("MATERIAL CONTROL CODE")
                        MATERIAL_CONTROL_CODE("MATERIAL CONTROL CODE"),
                        @XmlEnumValue("MATERIAL MANAGEMENT AGGREGATION CODE (MMAC)")
                        MATERIAL_MANAGEMENT_AGGREGATION_CODE_MMAC("MATERIAL MANAGEMENT AGGREGATION CODE (MMAC)"),
                        @XmlEnumValue("MEDIA AND STATUS CODE")
                        MEDIA_AND_STATUS_CODE("MEDIA AND STATUS CODE"),
                        @XmlEnumValue("OWNERSHIP CODE")
                        OWNERSHIP_CODE("OWNERSHIP CODE"),
                        @XmlEnumValue("PRIORITY DESIGNATOR CODE")
                        PRIORITY_DESIGNATOR_CODE("PRIORITY DESIGNATOR CODE"),
                        @XmlEnumValue("PROJECT CODE")
                        PROJECT_CODE("PROJECT CODE"),
                        @XmlEnumValue("PURPOSE CODE")
                        PURPOSE_CODE("PURPOSE CODE"),
                        @XmlEnumValue("QUALITY INSPECTION CODE")
                        QUALITY_INSPECTION_CODE("QUALITY INSPECTION CODE"),
                        @XmlEnumValue("REASON FOR DISPOSAL CODE")
                        REASON_FOR_DISPOSAL_CODE("REASON FOR DISPOSAL CODE"),
                        @XmlEnumValue("REASON FOR REQUISITIONING CODE")
                        REASON_FOR_REQUISITIONING_CODE("REASON FOR REQUISITIONING CODE"),
                        @XmlEnumValue("SERVICE INTERNATIONAL LOGISTICS CONTROL OFFICE (ILCO)")
                        SERVICE_INTERNATIONAL_LOGISTICS_CONTROL_OFFICE_ILCO("SERVICE INTERNATIONAL LOGISTICS CONTROL OFFICE (ILCO)"),
                        @XmlEnumValue("SIGNAL CODE")
                        SIGNAL_CODE("SIGNAL CODE"),
                        @XmlEnumValue("SPECIAL MATERIAL IDENTIFICATION CODE (SMIC)")
                        SPECIAL_MATERIAL_IDENTIFICATION_CODE_SMIC("SPECIAL MATERIAL IDENTIFICATION CODE (SMIC)"),
                        @XmlEnumValue("SUBSISTENCE TYPE OF PACK CODE")
                        SUBSISTENCE_TYPE_OF_PACK_CODE("SUBSISTENCE TYPE OF PACK CODE"),
                        @XmlEnumValue("SUPPLEMENTED ADDRESS (SUPAAD)")
                        SUPPLEMENTED_ADDRESS_SUPAAD("SUPPLEMENTED ADDRESS (SUPAAD)"),
                        @XmlEnumValue("TYPE PHYSICAL INVENTORY OR TRANSACTION HISTORY CODE")
                        TYPE_PHYSICAL_INVENTORY_OR_TRANSACTION_HISTORY_CODE("TYPE PHYSICAL INVENTORY OR TRANSACTION HISTORY CODE");
                        private final String value;

                        NonUIIRelatedCodeDescription(String v) {
                            value = v;
                        }

                        public String value() {
                            return value;
                        }

                        public static NonUIIRelatedCodeDescription fromValue(String v) {
                            for (NonUIIRelatedCodeDescription c : NonUIIRelatedCodeDescription.values()) {
                                if (c.value.equals(v)) {
                                    return c;
                                }
                            }
                            throw new IllegalArgumentException(v);
                        }

                    }
                }
            }
        }
    }
}