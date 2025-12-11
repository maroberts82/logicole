export class Inventory {

  public cycle: string;
  public lastDate: Date;
  public nextDate: Date;
  public subAssemblageCount: number;
  public daysUntilDue: string;
  public isPastDue: boolean;

  constructor(obj?: any) {
    this.cycle = obj && obj.cycle || '';
    this.lastDate = obj && obj.lastDate || null;
    this.nextDate = obj && obj.nextDate || null;
    this.subAssemblageCount = obj && obj.subAssemblageCount || '';
    this.daysUntilDue = obj && obj.daysUntilDue || '';
    this.isPastDue = obj && obj.isPastDue || null;
  }
}
