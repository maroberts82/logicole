import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {FacilityService} from '../../../services/facility.service';
import {FloorService} from '../../../services/floor.service';
import {FacilityFloorsViewMode} from '../../../models/facility-floors-view-mode.model';
import {Facility} from '../../../models/facility.model';

@Component({
  selector: 'lc-facility-floors',
  templateUrl: './facility-floors.component.html'
})
export class FacilityFloorsComponent implements OnInit {

  @Input() public facility: Facility;
  @Output() public showBackButtonChanged: EventEmitter<boolean> = new EventEmitter<boolean>();

  constructor(public facilityService: FacilityService,
              public floorService: FloorService) {
  }

  public ngOnInit() {
    this.floorService.viewMode = FacilityFloorsViewMode.ViewGridMode;
  }

  public showGrid(): boolean {
    return (this.floorService.viewMode === FacilityFloorsViewMode.ViewGridMode);
  }

  public showViewFloorplans(): boolean {
    return (this.floorService.viewMode === FacilityFloorsViewMode.ViewFloorplanMode);
  }

  public onViewModeChanged(newViewMode: FacilityFloorsViewMode): void {
    this.floorService.viewMode = newViewMode;
    if (this.showBackButtonChanged) {
      if (this.floorService.viewMode === FacilityFloorsViewMode.ViewGridMode) {
        this.showBackButtonChanged.emit(true);
      } else {
        this.showBackButtonChanged.emit(false);
      }
    }
  }
}
