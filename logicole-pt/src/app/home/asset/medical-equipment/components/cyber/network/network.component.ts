import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-network',
  templateUrl: './network.component.html'
})

export class NetworkComponent implements OnInit {

  public equipmentCopy: Asset;

  public connectionTypeOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLoadingConnectionTypes: boolean = false;

  public isNetworkEditable: boolean = true;
  public isNetworkEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelNetworkEdit() {
    this.isNetworkEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onConnectionTypeChange(id: String) {
  }

  public onEditNetworkInformation() {
    this.isNetworkEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveNetworkInformation() {
    this.isNetworkEditing = false;
  }
}
