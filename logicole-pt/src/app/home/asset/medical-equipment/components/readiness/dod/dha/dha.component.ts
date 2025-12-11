import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-dha',
  templateUrl: './dha.component.html'
})

export class DhaComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isDHAEditable: boolean = true;
  public isDHAEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelDHAEdit() {
    this.isDHAEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditDHAInformation() {
    this.isDHAEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveDHAInformation() {
    this.isDHAEditing = false;
  }
}
