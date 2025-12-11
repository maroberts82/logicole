export class RequirementLegacyWorkflowHistory {
  public historyId: string;
  public status: string;
  public comments: string;
  public statusChangedByUser: string;
  public statusDate: string;
  public statusDateUTC: Date;
  public statusHistorySerial: number;
  public isCurrentStatus: boolean;

  constructor(obj?: RequirementLegacyWorkflowHistory) {
    this.historyId = obj && obj.historyId || '';
    this.status = obj && obj.status || '';
    this.comments = obj && obj.comments || '';
    this.statusChangedByUser = obj && obj.statusChangedByUser || '';
    this.statusDate = obj && obj.statusDate || null;
    this.statusDateUTC = obj && obj.statusDateUTC || null;
    this.statusHistorySerial = obj && obj.statusHistorySerial || null;
    this.isCurrentStatus = obj && obj.isCurrentStatus || null;
  }
}
