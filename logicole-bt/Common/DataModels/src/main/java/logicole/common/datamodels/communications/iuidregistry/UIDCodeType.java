package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "UIDCodeType")
@XmlEnum
public enum UIDCodeType {

    ESN("ESN"),
    GIAI("GIAI"),
    GRAI("GRAI"),
    @XmlEnumValue("UID1")
    UID_1("UID1"),
    @XmlEnumValue("UID2")
    UID_2("UID2"),
    VIN("VIN");
    private final String value;

    UIDCodeType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static UIDCodeType fromValue(String v) {
        for (UIDCodeType c: UIDCodeType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}