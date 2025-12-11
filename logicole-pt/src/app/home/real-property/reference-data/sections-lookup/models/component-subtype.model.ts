import {OrganizationRef} from '@lc-app-models';
import {MeasurementUnit} from './measurement-unit.model';

export class ComponentSubtype {
  public id: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;
  public measurementUnit: MeasurementUnit;

  constructor(obj?: ComponentSubtype) {
    this.id = obj && obj.id || null;
    this.description = obj && obj.description || null;
    this.managedByNodeRef = (obj && obj.managedByNodeRef) ? new OrganizationRef(obj.managedByNodeRef) : new OrganizationRef();
    this.measurementUnit = obj && obj.measurementUnit;
  }
}
