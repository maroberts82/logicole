package logicole.common.datamodels.communications.iuidregistry;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "uid",
        "condition",
        "custody",
        "itemOwner",
        "lifeCycleEvent",
        "mark",
        "rollover",
        "specialToolingOrTestEquipment",
        "typeDesignation",
        "updateEmbedded"
})
@XmlRootElement(name = "UpdateItem")
public class UpdateItem {

    @XmlElement(name = "Uid", required = true)
    public String uid;
    @XmlElement(name = "Condition")
    public List<ConditionType> condition;
    @XmlElement(name = "Custody")
    public CustodyType custody;
    @XmlElement(name = "ItemOwner")
    public ItemOwnerType itemOwner;
    @XmlElement(name = "LifeCycleEvent")
    public UpdateItem.LifeCycleEvent lifeCycleEvent;
    @XmlElement(name = "Mark")
    public List<Mark> mark;
    @XmlElement(name = "Rollover")
    public UpdateItem.Rollover rollover;
    @XmlElement(name = "SpecialToolingOrTestEquipment")
    public SpecialToolingOrTestEquipmentType specialToolingOrTestEquipment;
    @XmlElement(name = "TypeDesignation")
    public TypeDesignationType typeDesignation;
    @XmlElement(name = "UpdateEmbedded")
    public List<UpdateEmbedded> updateEmbedded;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "event",
            "eventDate",
            "recordingEntityCode",
            "recordingEntityIdentifier",
            "sourceDocument",
            "systemUID",
            "location",
            "recipient"
    })
    public static class LifeCycleEvent {

        @XmlElement(name = "Event", required = true)
        public EventType event;
        @XmlElement(name = "EventDate", required = true)
        public EffectiveDateType eventDate;
        @XmlElement(name = "RecordingEntityCode")
        public String recordingEntityCode;
        @XmlElement(name = "RecordingEntityIdentifier")
        public String recordingEntityIdentifier;
        @XmlElement(name = "SourceDocument")
        public String sourceDocument;
        @XmlElement(name = "SystemUID")
        @XmlSchemaType(name = "string")
        public SystemUIDType systemUID;
        @XmlElement(name = "Location")
        public UpdateItem.LifeCycleEvent.Location location;
        @XmlElement(name = "Recipient")
        public UpdateItem.LifeCycleEvent.Recipient recipient;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "cage",
                "dodaacOrMAPAC",
                "duns",
                "site"
        })
        public static class Location {

            @XmlElement(name = "CAGE")
            public String cage;
            @XmlElement(name = "DODAACOrMAPAC")
            public String dodaacOrMAPAC;
            @XmlElement(name = "DUNS")
            public Integer duns;
            @XmlElement(name = "Site")
            public UpdateItem.LifeCycleEvent.Location.Site site;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "city",
                    "stateOrProvince",
                    "country",
                    "postalCode",
                    "other"
            })
            public static class Site {

                @XmlElement(name = "City")
                public String city;
                @XmlElement(name = "StateOrProvince")
                public String stateOrProvince;
                @XmlElement(name = "Country")
                public String country;
                @XmlElement(name = "PostalCode")
                public String postalCode;
                @XmlElement(name = "Other")
                public String other;
            }
        }


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "cage",
                "dodaacOrMAPAC",
                "duns",
                "organization"
        })
        public static class Recipient {

            @XmlElement(name = "CAGE")
            public String cage;
            @XmlElement(name = "DODAACOrMAPAC")
            public String dodaacOrMAPAC;
            @XmlElement(name = "DUNS")
            public Integer duns;
            @XmlElement(name = "Organization")
            public UpdateItem.LifeCycleEvent.Recipient.Organization organization;


            @XmlAccessorType(XmlAccessType.FIELD)
            @XmlType(name = "", propOrder = {
                    "name",
                    "city",
                    "stateOrProvince",
                    "country",
                    "postalCode"
            })
            public static class Organization {

                @XmlElement(name = "Name", required = true)
                public String name;
                @XmlElement(name = "City")
                public String city;
                @XmlElement(name = "StateOrProvince")
                public String stateOrProvince;
                @XmlElement(name = "Country", required = true)
                public String country;
                @XmlElement(name = "PostalCode")
                public String postalCode;
            }
        }
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "rolloverType",
            "rolloverValue",
            "currentAcquisitionValue",
            "currentForeignCurrencyCode",
            "rolloverContractNumber",
            "rolloverContractNumberType",
            "rolloverContractOrderNumber",
            "rolloverDescription",
            "rolloverEffectiveDate",
            "rolloverWarranty"
    })
    public static class Rollover {

        @XmlElement(name = "RolloverType", required = true)
        public RolloverType rolloverType;
        @XmlElement(name = "RolloverValue", required = true)
        public String rolloverValue;
        @XmlElement(name = "CurrentAcquisitionValue", required = true)
        public MonetaryValue currentAcquisitionValue;
        @XmlElement(name = "CurrentForeignCurrencyCode", required = true)
        public String currentForeignCurrencyCode;
        @XmlElement(name = "RolloverContractNumber", required = true)
        public String rolloverContractNumber;
        @XmlElement(name = "RolloverContractNumberType", required = true)
        @XmlSchemaType(name = "string")
        public ContractType rolloverContractNumberType;
        @XmlElement(name = "RolloverContractOrderNumber")
        public String rolloverContractOrderNumber;
        @XmlElement(name = "RolloverDescription", required = true)
        public List<String> rolloverDescription;
        @XmlElement(name = "RolloverEffectiveDate", required = true)
        public EffectiveDateType rolloverEffectiveDate;
        @XmlElement(name = "RolloverWarranty")
        @XmlSchemaType(name = "string")
        public YesOrNoType rolloverWarranty;


        @XmlType(name = "RoleoverType")
        @XmlEnum
        public enum RolloverType {
            @XmlEnumValue("BATCH OR LOT NUMBER")
            BATCH_OR_LOT_NUMBER("BATCH OR LOT NUMBER"),
            @XmlEnumValue("NATIONAL STOCK NUMBER")
            NATIONAL_STOCK_NUMBER("NATIONAL STOCK NUMBER"),
            @XmlEnumValue("PART NUMBER")
            PART_NUMBER("PART NUMBER");
            private final String value;

            RolloverType(String v) { value = v; }
            public String value() {
                return value;
            }

            public static RolloverType fromValue(String v) {
                for (RolloverType c: RolloverType.values()) {
                    if (c.value.equals(v)) {
                        return c;
                    }
                }
                throw new IllegalArgumentException(v);
            }
        }
    }
}