import {RecurrenceType} from './recurrence-type.model';

export class Recurrence {

  public recurrenceType: string;
  public recurEvery: number = 1;
  public selectedDaysOfWeek: string[] = [];

  constructor(obj?: any) {
    this.recurrenceType = obj && obj.recurrenceType || null;
    this.recurEvery = obj && obj.recurEvery;
    this.selectedDaysOfWeek = obj && obj.selectedDaysOfWeek || [];
  }
}
