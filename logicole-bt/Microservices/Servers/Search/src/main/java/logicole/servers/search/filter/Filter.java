package logicole.servers.search.filter;

import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.general.exception.FatalProcessingException;

import java.util.ArrayList;

public class Filter extends ArrayList<FieldValue> {

    private EConjunctionOperator operator;
    private EFilterType filterType;

    private FilterElement fromDate;
    private FilterElement toDate;

    private FilterElement fromNumericRange;
    private FilterElement toNumericRange;

    public Filter(EConjunctionOperator operator) {
        this.operator = operator;
    }

    public void addFilterValue(FieldValue filter) {
        if (filterType == null) {
            this.filterType = EFilterType.EQUALS;
        } else {
            if (!EFilterType.EQUALS.equals(this.filterType)) {
                String msg = String.format("Failed attempting to add filter value to %s filter", this.filterType.toString());
                throw new FatalProcessingException(msg);
            }
        }
        this.add(filter);
    }

    public void addDateRangeFilter(FilterElement fromDate, FilterElement toDate) {
        if (filterType == null) {
            this.filterType = EFilterType.DATE_RANGE;
        } else {
            if (!EFilterType.DATE_RANGE.equals(this.filterType)) {
                String msg = String.format("Failed attempting to add date range filter to %s filter", this.filterType.toString());
                throw new FatalProcessingException(msg);
            }
        }
        if (fromDate != null && fromDate.field != null && fromDate.dateValue != null && fromDate.operator != null) {
            this.fromDate = fromDate;
        }
        if (toDate != null && toDate.field != null && toDate.dateValue != null && toDate.operator != null) {
            this.toDate = toDate;
        }
        if (this.fromDate != null && this.toDate != null) {
            if (!this.fromDate.field.equals(this.toDate.field)) {
                String msg = String.format("From date and to date fields must match. from: %s, to: %s", this.fromDate.field, this.toDate.field);
                throw new FatalProcessingException(msg);
            }
            if (this.toDate.dateValue.compareTo(this.fromDate.dateValue) < 0) {
                String msg = String.format("To date must be after from daate from: %s, to: %s", this.fromDate.dateValue, this.toDate.dateValue);
                throw new FatalProcessingException(msg);
            }
        }
    }

    public void addNumericRangeFilter(FilterElement from, FilterElement to) {
        if (filterType == null) {
            this.filterType = EFilterType.NUMERIC_RANGE;
        } else {
            if (!EFilterType.NUMERIC_RANGE.equals(this.filterType)) {
                String msg = String.format("Failed attempting to add numeric range filter to %s filter", this.filterType.toString());
                throw new FatalProcessingException(msg);
            }
        }
        if (from != null && from.field != null && from.numericValue != null && from.operator != null) {
            this.fromNumericRange = from;
        }
        if (to != null && to.field != null && to.numericValue != null && to.operator != null) {
            this.toNumericRange = to;
        }
    }

    public EConjunctionOperator operator() {
        return operator;
    }

    public EFilterType getFilterType() {
        return this.filterType;
    }

    public FilterElement getFromDate() {
        return fromDate;
    }

    public FilterElement getToDate() {
        return toDate;
    }

    public FilterElement getFromNumericRange() {
        return fromNumericRange;
    }

    public FilterElement getToNumericRange() {
        return toNumericRange;
    }

    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder(100);
        int lastPosition = this.size() - 1;
        int count = 0;
        for (FieldValue filter : this) {
            builder.append(filter.toString());
            if (count < lastPosition) {
                builder.append(" " + this.operator.operatorString + " ");
            }
            count++;
        }
        return builder.toString();
    }

}
