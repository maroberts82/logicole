package logicole.common.datamodels.communications.gfebs.purchaseorder;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


@XmlType(name = "DebitCreditIndicatorType")
@XmlEnum
public enum EDebitCreditIndicatorType {


    /*
     * Debit
     */
    D,

    /*
     * Credit
     */
    C;

    public String value() {
        return name();
    }

    public static EDebitCreditIndicatorType fromValue(String v) {
        return valueOf(v);
    }
}
