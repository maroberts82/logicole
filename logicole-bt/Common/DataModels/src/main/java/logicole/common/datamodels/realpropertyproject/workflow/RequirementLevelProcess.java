package logicole.common.datamodels.realpropertyproject.workflow;

import java.util.ArrayList;
import java.util.List;

import logicole.common.datamodels.organization.OrganizationRef;

public class RequirementLevelProcess {
    public String stepName;
    public OrganizationRef organizationRef;

    public List<RequirementReview> reviews = new ArrayList<>();
}
