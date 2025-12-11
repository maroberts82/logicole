package logicole.common.datamodels.communications.x12;

public enum ESeparatorErrorCode {
    UNABLE_TO_PARSE_INPUT(-2),
    INVALID_ISA_SEGMENT(-100),
    MISSING_IEA_SEGMENT(-200);

    public final int returnCode;

    ESeparatorErrorCode(int returnCode) {
        this.returnCode = returnCode;
    }

}