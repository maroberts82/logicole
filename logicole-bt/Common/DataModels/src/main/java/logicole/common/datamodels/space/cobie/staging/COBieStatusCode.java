package logicole.common.datamodels.space.cobie.staging;

public abstract class COBieStatusCode {
    private COBieStatusCode() { }
    public static final String NOT_PROCESSED = "N";
    public static final String READY_TO_PROCESS = "P";
    public static final String FAILED_TO_PROCESS = "F";
    public static final String SUCCESSFULLY_PROCESSED = "Y";
}