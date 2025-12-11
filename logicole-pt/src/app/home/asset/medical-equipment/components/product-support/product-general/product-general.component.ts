import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-product-general',
  templateUrl: './product-general.component.html'
})

export class ProductGeneralComponent implements OnInit {

  public equipmentCopy: Asset;

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isGeneralEditable: boolean = true;
  public isGeneralEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelGeneralEdit() {
    this.isGeneralEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditGeneralInformation() {
    this.isGeneralEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveGeneralInformation() {
    this.isGeneralEditing = false;
  }
}
