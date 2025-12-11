import {Component, OnInit} from '@angular/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-license',
  templateUrl: './license.component.html'
})

export class LicenseComponent implements OnInit {

  public equipmentCopy: Asset;

  public mediumOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLicenseEditable: boolean = true;
  public isLicenseEditing: boolean = false;
  public isLoadingMediums: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelLicenseEdit() {
    this.isLicenseEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onEditLicenseInformation() {
    this.isLicenseEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onMediumChange(id: String) {
  }

  public onSaveLicenseInformation() {
    this.isLicenseEditing = false;
  }
}
