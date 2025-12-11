import {Component, Input, OnInit} from '@angular/core';

@Component({
  selector: 'lc-floor-plan-patterns',
  templateUrl: './lc-floor-plan-patterns.component.html'
})
export class LcFloorPlanPatternsComponent implements OnInit {

  @Input() public fill: string = '#FFFFFF';

  constructor() {

  }

  public ngOnInit() {
  }
}
