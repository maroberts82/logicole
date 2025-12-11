package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.bind.annotation.adapters.CollapsedStringAdapter;
import javax.xml.bind.annotation.adapters.XmlJavaTypeAdapter;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GFPPrimeContractorIdentifierType", propOrder = {
        "primeContractorIdentiferDescription",
        "primeContractorIdentiferValue"
})
public class GFPPrimeContractorIdentifierType {

    @XmlElement(name = "PrimeContractorIdentiferDescription", required = true)
    @XmlJavaTypeAdapter(CollapsedStringAdapter.class)
    public PrimeContractorIdentiferDescription primeContractorIdentiferDescription;
    @XmlElement(name = "PrimeContractorIdentiferValue", required = true)
    public String primeContractorIdentiferValue;


    @XmlType(name = "PrimeContractorIdentiferDescription")
    @XmlEnum
    public enum PrimeContractorIdentiferDescription {
        @XmlEnumValue("CAGE")
        CAGE("CAGE"),
        @XmlEnumValue("DODAAC")
        DODAAC("DODAAC"),
        @XmlEnumValue("DUNS")
        DUNS("DUNS");
        private final String value;

        PrimeContractorIdentiferDescription(String v) {
            value = v;
        }

        public String value() {
            return value;
        }

        public static PrimeContractorIdentiferDescription fromValue(String v) {
            for (PrimeContractorIdentiferDescription c: PrimeContractorIdentiferDescription.values()) {
                if (c.value.equals(v)) {
                    return c;
                }
            }
            throw new IllegalArgumentException(v);
        }
    }
}