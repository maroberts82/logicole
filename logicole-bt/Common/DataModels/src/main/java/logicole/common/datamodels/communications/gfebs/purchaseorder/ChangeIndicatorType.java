package logicole.common.datamodels.communications.gfebs.purchaseorder;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ChangeIndicatorType")
@XmlEnum
public enum ChangeIndicatorType {


    /*
     * Add
     */
    A,

    /*
     * Change
     */
    C,

    /*
     * Delete
     */
    D;

    public String value() {
        return name();
    }

    public static ChangeIndicatorType fromValue(String v) {
        return valueOf(v);
    }
}