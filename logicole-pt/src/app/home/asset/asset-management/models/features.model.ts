import {Specifications} from './specifications.model';
import {Capacity} from './capacity.model';
import {HazardTypeRef} from '../../../real-property/space/models/hazard-type-ref.model';

export class Features {
  public capacity: Array<Capacity> = [];
  public specifications: Array<Specifications> = [];
  public hazards: Array<string> = [];

  constructor(obj?: any) {
    this.capacity = (obj && obj.hasOwnProperty('capacity'))
      ? obj.capacity.map(capacity => new Capacity(capacity))
      : [];
    this.specifications = (obj && obj.hasOwnProperty('specifications'))
      ? obj.specifications.map(specification => new Specifications(specification))
      : [];
    this.hazards = (obj && obj.hasOwnProperty('hazards')) ? obj.hazards : [];
  }

}
