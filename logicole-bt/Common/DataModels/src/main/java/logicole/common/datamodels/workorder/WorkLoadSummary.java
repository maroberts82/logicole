package logicole.common.datamodels.workorder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.asset.schedule.ScheduleBusinessContact;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.workflow.WorkflowState;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class WorkLoadSummary extends PersistedEntity {
    @LcJsonFormatDate
    public Date estimatedStartDate;
    public boolean isDeferred;
    public boolean isSectionInspection;
    public List<AssetRef> assetRefs = new ArrayList<>();
    public AssetGroupRef assetGroupRef;
    public CostSummary estimatedCostSummary = new CostSummary();
    public Float totalEstimatedLaborHours;
    public ScheduleBusinessContact scheduleBusinessContact;
    public SiteRef siteRef;
    public MaintenanceProcedureRef maintenanceProcedureRef;
    public String scheduleType;
    public WorkflowState workflowState;
    public FacilityRef facilityRef;
    public ScheduleRef scheduleRef;
    public String workOrderNumber;
}
