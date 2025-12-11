import {MeasurementUnit} from './measurement-unit.model';

export class ComponentSubtypeRef {
  public id: string;
  public description: string;
  public measurementUnit: MeasurementUnit;

  constructor(obj?: ComponentSubtypeRef) {
    this.id = obj && obj.id || null;
    this.description = obj && obj.description || null;
    this.measurementUnit = obj && obj.measurementUnit;
  }
}
