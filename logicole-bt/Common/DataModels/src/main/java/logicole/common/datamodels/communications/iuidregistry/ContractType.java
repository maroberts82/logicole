package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ContractType")
@XmlEnum
public enum ContractType {

    @XmlEnumValue("DOD CONTRACT (FAR)")
    DOD_CONTRACT_FAR("DOD CONTRACT (FAR)"),
    @XmlEnumValue("DOD CONTRACT (NON-FAR)")
    DOD_CONTRACT_NON_FAR("DOD CONTRACT (NON-FAR)"),
    GRANT("GRANT"),
    @XmlEnumValue("COOPERATIVE AGREEMENT")
    COOPERATIVE_AGREEMENT("COOPERATIVE AGREEMENT"),
    @XmlEnumValue("OTHER AGREEMENT")
    OTHER_AGREEMENT("OTHER AGREEMENT"),
    INTRAGOVERNMENTAL("INTRAGOVERNMENTAL"),
    INTERGOVERNMENTAL("INTERGOVERNMENTAL"),
    MICROPURCHASE("MICROPURCHASE"),
    @XmlEnumValue("NON-DOD CONTRACT (FAR)")
    NON_DOD_CONTRACT_FAR("NON-DOD CONTRACT (FAR)"),
    @XmlEnumValue("NON-DOD CONTRACT (NON-FAR)")
    NON_DOD_CONTRACT_NON_FAR("NON-DOD CONTRACT (NON-FAR)"),
    @XmlEnumValue("INTERNATIONAL AGREEMENT")
    INTERNATIONAL_AGREEMENT("INTERNATIONAL AGREEMENT");
    private final String value;

    ContractType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static ContractType fromValue(String v) {
        for (ContractType c: ContractType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}