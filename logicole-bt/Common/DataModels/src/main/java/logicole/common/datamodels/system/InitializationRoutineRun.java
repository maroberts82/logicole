package logicole.common.datamodels.system;

public class InitializationRoutineRun {

    public InitializationRoutineRef initializationRoutineRef;
    public InitializationRoutine.Run run;

    public InitializationRoutineRun(){}

    public InitializationRoutineRun(InitializationRoutineRef initializationRoutineRef){
        this.initializationRoutineRef = initializationRoutineRef;
        this.run = new InitializationRoutine.Run();
    }
}
