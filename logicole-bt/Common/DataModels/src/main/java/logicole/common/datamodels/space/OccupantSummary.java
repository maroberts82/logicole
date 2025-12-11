package logicole.common.datamodels.space;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.space.lookupdata.EFillPattern;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(value=JsonInclude.Include.NON_EMPTY)
public class OccupantSummary {
	public String occupantId;
	public String customerId;
	public String customerName;
	public String departmentId;
	public String departmentName;
	public String meprsCode;
	public String officeSymbol;

	public String spaceFillColor;
	public EFillPattern spaceFillPattern;

    public Double sharedSpace;          // Shared %
    public Double sharedRoomSize;

	public Boolean isPrimary;
	public Boolean isActive;

	public SiteRef siteRef;

	public List<String> roomIdList;
	public OrganizationRef managedByNodeRef;

}
