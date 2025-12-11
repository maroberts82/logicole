package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "description",
        "embeddedList"
})
@XmlRootElement(name = "EmbeddedInfo")
public class EmbeddedInfo {

    @XmlElement(name = "Description", required = true)
    public List<String> description;
    @XmlElement(name = "EmbeddedList", required = true)
    public List<EmbeddedList> embeddedList;
}