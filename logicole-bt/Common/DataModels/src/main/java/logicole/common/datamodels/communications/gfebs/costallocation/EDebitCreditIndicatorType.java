package logicole.common.datamodels.communications.gfebs.costallocation;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;


@XmlType(name = "DebitCreditIndicatorType")
@XmlEnum
public enum EDebitCreditIndicatorType {
    D, //Debit
    C; //Credit
}
