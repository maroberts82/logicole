import {Component, Input, OnInit} from '@angular/core';
import {Floor} from 'app/home/real-property/space/models/floor.model';

@Component({
  selector: 'lc-facility-floor-header',
  templateUrl: './facility-floor-header.component.html'
})
export class FacilityFloorHeaderComponent implements OnInit {

  @Input() public floor: Floor;

  constructor() {
  }

  public ngOnInit() {
  }

}
