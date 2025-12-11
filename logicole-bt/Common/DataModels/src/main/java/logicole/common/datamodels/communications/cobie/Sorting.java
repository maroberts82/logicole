package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "sort"
})
@XmlRootElement(name = "Sorting")
public class Sorting {

    @XmlElement(name = "Sort")
    public Object sort;
    @XmlAttribute(name = "xmlns")
    public String xmlns = "urn:schemas-microsoft-com:office:excel";
}
