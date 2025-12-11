package logicole.common.datamodels.system;

public class InitializationRoutineResult {
    public EStatus status;
    public String exception;

    public InitializationRoutineResult(){
        status = EStatus.NotRun;
    }
    public InitializationRoutineResult(EStatus status){
        this.status = status;
    }

    public enum EStatus {
        NotRun,
        PreviouslyRun,
        Completed,
        Failed
    }

}
