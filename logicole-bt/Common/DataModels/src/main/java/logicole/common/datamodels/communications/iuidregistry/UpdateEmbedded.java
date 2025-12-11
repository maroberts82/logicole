package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlRootElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "addedOrRemovedCode",
        "effectiveDate",
        "parentUID"
})
@XmlRootElement(name = "UpdateEmbedded")
public class UpdateEmbedded {

    @XmlElement(name = "AddedOrRemovedCode", required = true)
    public String addedOrRemovedCode;
    @XmlElement(name = "EffectiveDate", required = true)
    public EffectiveDateType effectiveDate;
    @XmlElement(name = "ParentUID")
    public String parentUID;
}