package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "TypeDesignationType", propOrder = {
        "typeDesignationMethod",
        "typeDesignationValue",
        "effectiveDate"
})
public class TypeDesignationType {

    @XmlElement(name = "TypeDesignationMethod", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public TypeDesignationMethod typeDesignationMethod;
    @XmlElement(name = "TypeDesignationValue", required = true)
    public String typeDesignationValue;
    @XmlElement(name = "EffectiveDate", required = true)
    public EffectiveDateType effectiveDate;


    @XmlType(name = "TypeDesignationMethod")
    @XmlEnum
    public enum TypeDesignationMethod {
        @XmlEnumValue("AEROSPACE ENGINES, AIRBREATHING (MIL-HDBK-1812)")
        AEROSPACE_ENGINES_AIRBREATHING_MIL_HDBK_1812("AEROSPACE ENGINES, AIRBREATHING (MIL-HDBK-1812)"),
        @XmlEnumValue("AEROSPACE ENGINES, NON-AIRBREATHING (MIL-HDBK-1812)")
        AEROSPACE_ENGINES_NON_AIRBREATHING_MIL_HDBK_1812("AEROSPACE ENGINES, NON-AIRBREATHING (MIL-HDBK-1812)"),
        @XmlEnumValue("AEROSPACE EQUIPMENT AND SUPPORT EQUIPMENT (MIL-HDBK-1812)")
        AEROSPACE_EQUIPMENT_AND_SUPPORT_EQUIPMENT_MIL_HDBK_1812("AEROSPACE EQUIPMENT AND SUPPORT EQUIPMENT (MIL-HDBK-1812)"),
        @XmlEnumValue("ARMY NOMENCLATURE SYSTEM (MIL-STD-1464A)")
        ARMY_NOMENCLATURE_SYSTEM_MIL_STD_1464A("ARMY NOMENCLATURE SYSTEM (MIL-STD-1464A)"),
        @XmlEnumValue("GROUPS AND UNITS (MIL-HDBK-1812)")
        GROUPS_AND_UNITS_MIL_HDBK_1812("GROUPS AND UNITS (MIL-HDBK-1812)"),
        @XmlEnumValue("JOINT ELECTRONICS TYPE DESIGNATION SYSTEM (“A/N”) (MIL-STD-196E)")
        JOINT_ELECTRONICS("JOINT ELECTRONICS TYPE DESIGNATION SYSTEM (“A/N”) (MIL-STD-196E)"),
        @XmlEnumValue("NAVAL VESSEL REGISTRATION SYSTEM (SECNAV INSTRUCTION 5030.8)")
        NAVAL_VESSEL("NAVAL VESSEL REGISTRATION SYSTEM (SECNAV INSTRUCTION 5030.8)"),
        @XmlEnumValue("NAVY MARK/MOD NOMENCLATURE SYSTEM (MIL-STD-1661)")
        NAVY_MARK_MOD("NAVY MARK/MOD NOMENCLATURE SYSTEM (MIL-STD-1661)"),
        @XmlEnumValue("PHOTOGRAPHIC EQUIPMENT (MIL-HDBK-1812)")
        PHOTOGRAPHIC_EQUIPMENT("PHOTOGRAPHIC EQUIPMENT (MIL-HDBK-1812)"),
        @XmlEnumValue("U.S. MILITARY AEROSPACE VEHICLE DESIGNATION - AIRCRAFT (DOD DIRECTIVE 4120.15)")
        AEROSPACE_AIRCRAFT("U.S. MILITARY AEROSPACE VEHICLE DESIGNATION - AIRCRAFT (DOD DIRECTIVE 4120.15)"),
        @XmlEnumValue("U.S. MILITARY AEROSPACE VEHICLE DESIGNATION - MISSILES, ROCKETS, PROBES AND SATELLITES (DOD DIRECTIVE 4120.15)")
        AEROSPACE_MISSILE("U.S. MILITARY AEROSPACE VEHICLE DESIGNATION - MISSILES, ROCKETS, PROBES AND SATELLITES (DOD DIRECTIVE 4120.15)");
        private final String value;

        TypeDesignationMethod(String v) { value = v; }
        public String value() {
            return value;
        }

        public static TypeDesignationMethod fromValue(String v) {
            for (TypeDesignationMethod c: TypeDesignationMethod.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}