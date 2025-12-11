package logicole.gateway.services.realpropertyproject.formbuilder;

import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.realpropertyproject.DaForm4283Form;
import logicole.common.datamodels.realpropertyproject.Requirement;

import javax.enterprise.context.ApplicationScoped;
import java.util.ArrayList;

@ApplicationScoped
public class DaForm4283FormBuilder extends RequirementFormBuilder<DaForm4283Form> {

    public DaForm4283Form buildReport(Requirement requirement, Installation installation) {
        validateRequirement(requirement);
        DaForm4283Form form = new DaForm4283Form();
        populateRequirementDetails(form, requirement);
        populateLocation(form, requirement);

        if (installation != null && installation.name != null) {
            form.installation = installation.name;
            int endIndex = Math.min(form.installation.length(), 8);
            form.installationAbbreviation = form.installation.substring(0, endIndex);
        }

        if (requirement.programFiscalYear != null && !requirement.programFiscalYear.isBlank() && requirement.programFiscalYear.length() >= 4) {
            form.fundingFiscalYear = requirement.programFiscalYear.substring(requirement.programFiscalYear.length() - 2);
        }

        populateRequesterInformation(form, requirement);

        return form;
    }

    @Override
    protected void populateRequirementDetails(DaForm4283Form form, Requirement requirement) {
        super.populateRequirementDetails(form, requirement);
        form.formTitle = "DA FORM 4283";
        populateDescriptionAndJustification(form, requirement);
        populateRemarks(form, requirement);
    }

    @Override
    protected void populateLocation(DaForm4283Form form, Requirement requirement) {
        super.populateLocation(form, requirement);
        form.facilityNumbers = new ArrayList<>();
        form.facilityNumbers.addAll(populateFacility(requirement, FacilityFormat.NUMBER));
    }
}
