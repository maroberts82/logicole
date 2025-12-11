package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "NonUIIAmountsType", propOrder = {
        "nonUIIAction",
        "nonUIIActionEffectiveDate",
        "nonUIIForeignCurrencyCode",
        "nonUIIQuantity",
        "nonUIIUnitPrice",
        "nonUIIUnitOfMeasure",
        "contractLineItem",
        "dollarLimitAuthorized"
})
public class NonUIIAmountsType {

    @XmlElement(name = "NonUIIAction", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public NonUIIAction nonUIIAction;
    @XmlElement(name = "NonUIIActionEffectiveDate", required = true)
    public EffectiveDateType nonUIIActionEffectiveDate;
    @XmlElement(name = "NonUIIForeignCurrencyCode")
    public String nonUIIForeignCurrencyCode;
    @XmlElement(name = "NonUIIQuantity")
    public Float nonUIIQuantity;
    @XmlElement(name = "NonUIIUnitPrice")
    public Float nonUIIUnitPrice;
    @XmlElement(name = "NonUIIUnitOfMeasure", required = true)
    public String nonUIIUnitOfMeasure;
    @XmlElement(name = "ContractLineItem")
    public String contractLineItem;
    @XmlElement(name = "DollarLimitAuthorized")
    public Float dollarLimitAuthorized;


    @XmlType(name = "NonUIIAction")
    @XmlEnum
    public enum NonUIIAction {
        @XmlEnumValue("PROMISED ON CONTRACT")
        PROMISED_ON_CONTRACT("PROMISED ON CONTRACT"),
        @XmlEnumValue("REMOVE FROM DoD INVENTORY")
        REMOVE_FROM_DOD_INVENTORY("REMOVE FROM DoD INVENTORY"),
        @XmlEnumValue("REMOVE FROM DoD INVENTORY - ASSEMBLED, DISASSEMBLED, MODIFIED, RECLAIMED, CONVERTED")
        REMOVE_FROM_DOD_INVENTORY_ASSEMBLED_DISASSEMBLED_MODIFIED_RECLAIMED_CONVERTED("REMOVE FROM DoD INVENTORY - ASSEMBLED, DISASSEMBLED, MODIFIED, RECLAIMED, CONVERTED"),
        @XmlEnumValue("REMOVE FROM DoD INVENTORY - CONSUMABLE")
        REMOVE_FROM_DOD_INVENTORY_CONSUMABLE("REMOVE FROM DoD INVENTORY - CONSUMABLE"),
        @XmlEnumValue("REMOVE FROM DoD INVENTORY - LOAN")
        REMOVE_FROM_DOD_INVENTORY_LOAN("REMOVE FROM DoD INVENTORY - LOAN"),
        @XmlEnumValue("REMOVE FROM DoD INVENTORY - REPAIR")
        REMOVE_FROM_DOD_INVENTORY_REPAIR("REMOVE FROM DoD INVENTORY - REPAIR"),
        @XmlEnumValue("REMOVE FROM DoD INVENTORY - TEST/EVALUATION")
        REMOVE_FROM_DOD_INVENTORY_TEST_EVALUATION("REMOVE FROM DoD INVENTORY - TEST/EVALUATION"),
        @XmlEnumValue("REQUISITION BY CONTRACTOR")
        REQUISITION_BY_CONTRACTOR("REQUISITION BY CONTRACTOR"),
        @XmlEnumValue("RETURN TO DoD INVENTORY")
        RETURN_TO_DOD_INVENTORY("RETURN TO DoD INVENTORY"),
        @XmlEnumValue("RETURN TO DoD INVENTORY - ASSEMBLED, DISASSEMBLED, MODIFIED, RECLAIMED, CONVERTED")
        RETURN_TO_DOD_INVENTORY_ASSEMBLED_DISASSEMBLED_MODIFIED_RECLAIMED_CONVERTED("RETURN TO DoD INVENTORY - ASSEMBLED, DISASSEMBLED, MODIFIED, RECLAIMED, CONVERTED"),
        @XmlEnumValue("RETURN TO DoD INVENTORY - CONSUMABLE")
        RETURN_TO_DOD_INVENTORY_CONSUMABLE("RETURN TO DoD INVENTORY - CONSUMABLE"),
        @XmlEnumValue("RETURN TO DoD INVENTORY - LOAN")
        RETURN_TO_DOD_INVENTORY_LOAN("RETURN TO DoD INVENTORY - LOAN"),
        @XmlEnumValue("RETURN TO DoD INVENTORY - REPAIR")
        RETURN_TO_DOD_INVENTORY_REPAIR("RETURN TO DoD INVENTORY - REPAIR"),
        @XmlEnumValue("RETURN TO DoD INVENTORY - TEST/EVALUATION")
        RETURN_TO_DOD_INVENTORY_TEST_EVALUATION("RETURN TO DoD INVENTORY - TEST/EVALUATION");
        private final String value;

        NonUIIAction(String v) { value = v; }
        public String value() {
            return value;
        }

        public static NonUIIAction fromValue(String v) {
            for (NonUIIAction c: NonUIIAction.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}