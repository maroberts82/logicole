package logicole.common.datamodels.workorder;

import java.util.ArrayList;
import java.util.List;

public class WorkOrderForm {
    public String formTitle;
    public String workOrderNumber;
    public String subject;
    public String description;
    public String requestDate;
    public String requestTime;
    public String classification;
    public String priorityGroup;
    public String confirmationNumber;
    public String status;
    public String requesterName;
    public String requesterPhone;
    public String requesterDepartment;
    public String requesterService;
    public String foundDuringPm;
    public String organization;
    public String installation;
    public String site;
    public String facility;
    public String otherLocation;
    public String roomNumbers;
    public String estimatedStartDate;
    public String estimatedCompletionDate;
    public List<ReportAssignment> assignments = new ArrayList<>();
    public List<ReportAction> actions = new ArrayList<>();
    public List<ReportPart> parts = new ArrayList<>();
    public String descriptionAndJustification;
    public String remarks;
}
