import {Component, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';

@Component({
  selector: 'lc-loan',
  templateUrl: './loan.component.html',
  styleUrls: ['./loan.component.scss']
})
export class LoanComponent implements OnInit {

  public equipmentCopy: Asset;

  public commonModelOptions: TextValue[] = [];
  public divisionOptions: TextValue[] = [];
  public manufacturerOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isLoadingdivisions: boolean = false;
  public isLoadingManufacturers: boolean = false;
  public isLoanEditable: boolean = true;
  public isLoanEditing: boolean = false;

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelLoanEdit() {
    this.isLoanEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onCommonModelChange(id: String) {
  }

  public onDivisionChange(id: String) {
  }

  public onEditLoanInformation() {
    this.isLoanEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onLoanChange(id: String) {
  }

  public onSaveLoanInformation() {
    this.isLoanEditing = false;
  }
}
