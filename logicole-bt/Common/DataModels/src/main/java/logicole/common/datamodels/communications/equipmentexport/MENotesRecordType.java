package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MENotesRecordType", propOrder = {
        "meid",
        "meNotesID",
        "meNotesDate",
        "meNotesText",
        "meNoteAuthrNm",
        "meNotesTypeCd"
})
public class MENotesRecordType {

    @XmlElement(name = "MEID", required = true)
    public Long meid;
    @XmlElement(name = "MENotesID", required = true)
    public Long meNotesID;
    @XmlElement(name = "MENotesDate")
    @XmlSchemaType(name = "dateTime")
    public String meNotesDate;
    @XmlElement(name = "MENotesText")
    public String meNotesText;
    @XmlElement(name = "MENoteAuthrNm")
    public String meNoteAuthrNm;
    @XmlElement(name = "MENotesTypeCd", required = true)
    public String meNotesTypeCd;
}
