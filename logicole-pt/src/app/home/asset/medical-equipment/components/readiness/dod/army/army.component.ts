import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-army',
  templateUrl: './army.component.html'
})

export class ArmyComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isArmyEditable: boolean = true;
  public isArmyEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelArmyEdit() {
    this.isArmyEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditArmyInformation() {
    this.isArmyEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveArmyInformation() {
    this.isArmyEditing = false;
  }
}
