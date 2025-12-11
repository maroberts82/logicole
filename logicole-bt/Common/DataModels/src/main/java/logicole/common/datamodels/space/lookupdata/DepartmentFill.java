package logicole.common.datamodels.space.lookupdata;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value = JsonInclude.Include.NON_EMPTY)
public class DepartmentFill {
    public SiteRef siteRef;
    public String departmentId;
    public String departmentName;
    public String spaceFillColor;
    public EFillPattern spaceFillPattern;
    public OrganizationRef managedByNodeRef = new OrganizationRef();
}
