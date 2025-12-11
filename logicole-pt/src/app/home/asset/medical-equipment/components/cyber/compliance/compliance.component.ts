import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-compliance',
  templateUrl: './compliance.component.html'
})

export class ComplianceComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isComplianceEditable: boolean = true;
  public isComplianceEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelComplianceEdit() {
    this.isComplianceEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditComplianceInformation() {
    this.isComplianceEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveComplianceInformation() {
    this.isComplianceEditing = false;
  }
}
