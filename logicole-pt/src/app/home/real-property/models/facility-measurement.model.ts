import {MeasurementTypeRef} from './measurement-type-ref.model';
import {FacilityRef} from './facility-ref.model';

export class FacilityMeasurement {
  public id: string;
  public facilityRef: FacilityRef;
  public measurementTypeRef: MeasurementTypeRef;
  public value: number = 0;
  public uomCode: string = ''; // Unit of Measure

  // PT only
  public isMarkedForDelete: boolean = false;

  constructor(obj?: FacilityMeasurement) {
    this.id = obj && obj.id || '';
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.measurementTypeRef = obj && obj.measurementTypeRef || new MeasurementTypeRef();
    this.value = obj && obj.value || 0;
    this.uomCode = obj && obj.uomCode || '';

    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
