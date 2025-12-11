export class WorkflowStepDuration {
  public calendarDays: number;
  public calendarHours: number;
  public calendarMinutes: number;
  public businessDays: number;

  constructor(obj?: any) {
    this.calendarDays = obj && obj.calendarDays || 0;
    this.calendarHours = obj && obj.calendarHours || 0;
    this.calendarMinutes = obj && obj.calendarMinutes || 0;
    this.businessDays = obj && obj.businessDays || 0;
  }
}
