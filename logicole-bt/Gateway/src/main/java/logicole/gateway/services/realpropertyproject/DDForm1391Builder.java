package logicole.gateway.services.realpropertyproject;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.form.CostEstimate;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementEstimate;
import logicole.common.datamodels.realpropertyproject.RequirementOverhead;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementOverheadType;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementProgramType;
import logicole.common.datamodels.report.EReportFormats;
import logicole.common.datamodels.report.EReportModules;
import logicole.common.datamodels.report.EReportNames;
import logicole.common.datamodels.report.ReportContainer;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;

import javax.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;

@ApplicationScoped
public class DDForm1391Builder {

    ReportContainer build1391(Requirement requirement, Facility facility, Organization serviceOrg) {
        ReportContainer reportContainer = new ReportContainer();
        reportContainer.reportDir = EReportModules.FORMS.toString();
        reportContainer.reportName = EReportNames.DD_FORM_1391.toString();
        reportContainer.reportType = EReportFormats.PDF.toString();

        if (requirement == null) {
            throw new ApplicationException("Requirement missing");
        }

        if (facility == null) {
            throw new ApplicationException("Facility missing");
        }

        // Title
        if (!StringUtil.isEmptyOrNull(facility.categoryCodeId)) {
            reportContainer.params.put("categoryCode", facility.categoryCodeId);
        }

        reportContainer.params.put("component", getServiceName(serviceOrg));
        reportContainer.params.put("categoryCode", getCategoryCode(requirement));
        reportContainer.params.put("formDate", DateUtil.getTsvDateTimeString(new Date()));
        reportContainer.params.put("formTitle", getFormTitle(requirement.programType));
        reportContainer.params.put("installationAndLocationName", getLocation(facility));
        reportContainer.params.put("projectTitle", getProjectTitle(requirement.title, facility.facilityNumber, facility.name));

        if (requirement.estimateWorkAmt != null) {
            reportContainer.params.put("estimateWorkAmt", requirement.estimateWorkAmt.getUSCurrencyFormat());
        }

        if (requirement.estimateWorkAmt != null) {
            reportContainer.params.put("costEstimateCost", requirement.estimateWorkAmt.getUSCurrencyFormat());
        }

        reportContainer.params.put("costEstimateTitle", requirement.title);
        reportContainer.params.put("description", requirement.description);
        reportContainer.params.put("projectNumber", requirement.localProjectNumber);
        reportContainer.params.put("programElement", "O&M, DHP");


        if (requirement.requirementArea != null) {
            reportContainer.params.put("requirementArea", requirement.requirementArea.toString() + " SF");
        }

        if (requirement.adequateArea != null) {
            reportContainer.params.put("adequateArea", requirement.adequateArea.toString() + " SF");
        }

        if (requirement.substandardArea != null) {
            reportContainer.params.put("substandardArea", requirement.substandardArea.toString() + " SF");
        }

        reportContainer.params.put("projectExplanation", requirement.projectExplanation);
        reportContainer.params.put("requirementExplanation", requirement.requirementExplanation);
        reportContainer.params.put("currentSituation", requirement.currentSituation);
        reportContainer.params.put("impactNotProvided", requirement.impactNotProvided);

        // Detail
        Double subtotal = 0.00;
        Double adjSubtotal = 0.00;
        String subtotalText = "SUBTOTAL";
        ArrayList<CostEstimate> costEstimates = new ArrayList<>();
        if(requirement.estimateList != null) {
            for (RequirementEstimate requirementEstimate : requirement.estimateList) {
                CostEstimate costEstimate = new CostEstimate();
                costEstimate.cost = requirementEstimate.itemTotal.getUSCurrencyFormat();
                costEstimate.title = requirementEstimate.itemDescription;
                costEstimate.unitOfMeasure = requirementEstimate.itemUom;
                costEstimate.quantity = requirementEstimate.itemQuantity;
                costEstimate.unitCost = requirementEstimate.itemCost.getUSCurrencyFormat();
                costEstimates.add(costEstimate);
                subtotal += getDoubleValue(requirementEstimate.itemTotal);
            }
        }

        if (requirement.estimateAdjustmentFactor != null && requirement.estimateAdjustmentFactor != 1.0) {
            subtotalText = "ADJUSTED SUBTOTAL";
            adjSubtotal = (subtotal * requirement.estimateAdjustmentFactor);
        } else {
            adjSubtotal = subtotal;
        }
        reportContainer.params.put("subtotalText", subtotalText);
        MonetaryValue adjustedSubtotal = new MonetaryValue(adjSubtotal);

        reportContainer.params.put("costEstimates", costEstimates);
        reportContainer.params.put("subtotal", new MonetaryValue(subtotal).getUSCurrencyFormat());
        reportContainer.params.put("adjustedSubtotal", adjustedSubtotal.getUSCurrencyFormat());

        MonetaryValue contingencyCost = new MonetaryValue(0);
        MonetaryValue planningCost = new MonetaryValue(0);
        MonetaryValue siohCost = new MonetaryValue(0);

        if(requirement.overheadList != null) {
            for (RequirementOverhead requirementOverhead : requirement.overheadList) {
                if (requirementOverhead.overheadType.equals(ERequirementOverheadType.CONTINGENCY)){
                    contingencyCost = new MonetaryValue(requirementOverhead.overheadPercentage / 100 * adjSubtotal);
                    reportContainer.params.put("contingencyType", "CONTINGENCY");
                    reportContainer.params.put("contingencyPercentage", requirementOverhead.overheadPercentage.toString() + "%");
                    reportContainer.params.put("contingencyCost", contingencyCost.getUSCurrencyFormat());
                }
                if (requirementOverhead.overheadType.equals(ERequirementOverheadType.PLANNING)){
                    planningCost = new MonetaryValue(requirementOverhead.overheadPercentage / 100 * adjSubtotal);
                    reportContainer.params.put("planningAndDesignType", "PLANNING AND DESIGN");
                    reportContainer.params.put("planningAndDesignPercentage", requirementOverhead.overheadPercentage.toString() + "%");
                    reportContainer.params.put("planningAndDesignCost", planningCost.getUSCurrencyFormat());
                }
                if (requirementOverhead.overheadType.equals(ERequirementOverheadType.SUPERVISION)){
                    siohCost = new MonetaryValue(requirementOverhead.overheadPercentage / 100 * adjSubtotal);
                    reportContainer.params.put("siohType", "SIOH");
                    reportContainer.params.put("siohPercentage", requirementOverhead.overheadPercentage.toString() + "%");
                    reportContainer.params.put("siohCost", siohCost.getUSCurrencyFormat());
                }
            }
        }
        MonetaryValue totalFundedCost = new MonetaryValue(getDoubleValue(siohCost) + getDoubleValue(contingencyCost) + adjSubtotal);
        reportContainer.params.put("totalFundedCost", totalFundedCost.getUSCurrencyFormat());

        MonetaryValue totalRequest = new MonetaryValue(getDoubleValue(totalFundedCost) + getDoubleValue(planningCost));
        reportContainer.params.put("totalRequest", totalRequest.getUSCurrencyFormat());
        reportContainer.params.put("totalRequestRounded", (new MonetaryValue(Math.ceil(getDoubleValue(totalRequest))).getUSCurrencyFormat()));

        if (requirement.estimateWorkAmt != null) {
            reportContainer.params.put("total", requirement.estimateWorkAmt.getUSCurrencyFormat());
        }

        // Additional Data
        if (requirement.criticality != null){
            reportContainer.params.put("criticality", requirement.criticality.toString());
        }

        reportContainer.params.put("propertyRecord", facility.propertyRecord);

        if (facility.yearBuilt != null) {
            reportContainer.params.put("yearBuilt", facility.yearBuilt.toString());
        }

        if (facility.plantReplacementValue != null) {
            reportContainer.params.put("plantReplacementValue", facility.plantReplacementValue.getUSCurrencyFormat());
        }

        reportContainer.params.put("hazardousMaterialInfo", requirement.hazmatInfo);
        reportContainer.params.put("economicAnalysis", requirement.economicAnalysis);
        reportContainer.params.put("phasingSummary", requirement.phasingSummary);
        reportContainer.params.put("otherProposedProjects", requirement.otherProposedProjects);

        return reportContainer;
    }

