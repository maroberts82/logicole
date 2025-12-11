package logicole.common.datamodels.space.cobie;

import logicole.common.datamodels.Attachment;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;

public class COBieImportRequest {
    public SiteRef siteRef;
    public FacilityRef facilityRef;
    public OrganizationRef managedByNodeRef;
    public Attachment importFile;
}
