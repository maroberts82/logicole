package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "SystemUIDType")
@XmlEnum
public enum SystemUIDType {

    LTDD,
    PCARSS,
    DAISY;

    public String value() {
        return name();
    }

    public static SystemUIDType fromValue(String v) {
        return valueOf(v);
    }
}