package logicole.servers.workorder.business.projection;

import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.general.recurrence.ERecurrenceType;
import logicole.common.datamodels.workorder.EWorkOrderAppendType;
import logicole.common.datamodels.workorder.WorkOrder;
import logicole.common.datamodels.workorder.WorkOrderSummary;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.logging.LoggerImpl;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ListUtil;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public abstract class WorkOrderGenerator {

    static final int YEARS_TO_ADD = 2;
    private ILogger logger = new LoggerImpl("WorkOrderGenerator"); // must create explicitly, not inject, as this is not a managed bean

    Schedule schedule;
    LocalDate startLocalDate;
    LocalDate endLocalDate;
    LocalDate todayLocalDate;
    Date todayDate;
    EWorkOrderAppendType workOrderAppendType;
    List<WorkOrderSummary> existingWorkOrderSummaries;

    WorkOrderGenerator() {
        // No-arg constructor needed for unit testing
    }

    WorkOrderGenerator(Schedule theSchedule,
                       EWorkOrderAppendType theWorkOrderAppendType,
                       List<WorkOrderSummary> existingWorkOrderSummaries) {
        setScheduleAndDates(theSchedule);
        setWorkOrderAppendType(theWorkOrderAppendType);
        setExistingWorkOrderSummaries(existingWorkOrderSummaries);
    }

    protected void setScheduleAndDates(Schedule theSchedule) {
        this.schedule = theSchedule;

        todayLocalDate = DateUtil.truncateToday();
        todayDate = DateUtil.dateFromLocalDate(todayLocalDate);

        if (schedule.startDate.before(todayDate)) {
            startLocalDate = todayLocalDate;
        } else {
            startLocalDate = DateUtil.localDateFromDate(schedule.startDate);
        }

        LocalDate maxEndLocalDate = DateUtil.getLastDayOfFiscalYear(startLocalDate).plusYears(YEARS_TO_ADD);
        Date maxEndDate = DateUtil.dateFromLocalDate(maxEndLocalDate);

        if (schedule.endDate != null && schedule.endDate.before(maxEndDate)) {
            endLocalDate = DateUtil.localDateFromDate(schedule.endDate);
        } else {
            endLocalDate = maxEndLocalDate;
        }
    }

    protected void setWorkOrderAppendType(EWorkOrderAppendType workOrderAppendType) {
        this.workOrderAppendType = workOrderAppendType;
    }

    protected void setExistingWorkOrderSummaries(List<WorkOrderSummary> existingWorkOrderSummaries) {
        this.existingWorkOrderSummaries = existingWorkOrderSummaries;
    }

    public List<WorkOrder> generate() {
        List<WorkOrder> retVal = new ArrayList<>();

        if (schedule.endDate == null || schedule.endDate.compareTo(todayDate) >= 0) {
            if (EWorkOrderAppendType.REPLACE_ALL_FUTURE_WORK_ORDERS.equals(this.workOrderAppendType)) {
                retVal = generateForReplace();
            } else if (EWorkOrderAppendType.APPEND_TO_EXISTING_FUTURE_WORK_ORDERS.equals(this.workOrderAppendType)) {
                retVal = generateForAppend();
            } else {
                throw new ApplicationException("Invalid workOrderAppendType");
            }
        }
        return retVal;
    }

    protected List<WorkOrder> generateForReplace() {
        List<WorkOrder> workOrders = new ArrayList<>();
        LocalDate nextScheduledOccurrence = startLocalDate;
        // Catch nextScheduledOccurrence up to today
        while (nextScheduledOccurrence.isBefore(todayLocalDate)) {
            nextScheduledOccurrence = getNextScheduledOccurrence(nextScheduledOccurrence);
        }
        // Generate WOs
        int workOrdersGenerated = 0;
        do {
            WorkOrder workOrder = createWorkOrder(nextScheduledOccurrence);
            workOrders.add(workOrder);
            workOrdersGenerated++;
            nextScheduledOccurrence = getNextScheduledOccurrence(nextScheduledOccurrence);
        } while (nextScheduledOccurrence.isBefore(endLocalDate) || nextScheduledOccurrence.isEqual(endLocalDate));

        logger.info("Generated {} WorkOrders for Schedule {}", workOrdersGenerated, schedule.scheduleIdentifier);
        return workOrders;
    }

    protected List<WorkOrder> generateForAppend() {
        List<WorkOrder> workOrders;

        if (ListUtil.isEmpty(this.existingWorkOrderSummaries)) {
            workOrders = generateForReplace();
        } else {
            workOrders = new ArrayList<>();
            LocalDate maxExistingWorkOrderDate = getMaxWorkOrderDate(schedule);
            LocalDate nextScheduledOccurrence = getNextScheduledOccurrence(maxExistingWorkOrderDate);
            // Catch nextScheduledOccurrence up to today
            while (nextScheduledOccurrence.isBefore(todayLocalDate)) {
                nextScheduledOccurrence = getNextScheduledOccurrence(nextScheduledOccurrence);
            }
            // Generate WOs
            if (maxExistingWorkOrderDate.isBefore(endLocalDate) &&
                    nextScheduledOccurrence.isAfter(endLocalDate) &&
                    isAnnualScheduleWithLongFrequency()) {
                WorkOrder workOrder = createWorkOrder(nextScheduledOccurrence);
                workOrders.add(workOrder);
                logger.info("Generated WorkOrder {}, estimatedStartDate {} for Annual-type Schedule {} with {} year frequency",
                        workOrder.getId(), workOrder.estimatedStartDate, schedule.getId(), schedule.recurrence.recurEvery);

            } else if (nextScheduledOccurrence.isBefore(endLocalDate) || nextScheduledOccurrence.isEqual(endLocalDate)) {
                int workOrdersGenerated = 0;
                do {
                    WorkOrder workOrder = createWorkOrder(nextScheduledOccurrence);
                    workOrders.add(workOrder);
                    workOrdersGenerated++;
                    nextScheduledOccurrence = getNextScheduledOccurrence(nextScheduledOccurrence);
                } while (nextScheduledOccurrence.isBefore(endLocalDate) || nextScheduledOccurrence.isEqual(endLocalDate));
                logger.info("Generated {} WorkOrders for Schedule {}", workOrdersGenerated, schedule.scheduleIdentifier);
            } else {
                logger.info("Did not generate any WorkOrders for Schedule {} because none were currently needed", schedule.scheduleIdentifier);
            }
        }
        return workOrders;
    }

    private WorkOrder createWorkOrder(LocalDate nextScheduledOccurrence) {
        WorkOrder workOrder = new WorkOrder();
        workOrder.estimatedStartDate = DateUtil.dateFromLocalDate(nextScheduledOccurrence);
        workOrder.fundingFiscalYear = String.valueOf(DateUtil.getFiscalYear(nextScheduledOccurrence));
        workOrder.scheduleRef = this.schedule.getRef();
        return workOrder;
    }

    protected abstract void setAdditionalDates();

    protected abstract LocalDate getNextScheduledOccurrence(LocalDate lastScheduledOccurrence);

    protected LocalDate getMaxWorkOrderDate(Schedule schedule) {
        Date maxDate = schedule.startDate;
        for (WorkOrderSummary wo : this.existingWorkOrderSummaries) {
            if (wo.estimatedStartDate.after(maxDate)) {
                maxDate = wo.estimatedStartDate;
            }
        }
        return DateUtil.localDateFromDate(maxDate);
    }

    private boolean isAnnualScheduleWithLongFrequency() {
        boolean retVal = false;
        if (schedule.recurrence.recurrenceType.equals(ERecurrenceType.ANNUALLY) &&
                schedule.recurrence.recurEvery > 2) {
            retVal = true;
        }
        return retVal;
    }

}
