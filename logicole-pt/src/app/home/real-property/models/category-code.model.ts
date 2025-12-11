import {FacCodeRef} from './fac-code-ref.model';
import {MeasurementUnit} from './measurement-unit.model';

export class CategoryCode {
  public id: string;
  public serviceAgencyCode: string;
  public code: string;
  public name: string;
  public isRetired: boolean;
  public primaryUomCode: string;
  public uom1Code: string;
  public uom2Code: string;
  public uom3Code: string;
  public facCodeRef: FacCodeRef;

  // PT use only
  public serviceAgencyName: string;
  public associatedMeasurementUnits: MeasurementUnit[];

  constructor(obj?: CategoryCode) {
    this.id = obj && obj.id || '';
    this.serviceAgencyCode = obj && obj.serviceAgencyCode || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
    this.isRetired = obj && obj.isRetired || false;
    this.primaryUomCode = obj && obj.primaryUomCode || '';
    this.uom1Code = obj && obj.uom1Code || '';
    this.uom2Code = obj && obj.uom2Code || '';
    this.uom3Code = obj && obj.uom3Code || '';
    if (obj && obj.facCodeRef) {
      this.facCodeRef = new FacCodeRef(obj.facCodeRef);
    } else {
      this.facCodeRef = new FacCodeRef();
    }

    this.serviceAgencyName = obj && obj.serviceAgencyName || '';
    if (obj && obj.associatedMeasurementUnits) {
      this.associatedMeasurementUnits = [];
      for (let i = 0; i < obj.associatedMeasurementUnits.length; i++) {
        this.associatedMeasurementUnits.push(obj.associatedMeasurementUnits[i]);
      }
    } else {
      this.associatedMeasurementUnits = [];
    }
  }
}
