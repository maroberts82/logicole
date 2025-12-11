package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PocRecordType", propOrder = {
        "pocSerial",
        "firstName",
        "lastName",
        "rankGrade",
        "title"
})
public class PocRecordType {

    @XmlElement(name = "POCSerial", required = true)
    public Long pocSerial;
    @XmlElement(name = "FirstName")
    public String firstName;
    @XmlElement(name = "LastName")
    public String lastName;
    @XmlElement(name = "RankGrade")
    public String rankGrade;
    @XmlElement(name = "Title")
    public String title;
}
