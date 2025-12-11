package logicole.gateway.services.workorder.formbuilder;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.realproperty.Installation;
import logicole.common.datamodels.report.EReportFormats;
import logicole.common.datamodels.report.EReportModules;
import logicole.common.datamodels.report.EReportNames;
import logicole.common.datamodels.report.ReportContainer;
import logicole.common.datamodels.workorder.ReportWorkLoadSummary;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;

import javax.enterprise.context.ApplicationScoped;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.TextStyle;
import java.util.*;

@ApplicationScoped
public class WorkLoadSummaryFormBuilder extends WorkOrderFormBuilder {

    public ReportContainer buildReport(List<WorkOrder> workOrders, Installation installation) {
        validate(workOrders);

        ReportContainer reportContainer = new ReportContainer();
        reportContainer.reportDir = EReportModules.WORK_ORDER.toString();
        reportContainer.reportName = EReportNames.WORK_LOAD_SUMMARY.toString();
        reportContainer.reportType = EReportFormats.PDF.toString();

        reportContainer.params.put("formTitle", "WORK LOAD SUMMARY");

        if (installation != null) {
            reportContainer.params.put("installation", installation.name);
        }

        reportContainer.params.put("workLoadSummaryList", populateMonths(workOrders));

        return reportContainer;
    }

    private void validate(List<WorkOrder> workOrders) {
        if (workOrders == null || workOrders.isEmpty()) {
            throw new ApplicationException("A list of work load summaries is required to generate the report.");
        }
    }

    private List<ReportWorkLoadSummary> populateMonths(List<WorkOrder> workOrders) {
        HashMap<String, List<WorkOrder>> reportMonthMap = new LinkedHashMap<>();
        Calendar calendar = Calendar.getInstance();
        workOrders.sort(Comparator.comparing(workOrder -> workOrder.estimatedStartDate));

        for (WorkOrder workOrder : workOrders) {
            Date scheduledDate = workOrder.estimatedStartDate;
            List<WorkOrder> reportMonth;

            if (scheduledDate != null) {
                LocalDate localDate = DateUtil.localDateFromDate(scheduledDate);
                calendar.setTime(scheduledDate);
                String month = localDate.getMonth().getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                reportMonth = reportMonthMap.computeIfAbsent(month, key -> new ArrayList<>());
                reportMonth.add(workOrder);
            }
        }

        return populateCalculations(reportMonthMap);
    }

    private List<ReportWorkLoadSummary> populateCalculations(HashMap<String, List<WorkOrder>> reportMonthMap) {
        List<ReportWorkLoadSummary> workLoadSummaryList = new ArrayList<>();
        ReportWorkLoadSummary total = new ReportWorkLoadSummary();
        ReportWorkLoadSummary lastWorkLoadSummary = null;
        total.totalCostCalculation = new MonetaryValue(0);

        for (Map.Entry<String, List<WorkOrder>> entry : reportMonthMap.entrySet()) {
            ReportWorkLoadSummary month = new ReportWorkLoadSummary();

            month.month = entry.getKey();
            month.totalCostCalculation = new MonetaryValue(0);

            for (WorkOrder workOrder : entry.getValue()) {
                if (workOrder.estimatedCostSummary != null && workOrder.estimatedCostSummary.total != null) {
                    month.totalCostCalculation = month.totalCostCalculation.add(workOrder.estimatedCostSummary.total);
                }

                if (workOrder.totalEstimatedLaborHours != null) {
                    month.totalLaborHoursCalculation += workOrder.totalEstimatedLaborHours;
                }

                month.totalCountCalculation++;

                lastWorkLoadSummary = createWorkLoadSummary(workOrder);
                lastWorkLoadSummary.month = month.month;
                workLoadSummaryList.add(lastWorkLoadSummary);
            }

            total.totalCostCalculation = total.totalCostCalculation.add(month.totalCostCalculation);
            total.totalLaborHoursCalculation += month.totalLaborHoursCalculation;
            total.totalCountCalculation += month.totalCountCalculation;

            if (lastWorkLoadSummary != null) {
                lastWorkLoadSummary.monthCost = month.totalCostCalculation.getUSCurrencyFormat();
                lastWorkLoadSummary.monthLaborHours = formatDecimal(month.totalLaborHoursCalculation);
                lastWorkLoadSummary.monthCount = String.valueOf(month.totalCountCalculation);
            }
        }

        if (lastWorkLoadSummary != null) {
            lastWorkLoadSummary.totalCost = total.totalCostCalculation.getUSCurrencyFormat();
            lastWorkLoadSummary.totalLaborHours = formatDecimal(total.totalLaborHoursCalculation);
            lastWorkLoadSummary.totalCount = String.valueOf(total.totalCountCalculation);
        }

        return workLoadSummaryList;
    }

    private String formatDecimal(float value) {
        DecimalFormat format = new DecimalFormat();
        format.setMinimumFractionDigits(2);
        return format.format(value);
    }

