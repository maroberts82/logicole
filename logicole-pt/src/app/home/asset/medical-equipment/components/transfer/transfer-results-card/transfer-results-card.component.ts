import {Component, Input, OnInit} from '@angular/core';
import {Asset} from '../../../../asset-management/models/asset.model';
import {OrganizationRef} from '@lc-app-models';

@Component({
  selector: 'medical-equipment-transfer-results-card',
  templateUrl: './transfer-results-card.component.html',
  styles: []
})
export class TransferResultsCardComponent implements OnInit {
  @Input() public header: string = '';
  @Input() public medicalEquipmentList: Array<Asset> = [];
  @Input() public isLoading: boolean;

  public medicalEquipmentResultsTitle: string = 'Results for Medical Equipment Transfer';

  constructor() { }

  public ngOnInit() {
  }

}
