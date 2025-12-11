package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "SetType")
@XmlEnum
public enum SetType {

    @XmlEnumValue("SET 1")
    SET_1("SET 1"),
    @XmlEnumValue("SET 2")
    SET_2("SET 2"),
    @XmlEnumValue("SET 3")
    SET_3("SET 3"),
    @XmlEnumValue("SET 4")
    SET_4("SET 4"),
    @XmlEnumValue("SET 5")
    SET_5("SET 5"),
    @XmlEnumValue("SET 6")
    SET_6("SET 6"),
    @XmlEnumValue("SET 7")
    SET_7("SET 7"),
    @XmlEnumValue("SET 8")
    SET_8("SET 8"),
    @XmlEnumValue("SET 9")
    SET_9("SET 9");
    private final String value;

    SetType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static SetType fromValue(String v) {
        for (SetType c: SetType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}