package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

/*
    NOTE: The XmlType name is misspelled and must remain that way because of the XSD and external sources.
 */
@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MfrDivisonRecordType", propOrder = {
        "mfrDivSerial",
        "manufOrgSerial",
        "mfrDivNameTx",
        "mfrDivDelInd",
        "mfrDivCorpInd",
        "manufOrgName"
})
public class MfrDivisionRecordType {

    @XmlElement(name = "MfrDivSerial", required = true)
    public Long mfrDivSerial;
    @XmlElement(name = "ManufOrgSerial", required = true)
    public Long manufOrgSerial;
    @XmlElement(name = "MfrDivNameTx", required = true)
    public String mfrDivNameTx;
    @XmlElement(name = "MfrDivDelInd")
    public String mfrDivDelInd;
    @XmlElement(name = "MfrDivCorpInd", defaultValue = "N")
    public String mfrDivCorpInd;
    @XmlElement(name = "ManufOrgName")
    public String manufOrgName;
}
