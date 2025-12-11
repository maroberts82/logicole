package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedure;
import logicole.common.datamodels.asset.management.Assessment;
import logicole.common.datamodels.asset.management.Asset;
import logicole.common.datamodels.asset.management.Specification;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.workorder.PreventativeMaintenanceWorkOrderForm;
import logicole.common.datamodels.workorder.ReportEquipment;
import logicole.common.datamodels.workorder.ReportEquipmentSpecification;
import logicole.common.datamodels.workorder.ReportSchedule;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderReport;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class PreventativeMaintenanceWorkOrderFormBuilder extends WorkOrderFormBuilder<PreventativeMaintenanceWorkOrderForm> {

    @Inject
    private DateUtil dateUtil;

    public PreventativeMaintenanceWorkOrderForm buildReport(WorkOrder workOrder, Schedule schedule, MaintenanceProcedure procedure, List<Asset> assets, List<WorkOrder> associateWorkOrders, WorkOrderReport workOrderReport) {
        validate(workOrder);
        PreventativeMaintenanceWorkOrderForm form = new PreventativeMaintenanceWorkOrderForm();

        populateWorkOrderDetails(form, workOrder);
        populateEstimatedDates(form, workOrder);
        populateLocation(form, workOrder);
        populateRequesterInformation(form, workOrder);
        populateScheduleDetails(form, schedule);
        populateAssignments(form, workOrder);
        populateEquipment(form, assets, workOrderReport);
        populateParts(form, workOrder);
        populateUnscheduledWorkOrders(form, associateWorkOrders);

        if (workOrderReport.isWithPassFail) {
            populateSafetyPrecautions(form, procedure);
        }

        if (workOrderReport.isWithActions) {
            populateActions(form, workOrder);
        }

        form.workOrderReport = workOrderReport;
        return form;
    }

    @Override
    protected void populateWorkOrderDetails(PreventativeMaintenanceWorkOrderForm form, WorkOrder workOrder) {
        super.populateWorkOrderDetails(form, workOrder);
        form.formTitle = "PREVENTATIVE MAINTENANCE WORK ORDER FORM";
    }

    private void populateScheduleDetails(PreventativeMaintenanceWorkOrderForm form, Schedule schedule) {
        if (schedule != null) {
            ReportSchedule reportSchedule = new ReportSchedule();
            reportSchedule.scheduleIdentifier = schedule.scheduleIdentifier;

            if (schedule.maintenanceProcedureRef != null && schedule.maintenanceProcedureRef.frequencyRef != null) {
                reportSchedule.frequency = schedule.maintenanceProcedureRef.frequencyRef.name;
            }

            form.schedule = reportSchedule;
        }
    }

    private void populateSafetyPrecautions(PreventativeMaintenanceWorkOrderForm form, MaintenanceProcedure procedure) {
        if (procedure != null && procedure.safetyPrecautions != null) {
            form.safetyPrecautions = procedure.safetyPrecautions;
        }
    }

    private void populateEquipment(PreventativeMaintenanceWorkOrderForm form, List<Asset> assets, WorkOrderReport workOrderReport) {
        ArrayList<ReportEquipment> reportEquipment = new ArrayList<>();
        StringBuilder nomenclatures = new StringBuilder(100);

        if (assets != null && !assets.isEmpty()) {
            form.totalEquipment = assets.size();

            for (Asset asset : assets) {
                if (nomenclatures.length() > 0) {
                    if (nomenclatures.indexOf(asset.nomenclatureRef.nomenclatureCode) < 0) {
                        nomenclatures.append(asset.nomenclatureRef.nomenclatureCode).append(" - ").append(asset.nomenclatureRef.nomenclatureText);
                        nomenclatures.append(", ");
                    }
                } else {
                    nomenclatures.append(asset.nomenclatureRef.nomenclatureCode).append(" - ").append(asset.nomenclatureRef.nomenclatureText);
                    nomenclatures.append(", ");
                }
                reportEquipment.addAll(createReportEquipment(asset, workOrderReport));
            }

            form.nomenclatures = nomenclatures.toString();
            form.nomenclatures = form.nomenclatures.substring(0, form.nomenclatures.length() - 2);
        }

        form.equipment = reportEquipment;
    }

    private List<ReportEquipment> createReportEquipment(Asset asset, WorkOrderReport workOrderReport) {
        List<ReportEquipment> reportEquipmentList = new ArrayList<>();

        if (workOrderReport.isWithSpecifications
                && asset.features.specifications != null && !asset.features.specifications.isEmpty()) {
            int totalSpecifications = asset.features.specifications.size();

            for (int i = 0; i < asset.features.specifications.size(); i++) {
                Specification specification = asset.features.specifications.get(i);
                ReportEquipment reportEquipment = new ReportEquipment();
                populateReportEquipment(asset, reportEquipment);
                reportEquipment.specification = createSpecification(specification);

                if (i == 0) {
                    reportEquipment.totalSpecifications = totalSpecifications;
                }

                reportEquipmentList.add(reportEquipment);
            }
        } else {
            ReportEquipment reportEquipment = new ReportEquipment();
            populateReportEquipment(asset, reportEquipment);
            reportEquipmentList.add(reportEquipment);
        }

        return reportEquipmentList;
    }

    private void populateReportEquipment(Asset asset, ReportEquipment reportEquipment) {
        if (asset.identifier != null) {
            reportEquipment.identifier = asset.identifier;
        }

        if (asset.locationInformation != null && asset.locationInformation.otherLocation != null) {
            reportEquipment.otherLocation = asset.locationInformation.otherLocation;
        }

        if (asset.additionalInformation != null && asset.additionalInformation.riskFactor != null) {
            reportEquipment.riskFactor = asset.additionalInformation.riskFactor.displayText;
        }

        if (asset.locationInformation != null && asset.locationInformation.spaceRef != null) {
            reportEquipment.roomNumber = asset.locationInformation.spaceRef.identifier;
        }

        if (asset.realPropertyAsset != null && asset.realPropertyAsset.manufacturerBusinessContactRef != null) {
            reportEquipment.manufacturer = asset.realPropertyAsset.manufacturerBusinessContactRef.name;
        }

        if (asset.realPropertyAsset != null) {
            reportEquipment.modelNumber = asset.realPropertyAsset.modelNumber;
            reportEquipment.serialNumber = asset.realPropertyAsset.serialNumber;
        }

        populateEquipmentCondition(asset, reportEquipment);
    }

    private void populateEquipmentCondition(Asset asset, ReportEquipment reportEquipment) {
        if (asset.conditionInformation != null && asset.conditionInformation.assessments != null
                && !asset.conditionInformation.assessments.isEmpty()) {
            Assessment lastAssessment = asset.conditionInformation.assessments.get(asset.conditionInformation.assessments.size() - 1);
            reportEquipment.condition = lastAssessment.condition.displayText;
        }

        if (asset.conditionInformation == null || asset.conditionInformation.installDate == null) {
            reportEquipment.serviceLifeRemaining = "No Install Date";
        } else if (asset.conditionInformation.lifeExpectancyInYears != null) {
            reportEquipment.serviceLifeRemaining = getLifeRemainingInYears(asset);
        } else {
            reportEquipment.serviceLifeRemaining = "0";
        }

        if (asset.realPropertyAsset != null && asset.realPropertyAsset.rpssEngineeringId != null) {
            reportEquipment.engineeringId = asset.realPropertyAsset.rpssEngineeringId;
        }
    }

    private String getLifeRemainingInYears(Asset asset) {
        Integer age = getEquipmentAge(asset);
        int lifeRemaining = 0;
        if (asset.conditionInformation != null && asset.conditionInformation.lifeExpectancyInYears != null) {
            lifeRemaining = Math.max(0,
                    asset.conditionInformation.lifeExpectancyInYears - age);
        }
        return String.valueOf(lifeRemaining);
    }

    private Integer getEquipmentAge(Asset asset) {
        int age = 0;
        if (asset.conditionInformation != null && asset.conditionInformation.installDate != null) {
            age = Math.max(0,
                    dateUtil.getYearsBetween(asset.conditionInformation.installDate, new Date()));
        }
        return age;
    }

    private ReportEquipmentSpecification createSpecification(Specification specification) {
        ReportEquipmentSpecification reportEquipmentSpecification = new ReportEquipmentSpecification();
        reportEquipmentSpecification.specificationUnit = specification.specificationUnit;
        reportEquipmentSpecification.specificationValue = specification.specificationValue;
        return reportEquipmentSpecification;
    }

    private void populateUnscheduledWorkOrders(PreventativeMaintenanceWorkOrderForm report, List<WorkOrder> associateWorkOrders) {
        if (associateWorkOrders != null && !associateWorkOrders.isEmpty()) {
            StringBuilder unscheduledWorkOrders = new StringBuilder(100);

            for (WorkOrder associateWorkOrder : associateWorkOrders) {
                unscheduledWorkOrders.append(associateWorkOrder.scheduleRef != null ? associateWorkOrder.workOrderNumber : "");
                unscheduledWorkOrders.append(", ");
            }

            report.unscheduledWorkOrders = unscheduledWorkOrders.toString();
            report.unscheduledWorkOrders = report.unscheduledWorkOrders.substring(0, report.unscheduledWorkOrders.length() - 2);
        }
    }

    private void populateEstimatedDates(PreventativeMaintenanceWorkOrderForm report, WorkOrder workOrder) {
        if (workOrder.estimatedStartDate != null) {
            report.estimatedStartDate = formatDate(workOrder.estimatedStartDate);
        }
        if (workOrder.estimatedCompletionDate != null) {
            report.estimatedCompletionDate = formatDate(workOrder.estimatedCompletionDate);
        }
    }
}
