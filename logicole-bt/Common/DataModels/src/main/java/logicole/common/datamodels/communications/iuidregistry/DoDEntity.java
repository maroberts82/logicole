package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "value"
})
public class DoDEntity {

    @XmlValue
    public DoDEntityType value;
    @XmlAttribute(name = "DoDEntityStatus", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public DoDEntityStatus doDEntityStatus;


    @XmlType(name = "DoDEntityStatus")
    @XmlEnum
    public enum DoDEntityStatus {
        @XmlEnumValue("ACTIVE")
        ACTIVE("ACTIVE"),
        @XmlEnumValue("GUARD")
        GUARD("GUARD"),
        @XmlEnumValue("RESERVE")
        RESERVE("RESERVE");
        private final String value;

        DoDEntityStatus(String v) { value = v; }
        public String value() {
            return value;
        }

        public static DoDEntityStatus fromValue(String v) {
            for (DoDEntityStatus c: DoDEntityStatus.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}
