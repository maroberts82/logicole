package logicole.common.datamodels.space.cobie;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

public class COBieExportRequest {
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public OrganizationRef managedByNodeRef;
    public Boolean exportTemplateOnly;
    public String tempDirectory;
}
