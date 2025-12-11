import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-air-force',
  templateUrl: './air-force.component.html'
})

export class AirForceComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isAirForceEditable: boolean = true;
  public isAirForceEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelAirForceEdit() {
    this.isAirForceEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditAirForceInformation() {
    this.isAirForceEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveAirForceInformation() {
    this.isAirForceEditing = false;
  }
}
