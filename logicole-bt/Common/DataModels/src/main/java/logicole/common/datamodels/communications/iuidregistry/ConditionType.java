package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ConditionType", propOrder = {
        "conditionCodeType",
        "conditionCode",
        "conditionCodeEffectiveDate"
})
public class ConditionType {

    @XmlElement(name = "ConditionCodeType", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public ConditionCodeType conditionCodeType;
    @XmlElement(name = "ConditionCode", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public ConditionCode conditionCode;
    @XmlElement(name = "ConditionCodeEffectiveDate", required = true)
    public EffectiveDateType conditionCodeEffectiveDate;


    @XmlType(name = "ConditionCodeType")
    @XmlEnum
    public enum ConditionCodeType {
        @XmlEnumValue("SUPPLY")
        SUPPLY("SUPPLY"),
        @XmlEnumValue("DISPOSAL")
        DISPOSAL("DISPOSAL");
        private final String value;

        ConditionCodeType(String v) {
            value = v;
        }

        public String value() {
            return value;
        }

        public static ConditionCodeType fromValue(String v) {
            for (ConditionCodeType c: ConditionCodeType.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }

    public enum ConditionCode {
        @XmlEnumValue("SERVICEABLE (ISSUABLE WITHOUT QUALIFICATION)")
        SERVICEABLE_ISSUABLE_WITHOUT_QUALIFICATION("SERVICEABLE (ISSUABLE WITHOUT QUALIFICATION)"),
        @XmlEnumValue("SERVICEABLE (ISSUABLE WITH QUALIFICATION)")
        SERVICEABLE_ISSUABLE_WITH_QUALIFICATION("SERVICEABLE (ISSUABLE WITH QUALIFICATION)"),
        @XmlEnumValue("SERVICEABLE (PRIORITY ISSUE)")
        SERVICEABLE_PRIORITY_ISSUE("SERVICEABLE (PRIORITY ISSUE)"),
        @XmlEnumValue("SERVICEABLE (TEST/MODIFICATON)")
        SERVICEABLE_TEST_MODIFICATON("SERVICEABLE (TEST/MODIFICATON)"),
        @XmlEnumValue("UNSERVICEABLE (LIMITED RESTORATION)")
        UNSERVICEABLE_LIMITED_RESTORATION("UNSERVICEABLE (LIMITED RESTORATION)"),
        @XmlEnumValue("UNSERVICEABLE (REPARABLE)")
        UNSERVICEABLE_REPARABLE("UNSERVICEABLE (REPARABLE)"),
        @XmlEnumValue("UNSERVICEABLE (INCOMPLETE)")
        UNSERVICEABLE_INCOMPLETE("UNSERVICEABLE (INCOMPLETE)"),
        @XmlEnumValue("UNSERVICEABLE (CONDEMNED)")
        UNSERVICEABLE_CONDEMNED("UNSERVICEABLE (CONDEMNED)"),
        @XmlEnumValue("SUSPENDED (IN STOCK)")
        SUSPENDED_IN_STOCK("SUSPENDED (IN STOCK)"),
        @XmlEnumValue("SUSPENDED (RETURNS)")
        SUSPENDED_RETURNS("SUSPENDED (RETURNS)"),
        @XmlEnumValue("SUSPENDED (LITIGATION)")
        SUSPENDED_LITIGATION("SUSPENDED (LITIGATION)"),
        @XmlEnumValue("SUSPENDED (IN WORK)")
        SUSPENDED_IN_WORK("SUSPENDED (IN WORK)"),
        @XmlEnumValue("SUSPENDED (AMMUNITION SUITABLE FOR EMERGENCY COMBAT USE ONLY)")
        SUSPENDED_AMMUNITION_SUITABLE_FOR_EMERGENCY_COMBAT_USE_ONLY("SUSPENDED (AMMUNITION SUITABLE FOR EMERGENCY COMBAT USE ONLY)"),
        @XmlEnumValue("UNSERVICEABLE (RECLAMATION)")
        UNSERVICEABLE_RECLAMATION("UNSERVICEABLE (RECLAMATION)"),
        @XmlEnumValue("SUSPENDED (PRODUCT QUALITY DEFICIENCY)")
        SUSPENDED_PRODUCT_QUALITY_DEFICIENCY("SUSPENDED (PRODUCT QUALITY DEFICIENCY)"),
        @XmlEnumValue("SUSPENDED (RECLAIMED ITEMS, AWAITING CONDITION DETERMINATION)")
        SUSPENDED_RECLAIMED_ITEMS_AWAITING_CONDITION_DETERMINATION("SUSPENDED (RECLAIMED ITEMS, AWAITING CONDITION DETERMINATION)"),
        @XmlEnumValue("UNSERVICEABLE (SCRAP)")
        UNSERVICEABLE_SCRAP("UNSERVICEABLE (SCRAP)"),
        @XmlEnumValue("UNSERVICEABLE (WASTE MILITARY MUNITIONS)")
        UNSERVICEABLE_WASTE_MILITARY_MUNITIONS("UNSERVICEABLE (WASTE MILITARY MUNITIONS)"),
        @XmlEnumValue("NEW")
        NEW("NEW"),
        @XmlEnumValue("USABLE")
        USABLE("USABLE"),
        @XmlEnumValue("REPAIRABLE")
        REPAIRABLE("REPAIRABLE"),
        @XmlEnumValue("SALVAGE")
        SALVAGE("SALVAGE"),
        @XmlEnumValue("SCRAP")
        SCRAP("SCRAP");
        private final String value;

        ConditionCode(String v) {
            value = v;
        }

        public String value() {
            return value;
        }

        public static ConditionCode fromValue(String v) {
            for (ConditionCode c: ConditionCode.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}