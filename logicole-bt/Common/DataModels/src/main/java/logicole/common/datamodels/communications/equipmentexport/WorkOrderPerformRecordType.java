package logicole.common.datamodels.communications.equipmentexport;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WorkOrderPerformRecordType", propOrder = {
        "woPerformID",
        "woTypeCd",
        "woServiceCd",
        "woSrvNounsCd",
        "workOrderID",
        "pocSerial",
        "wopDayRate",
        "wopDayHourQty",
        "woSrvResultCd",
        "wopDayDate",
        "woCategoryCd",
        "wopByOtherInd",
        "wopSysgenSvcInd"
})
public class WorkOrderPerformRecordType {

    @XmlElement(name = "WOPerformID", required = true)
    public Long woPerformID;
    @XmlElement(name = "WOTypeCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer woTypeCd;
    @XmlElement(name = "WOServiceCd")
    public Integer woServiceCd;
    @XmlElement(name = "WOSrvNounsCd")
    public Integer woSrvNounsCd;
    @XmlElement(name = "WorkOrderID", required = true)
    public Long workOrderID;
    @XmlElement(name = "POCSerial")
    public Long pocSerial;
    @XmlElement(name = "WOPDayRate")
    public MonetaryValue wopDayRate;
    @XmlElement(name = "WOPDayHourQty")
    public Float wopDayHourQty;
    @XmlElement(name = "WOSrvResultCd")
    public String woSrvResultCd;
    @XmlElement(name = "WOPDayDate")
    @XmlSchemaType(name = "dateTime")
    public String wopDayDate;
    @XmlElement(name = "WOCategoryCd", required = true)
    public String woCategoryCd;
    @XmlElement(name = "WOPByOtherInd", required = true)
    public String wopByOtherInd;
    @XmlElement(name = "WOPSysgenSvcInd")
    public String wopSysgenSvcInd;
}
