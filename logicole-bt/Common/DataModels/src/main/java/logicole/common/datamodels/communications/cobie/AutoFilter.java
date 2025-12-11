package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "value"
})
@XmlRootElement(name = "AutoFilter")
public class AutoFilter {

    @XmlValue
    public String value;
    @XmlAttribute(name = "Range", namespace = "urn:schemas-microsoft-com:office:excel", required = true)
    public String range;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:excel";
}
