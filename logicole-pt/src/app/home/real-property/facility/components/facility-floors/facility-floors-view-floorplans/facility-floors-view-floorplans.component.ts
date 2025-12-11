import {Component, Input, OnInit} from '@angular/core';
import {FloorService} from 'app/home/real-property/services/floor.service';
import {Floor} from 'app/home/real-property/space/models/floor.model';
import {FacilityFloorsViewMode} from '../../../../models/facility-floors-view-mode.model';

@Component({
  selector: 'lc-facility-floors-view-floorplans',
  templateUrl: './facility-floors-view-floorplans.component.html'
})
export class FacilityFloorsViewFloorplansComponent implements OnInit {

  @Input() public floor: Floor;

  public collapsed: boolean = false;

  constructor(private floorService: FloorService) {
  }

  public ngOnInit() {

  }

  public onCloseClicked(): void {
    this.floorService.viewMode = FacilityFloorsViewMode.ViewGridMode;
  }
}

