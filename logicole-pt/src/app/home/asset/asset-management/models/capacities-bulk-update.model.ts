import {Capacity} from './capacity.model';

export class CapacitiesBulkUpdate {
  public updateAction: string;
  public capacity: Capacity;

  constructor(obj?: any) {
    this.updateAction = obj && obj.updateAction || '';
    this.capacity = (obj && obj.hasOwnProperty('capacity')) ? obj.capacity : new Capacity();
  }
}
