import {RecurrenceType} from '../../../../models/recurrence/recurrence-type.model';
import {OrganizationRef} from '@lc-app-models';

export class FrequencyRef {

  public id: string;
  public name: string;
  public recurEvery: number;
  public recurrenceType: RecurrenceType;
  public managedByNodeRef: OrganizationRef;
  public rollupPriority: number;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.recurEvery = obj && obj.recurEvery;
    this.recurrenceType = obj && obj.recurrenceType;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.rollupPriority = obj && obj.rollupPriority;
  }
}