    private ReportWorkLoadSummary createWorkLoadSummary(WorkOrder workOrder) {
        ReportWorkLoadSummary workLoadSummary = new ReportWorkLoadSummary();

        if (workOrder.scheduleRef != null) {
            workLoadSummary.scheduleIdentifier = workOrder.scheduleRef.scheduleIdentifier;
        }

        populateProcedure(workLoadSummary, workOrder);
        populateBusinessContact(workLoadSummary, workOrder);
        populateEquipment(workLoadSummary, workOrder);

        if (workOrder.estimatedStartDate != null) {
            workLoadSummary.scheduledDate = formatDate(workOrder.estimatedStartDate);
        }

        if (workOrder.totalEstimatedLaborHours != null) {
            workLoadSummary.estimatedLaborHours = formatDecimal(workOrder.totalEstimatedLaborHours);
        } else {
            workLoadSummary.estimatedLaborHours = "0";
        }

        if (workOrder.estimatedCostSummary != null && workOrder.estimatedCostSummary.total != null) {
            workLoadSummary.estimatedCost = workOrder.estimatedCostSummary.total.getUSCurrencyFormat();
        } else {
            MonetaryValue estimatedCost = new MonetaryValue(0);
            workLoadSummary.estimatedCost = estimatedCost.getUSCurrencyFormat();
        }

        if (workOrder.siteRef != null) {
            workLoadSummary.site = workOrder.siteRef.name;
        }

        if (workOrder.facilityRef != null) {
            workLoadSummary.facility = workOrder.facilityRef.name;
        }

        workLoadSummary.defer = workOrder.isDeferred ? "Yes" : "No";
        workLoadSummary.sectionInspection = workOrder.isSectionInspection ? "Yes" : "No";
        return workLoadSummary;
    }

    private void populateProcedure(ReportWorkLoadSummary workLoadSummary, WorkOrder workOrder) {
        if (workOrder.maintenanceProcedureRef != null) {
            workLoadSummary.procedureIdentifier = workOrder.maintenanceProcedureRef.procedureIdentifier;
            workLoadSummary.scheduleType = workOrder.maintenanceProcedureRef.procedureType;
        }

        if (workOrder.maintenanceProcedureRef != null && workOrder.maintenanceProcedureRef.frequencyRef != null) {
            workLoadSummary.frequency = workOrder.maintenanceProcedureRef.frequencyRef.name;
        }

        if (workOrder.maintenanceProcedureRef != null && workOrder.maintenanceProcedureRef.skillRef != null) {
            workLoadSummary.shop = workOrder.maintenanceProcedureRef.skillRef.name;
        }

    }

    private void populateBusinessContact(ReportWorkLoadSummary workLoadSummary, WorkOrder workOrder) {
        if (workOrder.scheduleBusinessContact != null && workOrder.scheduleBusinessContact.businessContactRef != null) {
            workLoadSummary.businessName = workOrder.scheduleBusinessContact.businessContactRef.name;
        }

        if (workOrder.scheduleBusinessContact != null && workOrder.scheduleBusinessContact.personnel != null
                && workOrder.scheduleBusinessContact.personnel.contact != null) {
            workLoadSummary.contact = this.formatPersonnel(workOrder.scheduleBusinessContact.personnel);
        }
    }

    private void populateEquipment(ReportWorkLoadSummary workLoadSummary, WorkOrder workOrder) {
        workLoadSummary.equipmentIdentifier = createEquipmentIdentifier(workOrder);

        if (workOrder.assetRefs != null && !workOrder.assetRefs.isEmpty()
                && workOrder.assetRefs.get(0).nomenclatureRef != null) {
            workLoadSummary.nomenclature = "";

            if (workOrder.assetRefs.get(0).nomenclatureRef.nomenclatureCode != null) {
                workLoadSummary.nomenclature += workOrder.assetRefs.get(0).nomenclatureRef.nomenclatureCode;
            }

            if (workOrder.assetRefs.get(0).nomenclatureRef.nomenclatureCode != null
                    && workOrder.assetRefs.get(0).nomenclatureRef.nomenclatureText != null) {
                workLoadSummary.nomenclature += " - ";
            }

            if (workOrder.assetRefs.get(0).nomenclatureRef.nomenclatureText != null) {
                workLoadSummary.nomenclature += workOrder.assetRefs.get(0).nomenclatureRef.nomenclatureText;
            }
        }
    }

    private String createEquipmentIdentifier(WorkOrder workOrder) {
        StringBuilder assetRefsDisplay = new StringBuilder(100);

        if (workOrder.assetGroupRef != null && workOrder.assetGroupRef.assetGroupName != null) {
            assetRefsDisplay.append(workOrder.assetGroupRef.assetGroupName);
        } else {
            for (AssetRef assetRef : workOrder.assetRefs) {
                assetRefsDisplay.append(assetRef.identifier);
            }
        }
        return assetRefsDisplay.toString();
    }
}
