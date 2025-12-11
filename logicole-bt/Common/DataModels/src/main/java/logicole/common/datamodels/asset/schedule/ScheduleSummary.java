package logicole.common.datamodels.asset.schedule;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.management.AssetGroupRef;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.general.recurrence.Recurrence;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ScheduleSummary extends PersistedEntity {
    public String scheduleIdentifier;
    public AssetGroupRef assetGroupRef;
    public List<AssetRef> assetRefs;
    public MaintenanceProcedureRef maintenanceProcedureRef;
    public boolean isQualityAssuranceRequired;
    public boolean isQualityControlRequired;
    @LcJsonFormatDate
    public Date startDate;
    @LcJsonFormatDate
    public Date endDate;
    public Recurrence recurrence;
    public ScheduleBusinessContact scheduleBusinessContact;
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public String dmlssSafetyRequirementIdentifier;
    @JsonIgnore
    public OrganizationRef managedByOrganizationRef; // We need this field for elastic search criteria, but don't need to show it in the UI
}
