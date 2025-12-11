import {Component, Input, OnInit} from '@angular/core';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'medical-equipment-loss-summary',
  templateUrl: './loss-summary.component.html',
  styles: []
})
export class LossSummaryComponent implements OnInit {
  @Input() public medicalEquipmentList: Array<Asset> = [];
  @Input() public title: string = 'Selected Equipment for Loss';

  constructor() { }

  public ngOnInit() {
  }

}
