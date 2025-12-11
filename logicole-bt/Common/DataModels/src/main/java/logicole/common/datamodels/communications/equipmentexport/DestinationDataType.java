package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DestinationDataType", propOrder = {
        "maDoDAAC"
})
public class DestinationDataType {

    @XmlElement(name = "MADoDAAC", required = true)
    public String maDoDAAC;
}
