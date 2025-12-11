package logicole.common.datamodels.general;

public enum EThreadType {
    STANDARD("default task", true),
    ASYNC("pool", false),
    QUEUE("ActiveMQ", true),
    FORK("ForkJoin", false),
    EE_MANAGED("EE-ManagedExecutorService", false),
    UNKNOWN("Unknown Thread Type", false);

    private final String threadNameIdentifier;
    public final boolean supportsContext;

    EThreadType(String threadNameIdentifier, boolean supportsContext){
        this.threadNameIdentifier = threadNameIdentifier;
        this.supportsContext = supportsContext;
    }

    public static EThreadType determineThreadType(){
        EThreadType result = EThreadType.UNKNOWN;
        String currentThreadName = Thread.currentThread().getName();
        for (EThreadType threadType : values()) {
            if (currentThreadName.contains(threadType.threadNameIdentifier)) {
                result = threadType;
                break;
            };
        }
        return result;
    }
}
