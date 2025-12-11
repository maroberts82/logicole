package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "NamedRangeType")
public class NamedRangeType {

    @XmlAttribute(name = "Name", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public String name;
    @XmlAttribute(name = "RefersTo", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public String refersTo;
    @XmlAttribute(name = "Hidden", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short hidden;
}
