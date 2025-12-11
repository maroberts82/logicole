package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MaintDataRecordType", propOrder = {
        "meid",
        "miTypeCode",
        "mdDueDt",
        "mdLastSvcDt"
})
public class MaintDataRecordType {

    @XmlElement(name = "MEID", required = true)
    public Long meid;
    @XmlElement(name = "MITypeCode")
    @XmlSchemaType(name = "unsignedShort")
    public Integer miTypeCode;
    @XmlElement(name = "MDDueDt")
    @XmlSchemaType(name = "dateTime")
    public String mdDueDt;
    @XmlElement(name = "MDLastSvcDt")
    @XmlSchemaType(name = "dateTime")
    public String mdLastSvcDt;
}
