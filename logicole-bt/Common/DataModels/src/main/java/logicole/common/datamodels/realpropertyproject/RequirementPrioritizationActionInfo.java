package logicole.common.datamodels.realpropertyproject;

import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.organization.OrganizationTypeRef;

import java.util.List;

public class RequirementPrioritizationActionInfo {
    public OrganizationTypeRef nodeTypeRef;
    public OrganizationRef currentNodeRef;
    public String programFiscalYear;
    public List<RequirementPrioritization> requirementPrioritization;
    public List<String> siteIds;
}
