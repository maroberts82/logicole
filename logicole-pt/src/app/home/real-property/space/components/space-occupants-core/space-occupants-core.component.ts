import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {SpaceClassificationComponent} from '../space-core/space-classification/space-classification.component';
import {SpaceOccupantDetailComponent} from './space-occupants-detail/space-occupants-detail.component';

@Component({
  selector: 'lc-space-occupants-core',
  templateUrl: './space-occupants-core.component.html',
  styles: []
})
export class SpaceOccupantsCoreComponent implements OnInit {

  @Input() public newOccupant: boolean = false;

  @ViewChild('spaceOccupantsDetail', {static: true}) public spaceOccupantsDetail: SpaceOccupantDetailComponent;

  constructor() {}

  public ngOnInit() {}
}
