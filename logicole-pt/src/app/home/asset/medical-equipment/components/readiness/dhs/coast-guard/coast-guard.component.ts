import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../../services/util.service';
import {Asset} from '../../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-coast-guard',
  templateUrl: './coast-guard.component.html'
})

export class CoastGuardComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isCoastGuardEditable: boolean = true;
  public isCoastGuardEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelCoastGuardEdit() {
    this.isCoastGuardEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditCoastGuardInformation() {
    this.isCoastGuardEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveCoastGuardInformation() {
    this.isCoastGuardEditing = false;
  }
}
