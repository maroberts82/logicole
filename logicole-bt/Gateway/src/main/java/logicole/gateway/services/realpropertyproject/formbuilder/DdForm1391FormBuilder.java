package logicole.gateway.services.realpropertyproject.formbuilder;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.organization.Organization;
import logicole.common.datamodels.realproperty.facility.Facility;
import logicole.common.datamodels.realproperty.form.CostEstimate;
import logicole.common.datamodels.realproperty.form.RequirementCost;
import logicole.common.datamodels.realpropertyproject.DdForm1391Form;
import logicole.common.datamodels.realpropertyproject.Requirement;
import logicole.common.datamodels.realpropertyproject.RequirementEstimate;
import logicole.common.datamodels.realpropertyproject.RequirementOverhead;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementOverheadType;
import logicole.common.datamodels.realpropertyproject.lookupdata.ERequirementProgramType;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.string.StringUtil;
import org.apache.commons.collections.CollectionUtils;

import javax.enterprise.context.ApplicationScoped;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class DdForm1391FormBuilder extends RequirementFormBuilder<DdForm1391Form> {
    public DdForm1391Form buildReport(Requirement requirement, Facility facility, Organization serviceOrg, List<Requirement> packageRequirements) {
        validateRequirement(requirement);
        validateFacility(requirement, facility);

        var form = new DdForm1391Form();
        populateRequirementDetails(form, requirement, facility, serviceOrg, packageRequirements);

        populateRequesterInformation(form, requirement);

        return form;
    }

    protected void populateRequirementDetails(DdForm1391Form form, Requirement requirement, Facility facility, Organization serviceOrg, List<Requirement> packageRequirements) {
        form.formTitle = "DD FORM 1391";

        if (facility != null) {
            form.projectTitle = getProjectTitle(requirement.title, facility.facilityNumber, facility.name);
            form.propertyRecord = facility.propertyRecord;
            if (facility.yearBuilt != null) {
                form.yearBuilt = facility.yearBuilt.toString();
            }

            if (facility.plantReplacementValue != null) {
                form.plantReplacementValue = facility.plantReplacementValue.getUSCurrencyFormat();
            }
        } else {
            form.projectTitle = getProjectTitle(requirement.title, requirement.interimFacilityNumber, "");
        }

        form.installationAndLocationName = getLocation(requirement, facility);

        form.categoryCode = getCategoryCode(requirement);
        form.component = getServiceName(serviceOrg);
        form.formDate = DateUtil.getTsvDateTimeString(new Date());
        form.formTitle = getFormTitle(requirement.programType);

        if (requirement.estimateWorkAmt != null) {
            form.estimateWorkAmt = requirement.estimateWorkAmt.getUSCurrencyFormat();
            form.costEstimateCost = requirement.estimateWorkAmt.getUSCurrencyFormat();
        }

        form.costEstimateTitle = requirement.title;
        form.description = requirement.description;
        form.projectNumber = requirement.localProjectNumber;
        form.programElement = "O&M, DHP";

        if (requirement.requirementArea != null) {
            form.requirementArea = requirement.requirementArea.toString() + " SF";
        }

        if (requirement.adequateArea != null) {
            form.adequateArea = requirement.adequateArea.toString() + " SF";
        }

        if (requirement.substandardArea != null) {
            form.substandardArea = requirement.substandardArea.toString() + " SF";
        }

        form.projectExplanation = requirement.projectExplanation;
        form.requirementExplanation = requirement.requirementExplanation;
        form.currentSituation = requirement.currentSituation;
        form.impactNotProvided = requirement.impactNotProvided;

        List<RequirementCost> childRequirementCosts = new ArrayList<>();
        double adjustmentFactor = requirement.estimateAdjustmentFactor != null ? requirement.estimateAdjustmentFactor : 1.0;

        if (Boolean.TRUE.equals(requirement.isPackageInd) && CollectionUtils.isNotEmpty(packageRequirements)) {
            for (Requirement packageRequirement : packageRequirements) {
                childRequirementCosts.add(getRequirementCost(packageRequirement, adjustmentFactor));
            }
        }

        var requirementCost = getRequirementCost(requirement, adjustmentFactor);

        List<RequirementCost> requirementCosts = new ArrayList<>();
        if (Boolean.TRUE.equals(requirement.isPackageInd)) {
            requirementCosts.addAll(childRequirementCosts);
        } else {
            requirementCosts.add(requirementCost);
        }

        form.requirementCosts = new ArrayList<>();
        form.requirementCosts.addAll(requirementCosts);

        form.costEstimates = new ArrayList<>();
        form.costEstimates.addAll(requirementCost.costEstimates);

        form.subtotalLabel = "SUBTOTAL";
        if (requirement.estimateAdjustmentFactor != null && requirement.estimateAdjustmentFactor != 1.0) {
            form.subtotalLabel = "ADJUSTED SUBTOTAL";
        }

        form.subtotal = requirementCost.costSubTotal;
        form.subtotalText = requirementCost.costSubTotalText;
        form.adjustedSubtotal = requirementCost.costAdjustedSubTotal;
        form.adjustedSubtotalText = requirementCost.costAdjustedSubTotalText;

        var contingencyCost = new MonetaryValue(0);
        var planningCost = new MonetaryValue(0);
        var siohCost = new MonetaryValue(0);

        if (requirement.overheadList != null) {
            for (RequirementOverhead requirementOverhead : requirement.overheadList) {
                if (requirementOverhead.overheadType.equals(ERequirementOverheadType.CONTINGENCY)) {
                    contingencyCost = new MonetaryValue(requirementOverhead.overheadPercentage / 100 * requirementCost.costAdjustedSubTotal);
                    form.contingencyType = "CONTINGENCY";
                    form.contingencyPercentage = requirementOverhead.overheadPercentage.toString() + "%";
                    form.contingencyCost = contingencyCost.getUSCurrencyFormat();
                }
                if (requirementOverhead.overheadType.equals(ERequirementOverheadType.PLANNING)){
                    planningCost = new MonetaryValue(requirementOverhead.overheadPercentage / 100 * requirementCost.costAdjustedSubTotal);
                    form.planningAndDesignType = "PLANNING AND DESIGN";
                    form.planningAndDesignPercentage = requirementOverhead.overheadPercentage.toString() + "%";
                    form.planningAndDesignCost = planningCost.getUSCurrencyFormat();
                }
                if (requirementOverhead.overheadType.equals(ERequirementOverheadType.SUPERVISION)){
                    siohCost = new MonetaryValue(requirementOverhead.overheadPercentage / 100 * requirementCost.costAdjustedSubTotal);
                    form.siohType = "SIOH";
                    form.siohPercentage = requirementOverhead.overheadPercentage.toString() + "%";
                    form.siohCost = siohCost.getUSCurrencyFormat();
                }
            }
        }
        var totalFundedCost = new MonetaryValue(getDoubleValue(siohCost) + getDoubleValue(contingencyCost) + requirementCost.costAdjustedSubTotal);
        form.totalFundedCost = totalFundedCost.getUSCurrencyFormat();

        var totalRequest = new MonetaryValue(getDoubleValue(totalFundedCost) + getDoubleValue(planningCost));
        form.totalRequest = totalRequest.getUSCurrencyFormat();
        form.totalRequestRounded = (new MonetaryValue(Math.ceil(getDoubleValue(totalRequest))).getUSCurrencyFormat());

        if (requirement.estimateWorkAmt != null) {
            form.total = requirement.estimateWorkAmt.getUSCurrencyFormat();
        }

        if (requirement.criticality != null){
            form.criticality = requirement.criticality.toString();
        }

        if (requirement.equipmentCostAmt != null) {
            form.equipmentCostAmt = requirement.equipmentCostAmt.getUSCurrencyFormat();
        }

        if (requirement.temporaryFacilityCostAmt != null) {
            form.temporaryFacilityCostAmt = requirement.temporaryFacilityCostAmt.getUSCurrencyFormat();
        }

        form.hazardousMaterialInfo = requirement.hazmatInfo;
        form.economicAnalysis = requirement.economicAnalysis;
        form.phasingSummary = requirement.phasingSummary;
        form.otherProposedProjects = requirement.otherProposedProjects;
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

    private RequirementCost getRequirementCost(Requirement requirement, double packageAdjustmentFactor) {
        var requirementCost = new RequirementCost();
        requirementCost.costEstimates = new ArrayList<>();
        requirementCost.title = requirement.title;
        requirementCost.estimateWorkAmt = (requirement.estimateWorkAmt != null ? requirement.estimateWorkAmt : new MonetaryValue(0.00)).getUSCurrencyFormat();

        double requirementAdjustmentFactor = requirement.estimateAdjustmentFactor != null ? requirement.estimateAdjustmentFactor : 1.0;

        if (CollectionUtils.isNotEmpty(requirement.estimateList)) {
            requirementCost.costSubTotal = requirement.estimateList.stream().mapToDouble(estimate -> getDoubleValue(estimate.itemTotal)).sum();
            requirementCost.costAdjustedSubTotal = requirementCost.costSubTotal * requirementAdjustmentFactor;
            requirementCost.costPackageAdjustedSubTotal = requirementCost.costSubTotal * packageAdjustmentFactor;
            for (RequirementEstimate requirementEstimate : requirement.estimateList) {
                var costEstimate = new CostEstimate();
                costEstimate.cost = requirementEstimate.itemTotal.getUSCurrencyFormat();
                costEstimate.title = requirementEstimate.itemDescription;
                costEstimate.unitOfMeasure = requirementEstimate.itemUom;
                costEstimate.quantity = requirementEstimate.itemQuantity;
                costEstimate.unitCost = requirementEstimate.itemCost.getUSCurrencyFormat();
                requirementCost.costEstimates.add(costEstimate);
            }
        } else {
            requirementCost.costSubTotal = 0.0;
            requirementCost.costAdjustedSubTotal = 0.0;
            requirementCost.costPackageAdjustedSubTotal = 0.0;
        }

        requirementCost.costSubTotalText = new MonetaryValue(requirementCost.costSubTotal).getUSCurrencyFormat();
        requirementCost.costAdjustedSubTotalText = new MonetaryValue(requirementCost.costAdjustedSubTotal).getUSCurrencyFormat();
        requirementCost.costPackageAdjustedSubTotalText = new MonetaryValue(requirementCost.costPackageAdjustedSubTotal).getUSCurrencyFormat();

        return requirementCost;
    }

    private String getCategoryCode(Requirement requirement) {
        String categoryCode = null;
        if (requirement.categoryRef != null && !StringUtil.isEmptyOrNull(requirement.categoryRef.code)) {
            categoryCode = requirement.categoryRef.code;
        }
        return categoryCode;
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

    private String getLocation(Requirement requirement, Facility facility) {
        String location = null;

        if (facility != null) {
            if (facility.siteRef != null && facility.siteRef.name != null
                    && !StringUtil.isEmptyOrNull(facility.siteRef.name.trim())) {
                location = facility.siteRef.name.trim();
            }

            if (facility.facilityAddress != null) {
                if (facility.facilityAddress.city != null && facility.facilityAddress.city.name != null
                        && !StringUtil.isEmptyOrNull(facility.facilityAddress.city.name.trim())) {
                    location += (", " + facility.facilityAddress.city.name.trim());
                }

                if (facility.facilityAddress.state != null && facility.facilityAddress.state.name != null
                        && !StringUtil.isEmptyOrNull(facility.facilityAddress.state.name.trim())) {
                    location += (", " + facility.facilityAddress.state.name.trim());
                }

                if (facility.facilityAddress.country != null && facility.facilityAddress.country.name != null
                        && !StringUtil.isEmptyOrNull(facility.facilityAddress.country.name.trim())) {
                    location += (" " + facility.facilityAddress.country.name.trim());
                }
            }
        } else if (requirement.siteRef != null && requirement.siteRef.name != null
                && !StringUtil.isEmptyOrNull(requirement.siteRef.name.trim())) {
            location = requirement.siteRef.name.trim();
        }

        return location;
    }

    private String getProjectTitle(String title, String facilityNumber, String name) {
        String projectTitle = "";
        projectTitle += title;
        if (!StringUtil.isEmptyOrNull(facilityNumber) || !StringUtil.isEmptyOrNull(name)) {
            projectTitle += " ";
        }
        if (!StringUtil.isEmptyOrNull(facilityNumber)) {
            projectTitle += facilityNumber;
        }
        if (!StringUtil.isEmptyOrNull(facilityNumber) && !StringUtil.isEmptyOrNull(name)) {
            projectTitle += " - ";
        }
        if (!StringUtil.isEmptyOrNull(name)) {
            projectTitle += title;
        }
        return projectTitle;
    }

    private Double getDoubleValue(MonetaryValue itemTotal) {
        Double retVal = 0.00;
        if(itemTotal != null){
            retVal = itemTotal.getDoubleVal();
        }
        return retVal;
    }
}
