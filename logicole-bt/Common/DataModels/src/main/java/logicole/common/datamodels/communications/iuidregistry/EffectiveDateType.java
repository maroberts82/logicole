package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import javax.xml.datatype.XMLGregorianCalendar;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "EffectiveDateType", propOrder = {
        "value"
})
public class EffectiveDateType {

    @XmlValue
    @XmlSchemaType(name = "date")
    public String value;

    public static String extractDatePortion(XMLGregorianCalendar cal) {
        String datePortion = "";

        if (cal != null) {
            datePortion = cal.toXMLFormat();

            if (datePortion.length() > 10) {
                datePortion = datePortion.substring(0, 10);
            }
        }

        return datePortion;
    }
}