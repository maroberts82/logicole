package logicole.common.datamodels.equipment.request;

import logicole.common.datamodels.organization.OrganizationRef;

import java.util.List;
import java.util.Map;

public class EquipmentRequestMoveData {
    public String runName;
    public String workflowDefinitionId;
    public OrganizationRef submittingOrganizationRef;
    public Map<Integer, OrganizationRef> organizationRefMap;
}
