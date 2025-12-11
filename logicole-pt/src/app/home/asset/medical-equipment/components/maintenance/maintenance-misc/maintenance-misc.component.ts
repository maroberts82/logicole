import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-maintenance-misc',
  templateUrl: './maintenance-misc.component.html'
})

export class MaintenanceMiscComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isMiscEditable: boolean = true;
  public isMiscEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelMiscEdit() {
    this.isMiscEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditMiscInformation() {
    this.isMiscEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveMiscInformation() {
    this.isMiscEditing = false;
  }
}
