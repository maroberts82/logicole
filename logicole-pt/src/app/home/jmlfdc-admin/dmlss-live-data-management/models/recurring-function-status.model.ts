export class RecurringFunctionStatus{
  public state: string;
  public lastStartTime: Date;
  public lastStopTime: Date;
  public runningMachineName: string;
  public lastCompletionStatus: string;
  public errorMessage: string;
}
