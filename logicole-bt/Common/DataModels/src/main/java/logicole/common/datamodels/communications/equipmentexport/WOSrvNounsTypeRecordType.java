package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WOSrvNounsTypeRecordType", propOrder = {
        "woSrvNounsCd",
        "woSrvNounsTx"
})
public class WOSrvNounsTypeRecordType {

    @XmlElement(name = "WOSrvNounsCd", required = true)
    public Integer woSrvNounsCd;
    @XmlElement(name = "WOSrvNounsTx", required = true)
    public String woSrvNounsTx;
}
