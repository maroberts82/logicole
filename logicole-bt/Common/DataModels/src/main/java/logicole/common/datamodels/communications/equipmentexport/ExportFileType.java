package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ExportFileType")
@XmlEnum
public enum ExportFileType {

    @XmlEnumValue("Equipment Export")
    EQUIPMENT_EXPORT("Equipment Export"),
    @XmlEnumValue("Work Order Transfer")
    WORK_ORDER_TRANSFER("Work Order Transfer"),
    @XmlEnumValue("Work Order Return")
    WORK_ORDER_RETURN("Work Order Return");
    private final String value;

    ExportFileType(String v) {
        value = v;
    }

    public String value() {
        return value;
    }

    public static ExportFileType fromValue(String v) {
        for (ExportFileType c: ExportFileType.values()) {
            if (c.value.equals(v)) {
                return c;
            }
        }
        throw new IllegalArgumentException(v);
    }
}