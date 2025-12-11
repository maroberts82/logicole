export class CalendarDays {
  public days: number;
  public hours: number;
  public minutes: number;

  constructor(obj?: any) {
    this.days = obj && obj.days || 0;
    this.hours = obj && obj.hours || 0;
    this.minutes = obj && obj.minutes || 0;
  }
}
