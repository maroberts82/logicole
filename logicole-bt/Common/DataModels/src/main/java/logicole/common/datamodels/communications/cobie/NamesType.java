package logicole.common.datamodels.communications.cobie;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "NamesType", propOrder = {
        "namedRange"
})
public class NamesType {

    @XmlElement(name = "NamedRange")
    public List<NamedRangeType> namedRange;
}
