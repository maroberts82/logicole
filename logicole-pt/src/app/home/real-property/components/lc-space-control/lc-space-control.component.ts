import {Component, Input, OnInit} from '@angular/core';
import {SpaceRef} from '../../space/models/space-ref.model';

@Component({
  selector: 'lc-space-control',
  templateUrl: './lc-space-control.component.html'
})
export class LcSpaceControlComponent implements OnInit {
  @Input() public collapsed: boolean = false;
  @Input() public spaceRefList: SpaceRef[] = [];
  constructor() { }

  public ngOnInit() {
  }

}
