package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ContentsType")
@XmlEnum
public enum ContentsType {

    @XmlEnumValue("CONTRACT NUMBER")
    CONTRACT_NUMBER("CONTRACT NUMBER"),
    @XmlEnumValue("DATE OF MANUFACTURE")
    DATE_OF_MANUFACTURE("DATE OF MANUFACTURE"),
    @XmlEnumValue("FAA CERTIFICATION")
    FAA_CERTIFICATION("FAA CERTIFICATION"),
    @XmlEnumValue("HULL NUMBER")
    HULL_NUMBER("HULL NUMBER"),
    @XmlEnumValue("INTERNAL ASSET NUMBER")
    INTERNAL_ASSET_NUMBER("INTERNAL ASSET NUMBER"),
    @XmlEnumValue("ITEM NOMENCLATURE")
    ITEM_NOMENCLATURE("ITEM NOMENCLATURE"),
    @XmlEnumValue("LOT NUMBER")
    LOT_NUMBER("LOT NUMBER"),
    @XmlEnumValue("MANUFACTURER CAGE")
    MANUFACTURER_CAGE("MANUFACTURER CAGE"),
    @XmlEnumValue("MANUFACTURER NAME")
    MANUFACTURER_NAME("MANUFACTURER NAME"),
    @XmlEnumValue("NATIONAL STOCK NUMBER")
    NATIONAL_STOCK_NUMBER("NATIONAL STOCK NUMBER"),
    @XmlEnumValue("PART NUMBER")
    PART_NUMBER("PART NUMBER"),
    @XmlEnumValue("PROPERTY CONTROL NUMBER")
    PROPERTY_CONTROL_NUMBER("PROPERTY CONTROL NUMBER"),
    @XmlEnumValue("SERIAL NUMBER")
    SERIAL_NUMBER("SERIAL NUMBER"),
    @XmlEnumValue("SERVICE/AGENCY/COMMAND")
    SERVICE_AGENCY_COMMAND("SERVICE/AGENCY/COMMAND"),
    @XmlEnumValue("SUPPLIER NAME")
    SUPPLIER_NAME("SUPPLIER NAME"),
    @XmlEnumValue("TAIL NUMBER")
    TAIL_NUMBER("TAIL NUMBER"),
    @XmlEnumValue("TYPE DESIGNATION")
    TYPE_DESIGNATION("TYPE DESIGNATION"),
    UID("UID"),
    @XmlEnumValue("USA NUMBER")
    USA_NUMBER("USA NUMBER"),
    @XmlEnumValue("USAF NUMBER")
    USAF_NUMBER("USAF NUMBER"),
    @XmlEnumValue("USMC NUMBER")
    USMC_NUMBER("USMC NUMBER"),
    @XmlEnumValue("USN NUMBER")
    USN_NUMBER("USN NUMBER"),
    @XmlEnumValue("VESSEL CLASS")
    VESSEL_CLASS("VESSEL CLASS");
    private final String value;

    ContentsType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static ContentsType fromValue(String v) {
        for (ContentsType c: ContentsType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}