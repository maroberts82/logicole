import {OrganizationRef} from '@lc-app-models';
import {Duration} from './duration.model';

export class MainAccountType {
  public id: any;
  public code: string;
  public description: string;
  public duration: Duration[];
  public availabilityTypeCode: string;
  public managedByNodeRef: OrganizationRef;

  public defaultDuration: number;
  public durations: number[];

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.duration = obj && obj.duration;
    this.availabilityTypeCode = obj && obj.availabilityTypeCode;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.defaultDuration = obj && obj.defaultDuration;
    this.durations = obj && obj.durations;
  }
}
