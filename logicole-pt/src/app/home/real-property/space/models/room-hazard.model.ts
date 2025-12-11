import {HazardTypeRef} from './hazard-type-ref.model';

export class RoomHazard {
  public hazardTypeRef: HazardTypeRef;
  public comments: string;

  constructor(obj?: RoomHazard) {
    this.hazardTypeRef = obj && obj.hazardTypeRef || new HazardTypeRef();
    this.comments = obj && obj.comments || '';
  }
}
