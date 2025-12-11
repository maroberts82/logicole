import {Injectable} from '@angular/core';
import {Floor} from '../space/models/floor.model';
import {FacilityFloorsViewMode} from '../models/facility-floors-view-mode.model';

@Injectable({
  providedIn: 'root'
})
export class FloorService {
  public selectedFloor: Floor = new Floor();
  public selectedFloorId: string = '';
  public viewMode: FacilityFloorsViewMode = FacilityFloorsViewMode.ViewGridMode;

  constructor() {
  }

  public setSelectedFloor(floor: Floor): void {
    this.selectedFloor = new Floor(floor);
  }
}
