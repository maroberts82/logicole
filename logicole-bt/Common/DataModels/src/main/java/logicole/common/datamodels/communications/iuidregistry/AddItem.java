package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "newEmbedded",
        "endProduct"
})
@XmlRootElement(name = "AddItem")
public class AddItem {

    @XmlElement(name = "NewEmbedded")
    public List<NewEmbedded> newEmbedded;
    @XmlElement(name = "EndProduct")
    public List<EndProduct> endProduct;
}