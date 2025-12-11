package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.workorder.DaForm4283Form;
import logicole.common.datamodels.workorder.WorkOrder;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class DaForm4283FormBuilder extends WorkOrderFormBuilder<DaForm4283Form> {

    public DaForm4283Form buildReport(WorkOrder workOrder, Installation installation) {
        validate(workOrder);
        DaForm4283Form form = new DaForm4283Form();
        populateWorkOrderDetails(form, workOrder);
        populateLocation(form, workOrder);

        if (installation != null && installation.name != null) {
            form.installation = installation.name;
            int endIndex = form.installation.length() > 8 ? 8 : form.installation.length();
            form.installationAbbreviation = form.installation.substring(0, endIndex);
        }

        if (workOrder.fundingFiscalYear != null) {
            form.fundingFiscalYear = workOrder.fundingFiscalYear.substring(workOrder.fundingFiscalYear.length() - 2);
        }

        if (workOrder.facilityRef != null && workOrder.facilityRef.facilityNumber != null) {
            form.facilityNumber = workOrder.facilityRef.facilityNumber;
        }

        populateRequesterInformation(form, workOrder);

        return form;
    }

    @Override
    protected void populateWorkOrderDetails(DaForm4283Form form, WorkOrder workOrder) {
        super.populateWorkOrderDetails(form, workOrder);
        form.formTitle = "DA FORM 4283";
        populateDescriptionAndJustification(form, workOrder);
        populateRemarks(form, workOrder);
    }
}
