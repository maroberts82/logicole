package logicole.common.datamodels.communications.gfebs.assetmaster;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ProcessIndicatorType")
@XmlEnum
public enum EProcessIndicatorType {

    /*
     * Increase
     *
     */
    I,

    /*
     * Decrease
     *
     */
    D;

    public String value() {
        return name();
    }

    public static EProcessIndicatorType fromValue(String v) {
        return valueOf(v);
    }

}
