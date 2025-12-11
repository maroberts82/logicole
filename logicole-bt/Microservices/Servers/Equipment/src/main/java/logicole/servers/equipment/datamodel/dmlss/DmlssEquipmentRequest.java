package logicole.servers.equipment.datamodel.dmlss;

import com.fasterxml.jackson.annotation.JsonFormat;
import logicole.common.general.constants.DateAndTime;

import java.io.Serializable;
import java.util.Date;

public class DmlssEquipmentRequest implements Serializable {
    private static final long serialVersionUID = 1L;
    public String id;
    public Boolean itemIdProvided;
    public String updatedBy;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.TECH_DATE_TIME_PATTERN)
    public Date updatedDate;
    public Float totalOtherCost;
    public Float totalRequisitionCost;
    public DmlssCatalogItem catalogItem = new DmlssCatalogItem();
    public DmlssRequestInformation requestInformation;
    public DmlssMaintenanceInformation maintenanceInformation;
    public DmlssFacilityInformation facilityInformation = new DmlssFacilityInformation();
    public DmlssSafetyInformation safetyInformation = new DmlssSafetyInformation();
    public DmlssTechnologyInformation technologyInformation = new DmlssTechnologyInformation();

    // TODO: Check to see if DMLSS is expecting these....
    //    public List<AttachmentDO> attachments = new ArrayList<>();
    //    public WorkflowProcessingDO wfProcessing;
    //    public List<NoteDO> notes = new ArrayList<>();
}