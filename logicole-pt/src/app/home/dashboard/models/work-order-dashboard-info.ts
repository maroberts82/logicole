export class WorkOrderDashboardInfo {
  public workLoadForNextMonth: number = 0;
  public startOfWorkLoadMonth: Date;
  public workOrdersRequiringRework: number = 0;
  public activeOldWorkOrdersDays: number;
  public activeOldWorkOrdersSize: number = 0;
  public workOrdersInFinalAcceptance: number = 0;
  public workOrdersInQualityControl: number = 0;
  public workOrdersInQualityAssurance: number = 0;
  public workOrdersAwaitingParts: number = 0;
  public workOrdersMarkedForFollowup: number = 0;
  public awaitingPartsDays: number = 0;
  public externalCmmsErrors: number = 0;
  public serviceRequestCancellationsSize: number = 0;
  public serviceRequestSubmittedSize: number = 0;
}
