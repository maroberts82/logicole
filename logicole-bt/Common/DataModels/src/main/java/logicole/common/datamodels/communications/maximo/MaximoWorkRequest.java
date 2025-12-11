package logicole.common.datamodels.communications.maximo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaximoWorkRequest extends PersistedEntity {
    public MaximoDocInfo docInfo;
    public String workReqNum;
    public String workOrder;
    public String subject;
    public String workReqDesc;
    public String facilityNum;
    public String rpuid;
    public String installName;
    public String rpieIndexNum;
    public String localRoomNum;
    public String otherWorkLoc;
    public String eorCode;
    public MonetaryValue estEqCost;
    public MonetaryValue estLabCost;
    public MonetaryValue estMatCost;
    public Date reqCompleteDate;
    public String workType;
    public Short woPriority;
    public String leadcraft;
    public String failureCode;
    public String workReqStat;
    public Date statusChangeDate;
    public String actionText;
    public Date estCompleteDate;      // according to Mari Cay Jacobs, estComplete is a date (yyyy-MMM-dd) but she thinks it is never generated either outbound or inbound
    public Date estStartDate;
    public Date requestDate;
    public String requesterName;
    public String requesterPhone;
    public Date completionDate;
    public String completionTime;
    public String assignmentOrg;
    public String closeoutReason;
    public String specialtyShop;
    public String classType;
    public String priorityGroup;
    public List<MaximoWorkPerformed> workPerformedList = new ArrayList<>();
}
