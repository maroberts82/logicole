package logicole.common.datamodels.maintenance.technician;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.maintenance.team.MaintenanceTeamRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class TechnicianTeamAssignment extends PersistedEntity {
    public TechnicianRef technicianRef;
    public MaintenanceTeamRef maintenanceTeamRef;
    @LcJsonFormatDate
    public Date dateAssigned;
    public boolean isTeamLead;
    public boolean isPrimaryAssignment;
}
