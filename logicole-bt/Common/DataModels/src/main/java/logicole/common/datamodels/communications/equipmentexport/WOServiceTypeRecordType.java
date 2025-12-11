package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WOServiceTypeRecordType", propOrder = {
        "woServiceCd",
        "woServiceTx",
        "woSvcSchdVrbCd"
})
public class WOServiceTypeRecordType {

    @XmlElement(name = "WOServiceCd", required = true)
    public Integer woServiceCd;
    @XmlElement(name = "WOServiceTx", required = true)
    public String woServiceTx;
    @XmlElement(name = "WOSvcSchdVrbCd")
    public String woSvcSchdVrbCd;
}
