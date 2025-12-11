package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.realproperty.SiteRef;
import logicole.common.datamodels.realproperty.facility.FacilityRef;
import logicole.common.datamodels.realproperty.lookupdata.facility.FacilityTypeRef;

public class RequirementHeader {
    public String id;
    public String requirementNumber;
    public String dmlssRequirementNumber;
    public String title;
    public FacilityRef facilityRef;
    public SiteRef siteRef;
    public String interimFacilityNumber;
    public FacilityTypeRef facilityTypeRef;
    public Boolean clearAssets = false;
    public Boolean isPackageInd = false;

    public OrganizationRef managedByNodeRef;
}
