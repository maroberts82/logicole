import {Assemblage} from '../models/assemblage.model';

export class AssemblageInventoryCycleServiceMock {

  constructor() { }

  public calculateNextInventoryDue(inventoryCycle: string, lastDate: Date): Date {
    return new Date();
  }

  public calculateDaysUntilInventoryDue(assemblage: Assemblage): string {
    return '';
  }
}
