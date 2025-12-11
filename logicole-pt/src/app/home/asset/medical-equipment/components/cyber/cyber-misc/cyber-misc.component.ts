import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-cyber-misc',
  templateUrl: './cyber-misc.component.html'
})

export class CyberMiscComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isCyberMiscEditable: boolean = true;
  public isCyberMiscEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelCyberMiscEdit() {
    this.isCyberMiscEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }


  public onEditCyberMiscInformation() {
    this.isCyberMiscEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveCyberMiscInformation() {
    this.isCyberMiscEditing = false;
  }
}
