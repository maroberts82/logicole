package logicole.common.datamodels.reccurringfunctions;

public class RecurrentFunctionEnsureHealthResult {
    public RecurringFunction recurringFunction;
    public RecurringFunction.EHealthStatus reportedHeathStatus;
    public EDisposition disposition;

    @Override
    public String toString() {
        return "RecurrentFunctionEnsureHealthResult{" +
                "recurrentFunction=" + recurringFunction +
                ", reportedHeathStatus=" + reportedHeathStatus +
                ", disposition=" + disposition +
                '}';
    }

    public enum EDisposition{
        Fixed,
        Unfixed
    }
}
