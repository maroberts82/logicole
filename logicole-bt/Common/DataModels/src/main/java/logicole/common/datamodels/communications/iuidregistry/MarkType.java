package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MarkType", propOrder = {
        "baggedOrTaggedCode",
        "contents",
        "effectiveDate",
        "addedOrRemovedCode",
        "markerCode",
        "markerIdentifier",
        "mediumCode",
        "set",
        "value"
})
@XmlSeeAlso({
        Mark.class
})
public class MarkType {

    @XmlElement(name = "BaggedOrTaggedCode", required = true)
    public String baggedOrTaggedCode;
    @XmlElement(name = "Contents", required = true)
    @XmlSchemaType(name = "string")
    public ContentsType contents;
    @XmlElement(name = "EffectiveDate", required = true)
    public EffectiveDateType effectiveDate;
    @XmlElement(name = "AddedOrRemovedCode", required = true)
    public String addedOrRemovedCode;
    @XmlElement(name = "MarkerCode", required = true)
    public String markerCode;
    @XmlElement(name = "MarkerIdentifier", required = true)
    public String markerIdentifier;
    @XmlElement(name = "MediumCode", required = true)
    public MediumCode mediumCode;
    @XmlElement(name = "Set", required = true)
    @XmlSchemaType(name = "string")
    public SetType set;
    @XmlElement(name = "Value")
    public String value;


    @XmlType(name = "MediumCode")
    @XmlEnum
    public enum MediumCode {
        @XmlEnumValue("2D COMPLIANT")
        TWO_D_COMPLIANT("2D COMPLIANT"),
        @XmlEnumValue("BARCODE")
        BARCODE("BARCODE"),
        @XmlEnumValue("CMB")
        CMB("CMB"),
        @XmlEnumValue("DEFINED")
        DEFINED("DEFINED"),
        @XmlEnumValue("HUMAN READABLE")
        HUMAN_READABLE("HUMAN READABLE"),
        @XmlEnumValue("NONCOMPLIANT DATA MATRIX")
        NONCOMPLIANT_DATA_MATRIX("NONCOMPLIANT DATA MATRIX"),
        @XmlEnumValue("PDF417")
        PDF417("PDF417"),
        @XmlEnumValue("PROFILE")
        PROFILE("PROFILE"),
        @XmlEnumValue("RFID")
        RFID("RFID");
        private final String value;

        MediumCode(String v) {
            value = v;
        }

        public String value() {
            return value;
        }

        public static MediumCode fromValue(String v) {
            for (MediumCode c : MediumCode.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}