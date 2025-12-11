package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ProcurementInstrumentTypeCodeType")
@XmlEnum
public enum ProcurementInstrumentTypeCodeType {

    A,
    B,
    C,
    D,
    E,
    F,
    G,
    H,
    K,
    L,
    M,
    P,
    Q,
    R,
    S,
    T,
    U,
    V,
    W,
    Z;

    public String value() {
        return name();
    }

    public static ProcurementInstrumentTypeCodeType fromValue(String v) {
        return valueOf(v);
    }

}
