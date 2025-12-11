import {OccupantRef} from './occupant-ref.model';

export class RoomOccupancy {
  public isPrimary: boolean = false;
  public sharedSpace: number = 0;
  public occupantRef: OccupantRef;

  // PT only
  public isMarkedForDelete: boolean = false;

  constructor(obj?: RoomOccupancy) {
    this.isPrimary = obj && obj.isPrimary || false;
    this.sharedSpace = obj && obj.sharedSpace || 0;
    this.occupantRef = obj && obj.occupantRef || new OccupantRef();

    // PT only
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
