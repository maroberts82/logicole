package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "range",
        "type",
        "value"
})
@XmlRootElement(name = "DataValidation")
public class DataValidation {

    @XmlElement(name = "Range", required = true)
    public String range;
    @XmlElement(name = "Type", required = true)
    public String type;
    @XmlElement(name = "Value", required = true)
    public String value;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:excel";
}
