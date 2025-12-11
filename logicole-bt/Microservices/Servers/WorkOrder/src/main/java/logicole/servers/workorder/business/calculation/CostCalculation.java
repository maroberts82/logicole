package logicole.servers.workorder.business.calculation;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.workorder.CostSummary;

import java.util.Date;

public interface CostCalculation<T> {

    T calculate();

    default void defaultCostSummaryValuesIfNull(CostSummary costSummary) {
        if (costSummary.labor == null) {
            costSummary.labor = new MonetaryValue();
        }

        if (costSummary.parts == null) {
            costSummary.parts = new MonetaryValue();
        }

        if (costSummary.material == null) {
            costSummary.material = new MonetaryValue();
        }

        if (costSummary.total == null) {
            costSummary.total = new MonetaryValue();
        }
    }

    default void addCostSummaries(CostSummary costSummary, CostSummary costToAdd) {
        defaultCostSummaryValuesIfNull(costSummary);
        defaultCostSummaryValuesIfNull(costToAdd);

        costSummary.labor = costSummary.labor.add(costToAdd.labor);
        costSummary.parts = costSummary.parts.add(costToAdd.parts);
        costSummary.material = costSummary.material.add(costToAdd.material);
        costSummary.total = totalCostSummary(costSummary);
    }

    default MonetaryValue totalCostSummary(CostSummary costSummary) {
        MonetaryValue total = new MonetaryValue();
        total = total.add(costSummary.labor);
        total = total.add(costSummary.material);
        total = total.add(costSummary.parts);
        return total;
    }

    default CostSummary createEmptyCostSummaryIfNull(CostSummary costSummary) {
        if (costSummary == null) {
            costSummary = new CostSummary();
        }

        defaultCostSummaryValuesIfNull(costSummary);
        return costSummary;
    }

    default CostSummary resetCostSummary(CostSummary costSummary) {
        if (costSummary == null) {
            costSummary = new CostSummary();
        }

        costSummary.labor = new MonetaryValue();
        costSummary.parts = new MonetaryValue();
        costSummary.material = new MonetaryValue();
        costSummary.total = new MonetaryValue();
        return costSummary;
    }

    default void updateSummaryDateIfChangeExists(MonetaryValue originalTotal, CostSummary costSummary) {
        if (costSummary.createdDate == null
                || originalTotal == null
                || originalTotal.compareTo(costSummary.total) != 0) {
            costSummary.createdDate = new Date();
        }
    }
}
