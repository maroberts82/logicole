import {RoomDiscrepancy} from './room-discrepancy.model';

export class FloorPlanDiscrepancy {
  public installationName: string = '';
  public facilityName: string = '';
  public floorId: string = '';
  public roomDiscrepancies: Array<RoomDiscrepancy> = [];
  public isCurrent: boolean;
  public discrepancyDate: Date;
  public discrepancyUser: string = '';

  constructor(obj?: FloorPlanDiscrepancy) {
    this.installationName = obj && obj.installationName || '';
    this.facilityName = obj && obj.facilityName || '';
    this.floorId = obj && obj.floorId || '';
    this.roomDiscrepancies = obj && obj.roomDiscrepancies || [];
    this.isCurrent = obj && obj.isCurrent || false;
    this.discrepancyDate = obj && obj.discrepancyDate || null;
    this.discrepancyUser = obj && obj.discrepancyUser || '';
  }
}
