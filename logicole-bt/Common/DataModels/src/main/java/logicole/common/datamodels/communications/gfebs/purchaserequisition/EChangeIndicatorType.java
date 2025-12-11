package logicole.common.datamodels.communications.gfebs.purchaserequisition;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


@XmlType(name = "ChangeIndicatorType")
@XmlEnum
public enum EChangeIndicatorType {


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
    D,

    /*
     * Unfunded
     */
    U;

    public String value() {
        return name();
    }

    public static EChangeIndicatorType fromValue(String v) {
        return valueOf(v);
    }

}
