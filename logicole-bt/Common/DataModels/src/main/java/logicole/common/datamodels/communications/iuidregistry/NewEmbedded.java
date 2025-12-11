package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "parentUID",
        "embeddedInfo"
})
@XmlRootElement(name = "NewEmbedded")
public class NewEmbedded {

    @XmlElement(name = "ParentUID", required = true)
    public String parentUID;
    @XmlElement(name = "EmbeddedInfo", required = true)
    public List<EmbeddedInfo> embeddedInfo;
}
