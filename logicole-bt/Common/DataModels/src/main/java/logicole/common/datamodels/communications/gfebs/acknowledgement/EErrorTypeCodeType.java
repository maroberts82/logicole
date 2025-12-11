package logicole.common.datamodels.communications.gfebs.acknowledgement;

import javax.xml.bind.annotation.XmlEnum;
import javax.xml.bind.annotation.XmlEnumValue;
import javax.xml.bind.annotation.XmlType;

@XmlType(name = "ErrorTypeCodeType")
@XmlEnum
public enum EErrorTypeCodeType {
    @XmlEnumValue("Successful")
    SUCCESSFUL("Successful"), // Positive Acknowledgement
    @XmlEnumValue("Failed")
    FAILED("Failed"); // Negative Acknowledgement

    public final String displayText;

    EErrorTypeCodeType(String displayText) {
        this.displayText = displayText;
    }

}