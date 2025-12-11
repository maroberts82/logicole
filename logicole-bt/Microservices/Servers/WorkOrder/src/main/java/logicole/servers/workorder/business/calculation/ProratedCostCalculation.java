package logicole.servers.workorder.business.calculation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.asset.management.AssetRef;
import logicole.common.datamodels.workorder.ActualCost;
import logicole.common.datamodels.workorder.CostSummary;
import logicole.common.datamodels.workorder.EWorkOrderCostType;
import logicole.common.datamodels.workorder.WorkOrder;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class ProratedCostCalculation implements CostCalculation<List<ActualCost>> {
    private ActualCost costToProrate;
    private WorkOrder workOrder;

    private static final String LABOR_HOURS = "laborHours";
    private static final String LABOR_COSTS = "laborCosts";
    private static final String PARTS_COSTS = "partsCosts";
    private static final String MATERIAL_COSTS = "materialCosts";
    private static final String PER = "Per";

    private BigDecimal numberOfEquipmentRecords;
    private Map<String, BigDecimal> perAndRemainingAmounts = new HashMap<>();

    public ProratedCostCalculation(WorkOrder workOrder, ActualCost costToProrate) {
        this.workOrder = workOrder;
        this.costToProrate = costToProrate;
        this.numberOfEquipmentRecords = new BigDecimal(workOrder.assetRefs.size());

        setAmountPerAndRemaining(LABOR_HOURS, costToProrate.laborHours);
        setAmountPerAndRemaining(LABOR_COSTS, costToProrate.costSummary.labor);
        setAmountPerAndRemaining(PARTS_COSTS, costToProrate.costSummary.parts);
        setAmountPerAndRemaining(MATERIAL_COSTS, costToProrate.costSummary.material);
    }

    @Override
    public List<ActualCost> calculate() {
        List<ActualCost> proratedCosts = new ArrayList<>();

        for (AssetRef asset : workOrder.assetRefs) {
            ActualCost proratedCost = new ActualCost();
            proratedCost.servicePerformedDate = costToProrate.servicePerformedDate;
            proratedCost.costType = EWorkOrderCostType.ACTUAL;
            proratedCost.costSummary = new CostSummary();
            proratedCost.costSummary.createdDate = new Date();
            proratedCost.costSummary.labor = pullCostPer(LABOR_COSTS);
            proratedCost.costSummary.parts = pullCostPer(PARTS_COSTS);
            proratedCost.costSummary.material = pullCostPer(MATERIAL_COSTS);
            proratedCost.costSummary.total = totalCostSummary(proratedCost.costSummary);
            proratedCost.laborHours = pullAmountPer(LABOR_HOURS).floatValue();
            proratedCost.assetRef = asset;
            proratedCost.isProrated = true;
            proratedCosts.add(proratedCost);
        }

        addRemainingToFirstRecord(proratedCosts);
        return proratedCosts;
    }

    private void addRemainingToFirstRecord(List<ActualCost> proratedCosts) {
        ActualCost firstRecord = proratedCosts.get(0);

        firstRecord.laborHours = addRemainingLaborHoursToAmount(firstRecord.laborHours);
        firstRecord.costSummary.labor = addRemainingToCost(LABOR_COSTS, firstRecord.costSummary.labor);
        firstRecord.costSummary.parts = addRemainingToCost(PARTS_COSTS, firstRecord.costSummary.parts);
        firstRecord.costSummary.material = addRemainingToCost(MATERIAL_COSTS, firstRecord.costSummary.material);
        firstRecord.costSummary.total = totalCostSummary(firstRecord.costSummary);
    }

    private Float addRemainingLaborHoursToAmount(Float amount) {
        BigDecimal value = BigDecimal.valueOf(amount);
        BigDecimal remainingAmount = perAndRemainingAmounts.get(LABOR_HOURS);
        return value.add(remainingAmount).setScale(2, RoundingMode.HALF_UP).floatValue();
    }

    private MonetaryValue addRemainingToCost(String costName, MonetaryValue cost) {
        BigDecimal remainingCost = perAndRemainingAmounts.get(costName);
        return cost.add(remainingCost);
    }

    private BigDecimal pullAmountPer(String costName) {
        BigDecimal remainingAmount = perAndRemainingAmounts.get(costName);
        BigDecimal costPer = perAndRemainingAmounts.get(costName + PER);
        perAndRemainingAmounts.put(costName, remainingAmount.subtract(costPer));
        return costPer;
    }

    private MonetaryValue pullCostPer(String costName) {
        return new MonetaryValue(pullAmountPer(costName));
    }

    private BigDecimal calculateAmountPer(BigDecimal total) {
        return total.divide(numberOfEquipmentRecords, 2, RoundingMode.FLOOR);
    }

    private void setAmountPerAndRemaining(String costName, BigDecimal amount) {
        BigDecimal amountPer = calculateAmountPer(amount);
        perAndRemainingAmounts.put(costName, amount);
        perAndRemainingAmounts.put(costName + PER, amountPer);
    }

    private void setAmountPerAndRemaining(String costName, Float amount) {
        setAmountPerAndRemaining(costName, BigDecimal.valueOf(amount));
    }

    private void setAmountPerAndRemaining(String costName, MonetaryValue amount) {
        setAmountPerAndRemaining(costName, amount.getBigDecimalVal());
    }
}
