package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "YesOrNoType")
@XmlEnum
public enum YesOrNoType {

    NO,
    YES;

    public String value() {
        return name();
    }

    public static YesOrNoType fromValue(String v) {
        return valueOf(v);
    }
}