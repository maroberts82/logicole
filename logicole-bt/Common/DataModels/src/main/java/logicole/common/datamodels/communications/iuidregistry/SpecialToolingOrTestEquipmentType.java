package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "SpecialToolingOrTestEquipmentType", propOrder = {
        "specialToolingOrTestEquipmentStatus",
        "effectiveDate"
})
public class SpecialToolingOrTestEquipmentType {

    @XmlElement(name = "SpecialToolingOrTestEquipmentStatus", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public SpecialToolingOrTestEquipmentStatus specialToolingOrTestEquipmentStatus;
    @XmlElement(name = "EffectiveDate", required = true)
    public EffectiveDateType effectiveDate;


    @XmlType(name = "SpecialToolingOrTestEquipmentStatus")
    @XmlEnum
    public enum SpecialToolingOrTestEquipmentStatus {
        @XmlEnumValue("NOT SPECIAL TOOLING OR TEST EQUIPMENT")
        NOT_SPECIAL_TOOLING_OR_TEST_EQUIPMENT("NOT SPECIAL TOOLING OR TEST EQUIPMENT"),
        @XmlEnumValue("SPECIAL TEST EQUIPMENT (STE)")
        SPECIAL_TEST_EQUIPMENT_STE("SPECIAL TEST EQUIPMENT (STE)"),
        @XmlEnumValue("SPECIAL TOOLING (ST)")
        SPECIAL_TOOLING_ST("SPECIAL TOOLING (ST)");
        private final String value;

        SpecialToolingOrTestEquipmentStatus(String v) { value = v; }
        public String value() {
            return value;
        }

        public static SpecialToolingOrTestEquipmentStatus fromValue(String v) {
            for (SpecialToolingOrTestEquipmentStatus c: SpecialToolingOrTestEquipmentStatus.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}