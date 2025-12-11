package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MaintenancePlanType", propOrder = {
        "mpId",
        "manufOrgSerial",
        "deviceClsCode",
        "deviceCd",
        "meId",
        "mpCentrlMgCd",
        "manufMdlSerId",
        "procedureId",
        "procRevisionId",
        "mpMaintRespbCd",
        "maSerial",
        "deleteInd",
        "mpRevisionDate",
        "localProcedureId",
        "localProcRvsnID",
        "maintenanceIntervals"
})
public class MaintenancePlanType {

    @XmlElement(name = "MPId", required = true)
    public Long mpId;
    @XmlElement(name = "ManufOrgSerial")
    public Long manufOrgSerial;
    @XmlElement(name = "DeviceClsCode", required = true)
    public String deviceClsCode;
    @XmlElement(name = "DeviceCd", required = true)
    public String deviceCd;
    @XmlElement(name = "MEId")
    public String meId;
    @XmlElement(name = "MPCentrlMgCd", required = true)
    public String mpCentrlMgCd;
    @XmlElement(name = "ManufMdlSerId")
    public Long manufMdlSerId;
    @XmlElement(name = "ProcedureId")
    public String procedureId;
    @XmlElement(name = "ProcRevisionId")
    @XmlSchemaType(name = "nonNegativeInteger")
    public Integer procRevisionId;
    @XmlElement(name = "MPMaintRespbCd", required = true)
    public String mpMaintRespbCd;
    @XmlElement(name = "MASerial")
    public Long maSerial;
    @XmlElement(name = "DeleteInd", required = true)
    public String deleteInd;
    @XmlElement(name = "MPRevisionDate")
    @XmlSchemaType(name = "dateTime")
    public String mpRevisionDate;
    @XmlElement(name = "LocalProcedureId")
    public String localProcedureId;
    @XmlElement(name = "LocalProcRvsnID")
    @XmlSchemaType(name = "nonNegativeInteger")
    public Integer localProcRvsnID;
    @XmlElement(name = "MaintenanceIntervals", required = true)
    public MaintenancePlanType.MaintenanceIntervals maintenanceIntervals;


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "maintenanceIntrvl"
    })
    public static class MaintenanceIntervals {

        @XmlElement(name = "MaintenanceIntrvl", required = true)
        public MaintenancePlanType.MaintenanceIntervals.MaintenanceIntrvl maintenanceIntrvl;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "row"
        })
        public static class MaintenanceIntrvl {

            @XmlElement(name = "ROW")
            public List<MaintenanceIntrvlType> row;
            @XmlAttribute(name = "count")
            @XmlSchemaType(name = "nonNegativeInteger")
            public Integer count;
        }
    }
}