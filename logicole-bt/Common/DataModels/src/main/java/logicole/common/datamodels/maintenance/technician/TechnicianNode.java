package logicole.common.datamodels.maintenance.technician;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

public class TechnicianNode {
    public OrganizationRef nodeRef;
    @LcJsonFormatDate
    public Date arrivalDate;
    @LcJsonFormatDate
    public Date departureDate;
    public boolean isPrimary;
    public boolean isActive = true;
    // TODO public List<MaintenanceActivityRef> maintenanceActivityRefs;

}
