package logicole.common.datamodels.maintenance.procedure;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CloneMaintenanceProcedure {
    public String id;
    public boolean isProcedureAgencyLevel;
    public OrganizationRef currentUserNodeRef;
    public Integer userLevel;
}
