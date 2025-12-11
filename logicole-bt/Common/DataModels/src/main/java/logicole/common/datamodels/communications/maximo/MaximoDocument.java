package logicole.common.datamodels.communications.maximo;

import javax.xml.bind.annotation.*;
import java.math.BigDecimal;
import java.util.List;

// NOTE: This class doesn't use MonetaryValue because when it is deserialized as the XML comes into the
// REST API, the MonetaryValue() constructor is called which always gives a value of 0.00. BigDecimal is used in
// order to get the cost values coming from MAXIMO to translate correctly. TODO update MonetaryValue class to handle
// the XML deserialization and serialization correctly.

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "docInfo",
        "workRequest"
})
@XmlRootElement(name = "ROOT")
public class MaximoDocument {

    @XmlElement(name = "DOCINFO", required = true)
    public MaximoDocument.DOCINFO docInfo;
    @XmlElement(name = "WORKREQUEST", required = true)
    public MaximoDocument.WORKREQUEST workRequest;
    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "action",
            "version",
            "timestamp",
            "source",
            "senderName",
            "feedbackEmail",
            "changeBy"
    })
    public static class DOCINFO {

        @XmlElement(name = "ACTION")
        public String action;
        @XmlElement(name = "VERSION")
        public String version;
        @XmlElement(name = "TIMESTAMP")
        public String timestamp;
        @XmlElement(name = "SOURCE")
        public String source;
        @XmlElement(name = "SENDERNAME")
        public String senderName;
        @XmlElement(name = "FEEDBACKEMAIL")
        public String feedbackEmail;
        @XmlElement(name = "CHANGEBY")
        public String changeBy;
    }


    @XmlAccessorType(XmlAccessType.FIELD)
    @XmlType(name = "", propOrder = {
            "workReqNum",
            "workOrder",
            "subject",
            "workReqDesc",
            "facilityNum",
            "rpuid",
            "installName",
            "rpieIndexNum",
            "localRoomNum",
            "otherWorkLoc",
            "eorCode",
            "estEqCost",
            "estLabCost",
            "estMatCost",
            "reqCompleteDate",
            "workType",
            "woPriority",
            "leadcraft",
            "failureCode",
            "workReqStat",
            "statusChangeDate",
            "actionText",
            "estComplete",
            "estStartDate",
            "requestDate",
            "requesterName",
            "requesterPhone",
            "completionDate",
            "completionTime",
            "assignmentOrg",
            "closeoutReason",
            "specialtyShop",
            "classType",
            "priorityGroup",
            "workPerformed"
    })
    public static class WORKREQUEST {

        @XmlElement(name = "WORKREQNUM")
        public String workReqNum;
        @XmlElement(name = "WORKORDER")
        public String workOrder;
        @XmlElement(name = "SUBJECT")
        public String subject;
        @XmlElement(name = "WORKREQDESC")
        public String workReqDesc;
        @XmlElement(name = "FACILITYNUM")
        public String facilityNum;
        @XmlElement(name = "RPUID")
        public String rpuid;
        @XmlElement(name = "INSTALLNAME")
        public String installName;
        @XmlElement(name = "RPIEINDEXNUM")
        public String rpieIndexNum;
        @XmlElement(name = "LOCALROOMNUM")
        public String localRoomNum;
        @XmlElement(name = "OTHERWORKLOC")
        public String otherWorkLoc;
        @XmlElement(name = "EORCODE")
        public String eorCode;
        @XmlElement(name = "ESTEQCOST")
        public BigDecimal estEqCost;
        @XmlElement(name = "ESTLABCOST")
        public BigDecimal estLabCost;
        @XmlElement(name = "ESTMATCOST")
        public BigDecimal estMatCost;
        @XmlElement(name = "REQCOMPLETEDATE")
        public String reqCompleteDate;
        @XmlElement(name = "WORKTYPE")
        public String workType;
        @XmlElement(name = "WOPRIORITY")
        @XmlSchemaType(name = "unsignedByte")
        public Short woPriority;
        @XmlElement(name = "LEADCRAFT")
        public String leadcraft;
        @XmlElement(name = "FAILURECODE")
        public String failureCode;
        @XmlElement(name = "WORKREQSTAT")
        public String workReqStat;
        @XmlElement(name = "STATUSCHANGEDATE")
        public String statusChangeDate;
        @XmlElement(name = "ACTIONTEXT")
        public String actionText;
        @XmlElement(name = "ESTCOMPLETE")
        public String estComplete;
        @XmlElement(name = "ESTSTARTDATE")
        public String estStartDate;
        @XmlElement(name = "REQUESTDATE")
        public String requestDate;
        @XmlElement(name = "REQUESTERNAME")
        public String requesterName;
        @XmlElement(name = "REQUESTERPHONE")
        public String requesterPhone;
        @XmlElement(name = "COMPLETIONDATE")
        public String completionDate;
        @XmlElement(name = "COMPLETIONTIME")
        public String completionTime;
        @XmlElement(name = "ASSIGNMENTORG")
        public String assignmentOrg;
        @XmlElement(name = "CLOSEOUTREASON")
        public String closeoutReason;
        @XmlElement(name = "SPECIALTYSHOP")
        public String specialtyShop;
        @XmlElement(name = "CLASSTYPE")
        public String classType;
        @XmlElement(name = "PRIORITYGROUP")
        public String priorityGroup;
        @XmlElement(name = "WORKPERFORMED")
        public List<MaximoDocument.WORKREQUEST.WORKPERFORMED> workPerformed;


        @XmlAccessorType(XmlAccessType.FIELD)
        @XmlType(name = "", propOrder = {
                "actEqCost",
                "actLabCost",
                "actMatCost",
                "eorCode",
                "hoursSpent",
                "leadcraft",
                "performedService",
                "performedServiceDate",
                "rpieIndexNum"
        })
        public static class WORKPERFORMED {

            @XmlElement(name = "ACTEQCOST")
            public BigDecimal actEqCost;
            @XmlElement(name = "ACTLABCOST")
            public BigDecimal actLabCost;
            @XmlElement(name = "ACTMATCOST")
            public BigDecimal actMatCost;
            @XmlElement(name = "EORCODE")
            public String eorCode;
            @XmlElement(name = "HOURSSPENT")
            public Float hoursSpent;
            @XmlElement(name = "LEADCRAFT")
            public String leadcraft;
            @XmlElement(name = "PERFORMEDSERVICE")
            public String performedService;
            @XmlElement(name = "PERFSRVDATE")
            public String performedServiceDate;
            @XmlElement(name = "RPIEINDEXNUM")
            public String rpieIndexNum;
        }
    }
}