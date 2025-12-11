package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {

})
@XmlRootElement(name = "DocumentProperties")
public class DocumentProperties {

    @XmlElement(name = "Author")
    public String author;
    @XmlElement(name = "LastPrinted")
    @XmlSchemaType(name = "dateTime")
    public String lastPrinted;
    @XmlElement(name = "LastAuthor")
    public String lastAuthor;
    @XmlElement(name = "Created")
    @XmlSchemaType(name = "dateTime")
    public String created;
    @XmlElement(name = "LastSaved")
    @XmlSchemaType(name = "dateTime")
    public String lastSaved;
    @XmlElement(name = "Company")
    public String company;
    @XmlElement(name = "Version")
    public Float version;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:office";
}
