package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ColumnType")
public class ColumnType {

    @XmlAttribute(name = "Width", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public Float width;
    @XmlAttribute(name = "Span", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short span;
    @XmlAttribute(name = "Index", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short index;
    @XmlAttribute(name = "AutoFitWidth", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    @XmlSchemaType(name = "unsignedByte")
    public Short autoFitWidth;
    @XmlAttribute(name = "StyleID", namespace = "urn:schemas-microsoft-com:office:spreadsheet")
    public String styleID;
}