    private Double getDoubleValue(MonetaryValue itemTotal) {
        Double retVal = 0.00;
        if(itemTotal != null){
            retVal = itemTotal.getDoubleVal();
        }
        return retVal;
    }

    private String getProjectTitle(String title, String facilityNumber, String name) {
        return title + " " + facilityNumber + " - " + name;
    }

    private String getServiceName(Organization serviceOrg) {
        String serviceName = null;

        if (serviceOrg != null) {
            serviceName = serviceOrg.getName();
            if (serviceOrg.getName().contains("(Real")) {
                String[] ancestorIds = serviceOrg.getName().split("\\(");
                serviceName = ancestorIds[0];
            }
        }

        return serviceName;
    }

    private String getFormTitle(ERequirementProgramType programType) {
        String title;
        int year = DateUtil.getFiscalYear(LocalDate.now());
        title = "FY " + year + " ";

        if (programType != null) {
            title = title + programType + " PROGRAM";
        } else {
            title = title + " Unknown " + " PROGRAM";
        }

        return title;
    }

    private String getLocation(Facility facility) {
        String location = null;

        if (facility.siteRef != null && !StringUtil.isEmptyOrNull(facility.siteRef.name)) {
            location = facility.siteRef.name;
        }

        if (facility.facilityAddress != null) {

            if (facility.facilityAddress.city != null && !StringUtil.isEmptyOrNull(facility.facilityAddress.city.name)) {
                location = location + ", " + facility.facilityAddress.city.name;
            }

            if (facility.facilityAddress.state != null && !StringUtil.isEmptyOrNull(facility.facilityAddress.state.name)) {
                location = location + ", " + facility.facilityAddress.state.name;
            }

            if (facility.facilityAddress.country != null && !StringUtil.isEmptyOrNull(facility.facilityAddress.country.name)) {
                location = location + " " + facility.facilityAddress.country.name;
            }
        }

        return location;
    }

    private String getCategoryCode(Requirement requirement) {
        String categoryCode = null;
        if (requirement.categoryRef != null && !StringUtil.isEmptyOrNull(requirement.categoryRef.code)) {
            categoryCode = requirement.categoryRef.code;
        }
        return categoryCode;
    }

}
