package logicole.gateway.services.system.recurringfunctions;

import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

import java.util.Arrays;
import java.util.Date;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public enum ERecurringFunctionDefinition {
    SYSTEM_SCHEDULER_MASTER("System Scheduler Master", "5ff311c71bbe511360549b11", false),
    CRITICAL_ITEM_INVENTORY_PULL("Critical Item Inventory Pull", "5eb81d7a3e9b62bd909a92f2", true),
    EQUIPMENT_RECORD_PULL("Equipment Record Pull", "5ed3c1d24367f4747aa5086c", true),
    EHR_CUSTOMER_PULL("EHR Customer Pull", "62388e2848f33dc90ac82c94", true),
    NER_CUSTODIAN_PULL("NER Custodian Pull", "62388e3948f33dc90ac82c9a", true),
    AUTHORITATIVE_ASSEMBLAGE_SYNC("Authoritative Assemblage Sync", "6255e2a443339a20c0d05db9", true);

    public final String id;
    public final Recurrence recurrence = new Recurrence();
    public final String name;
    public final boolean requiresStoppedStatusToStart;

    ERecurringFunctionDefinition(String name, String id, boolean requiresStoppedStatusToStart) {
        this.name = name;
        this.id = id;
        this.requiresStoppedStatusToStart = requiresStoppedStatusToStart;
    }

    public static ERecurringFunctionDefinition getById(String functionId) {
        return Arrays.stream(ERecurringFunctionDefinition.values()).filter(definition -> definition.id.equals(functionId)).findFirst().orElse(null);
    }

    public static void stopAllFutures() {
        for (ERecurringFunctionDefinition definition : values()) {
            definition.recurrence.stop();
        }
    }

    public void executeNow() {
        if (recurrence.runnable != null) recurrence.runnable.run();
    }

    public void setScheduledFuture(ScheduledFuture<?> scheduledFuture, int frequency) {
        if (recurrence.isScheduled()) {
            recurrence.stop();
        }

        this.recurrence.scheduledFuture = scheduledFuture;
        this.recurrence.frequency = frequency;
    }


    public static class Recurrence {
        private ScheduledFuture<?> scheduledFuture;
        public Date lastRunAttempt;
        public Runnable runnable;
        public int frequency;
        public RecurringFunction.ERecurringFunctionAttemptResult lastAttemptResult;

        public boolean isScheduled() {
            return scheduledFuture != null
                    && scheduledFuture.isCancelled() == false
                    && scheduledFuture.isDone() == false;
        }


        public void stop() {
            scheduledFuture.cancel(true);
            scheduledFuture = null;
        }

        public int getRemainingDelay() {
            if (isScheduled() == false) return 0;

            long delay = scheduledFuture.getDelay(TimeUnit.SECONDS);

            if (delay > Integer.MAX_VALUE){
                return Integer.MAX_VALUE;
            }

            return (int) delay;
        }

    }
}


