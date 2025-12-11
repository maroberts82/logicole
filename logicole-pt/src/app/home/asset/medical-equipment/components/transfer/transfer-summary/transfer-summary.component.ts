import {Component, Input, OnInit} from '@angular/core';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'medical-equipment-transfer-summary',
  templateUrl: './transfer-summary.component.html',
  styles: []
})
export class TransferSummaryComponent implements OnInit {
  @Input() public medicalEquipmentList: Array<Asset> = [];

  public selectedMedicalEquipmentTitle: string = 'Selected Equipment for Transfer';

  constructor() { }

  public ngOnInit() {

  }

}
