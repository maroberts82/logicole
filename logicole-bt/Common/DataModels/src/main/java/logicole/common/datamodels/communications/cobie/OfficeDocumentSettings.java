package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {

})
@XmlRootElement(name = "OfficeDocumentSettings")
public class OfficeDocumentSettings {

    @XmlElement(name = "AllowPNG")
    public Object allowPNG;
    @XmlElement(name = "PixelsPerInch")
    public Long pixelsPerInch;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:office";
}
