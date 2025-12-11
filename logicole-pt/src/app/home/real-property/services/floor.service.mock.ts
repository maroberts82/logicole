import {Floor} from '../space/models/floor.model';
import {FacilityFloorsViewMode} from '../models/facility-floors-view-mode.model';

export class FloorServiceMock {
  public selectedFloor: Floor = new Floor();
  public selectedFloorId: string = '';
  public viewMode: FacilityFloorsViewMode = FacilityFloorsViewMode.ViewGridMode;

  constructor() {
  }

  public setSelectedFloor(floor: Floor): void {
    this.selectedFloor = floor;
  }
}

