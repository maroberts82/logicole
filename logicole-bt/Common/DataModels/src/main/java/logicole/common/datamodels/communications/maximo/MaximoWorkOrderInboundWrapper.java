package logicole.common.datamodels.communications.maximo;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.organization.OrganizationRef;

@JsonIgnoreProperties(ignoreUnknown = true)
public class MaximoWorkOrderInboundWrapper {
    public MaximoDocument maximoWorkOrder;
    public OrganizationRef owningOrgRef = new OrganizationRef();
    public String userId;
}
