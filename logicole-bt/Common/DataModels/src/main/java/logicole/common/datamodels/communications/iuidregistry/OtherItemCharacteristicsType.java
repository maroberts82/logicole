package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "OtherItemCharacteristicsType", propOrder = {
        "itemCharacteristicDescription",
        "itemCharacteristicValue",
        "itemCharacteristicEffectiveDate"
})
public class OtherItemCharacteristicsType {

    @XmlElement(name = "ItemCharacteristicDescription", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public ItemCharacteristicDescription itemCharacteristicDescription;
    @XmlElement(name = "ItemCharacteristicValue", required = true)
    public String itemCharacteristicValue;
    @XmlElement(name = "ItemCharacteristicEffectiveDate")
    @XmlSchemaType(name = "date")
    public EffectiveDateType itemCharacteristicEffectiveDate;


    @XmlType(name = "ItemCharacteristicDescription")
    @XmlEnum
    public enum ItemCharacteristicDescription {
        @XmlEnumValue("BATCH NUMBER")
        BATCH_NUMBER("BATCH NUMBER"),
        @XmlEnumValue("COAL AUTHORITY NUMBER")
        COAL_AUTHORITY_NUMBER("COAL AUTHORITY NUMBER"),
        @XmlEnumValue("COLOR")
        COLOR("COLOR"),
        @XmlEnumValue("DoD IDENTIFICATION CODE (DoDIC)")
        DOD_IDENTIFICATION_CODE_DODIC("DoD IDENTIFICATION CODE (DoDIC)"),
        @XmlEnumValue("FEDERAL SUPPLY CLASSIFICATION")
        FEDERAL_SUPPLY_CLASSIFICATION("FEDERAL SUPPLY CLASSIFICATION"),
        @XmlEnumValue("FORM STOCK NUMBER")
        FORM_STOCK_NUMBER("FORM STOCK NUMBER"),
        @XmlEnumValue("LOCAL CONTROL NUMBER")
        LOCAL_CONTROL_NUMBER("LOCAL CONTROL NUMBER"),
        @XmlEnumValue("LOCAL STOCK NUMBER")
        LOCAL_STOCK_NUMBER("LOCAL STOCK NUMBER"),
        @XmlEnumValue("MANUFACTURER PART NUMBER")
        MANUFACTURER_PART_NUMBER("MANUFACTURER PART NUMBER"),
        @XmlEnumValue("MAP EDITION NUMBER")
        MAP_EDITION_NUMBER("MAP EDITION NUMBER"),
        @XmlEnumValue("MATERIAL CONTROL TRACKING (MCT) TAG NUMBER")
        MATERIAL_CONTROL_TRACKING_MCT_TAG_NUMBER("MATERIAL CONTROL TRACKING (MCT) TAG NUMBER"),
        @XmlEnumValue("NATIONAL DRUG CODE (5-4-2 FORMAT)")
        NATIONAL_DRUG_CODE_5_4_2_FORMAT("NATIONAL DRUG CODE (5-4-2 FORMAT)"),
        @XmlEnumValue("NATIONAL GEOSPATIAL-INTELLIGENCE AGENCY REFERENCE NUMBER")
        NATIONAL_GEOSPATIAL_INTELLIGENCE_AGENCY_REFERENCE_NUMBER("NATIONAL GEOSPATIAL-INTELLIGENCE AGENCY REFERENCE NUMBER"),
        @XmlEnumValue("NATIONAL ITEM IDENTIFICATION NUMBER (NIIN)")
        NATIONAL_ITEM_IDENTIFICATION_NUMBER_NIIN("NATIONAL ITEM IDENTIFICATION NUMBER (NIIN)"),
        @XmlEnumValue("NEXT HIGHER USED ASSEMBLY")
        NEXT_HIGHER_USED_ASSEMBLY("NEXT HIGHER USED ASSEMBLY"),
        @XmlEnumValue("PLANT EQUIPMENT NUMBER")
        PLANT_EQUIPMENT_NUMBER("PLANT EQUIPMENT NUMBER"),
        @XmlEnumValue("PROCESS NUMBER")
        PROCESS_NUMBER("PROCESS NUMBER"),
        @XmlEnumValue("PUBLICATION STOCK NUMBER")
        PUBLICATION_STOCK_NUMBER("PUBLICATION STOCK NUMBER"),
        @XmlEnumValue("SERVICES (CDRL)")
        SERVICES_CDRL("SERVICES (CDRL)"),
        @XmlEnumValue("SUBSISTENCE IDENTIFICATION NUMBER")
        SUBSISTENCE_IDENTIFICATION_NUMBER("SUBSISTENCE IDENTIFICATION NUMBER"),
        @XmlEnumValue("VENDOR CATALOG NUMBER")
        VENDOR_CATALOG_NUMBER("VENDOR CATALOG NUMBER"),
        @XmlEnumValue("VENDOR PART NUMBER")
        VENDOR_PART_NUMBER("VENDOR PART NUMBER");
        private final String value;

        ItemCharacteristicDescription(String v) { value = v; }
        public String value() {
            return value;
        }

        public static ItemCharacteristicDescription fromValue(String v) {
            for (ItemCharacteristicDescription c: ItemCharacteristicDescription.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}