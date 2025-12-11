import {Component, OnInit} from '@angular/core';
import {TextValue} from '../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {UtilService} from '../../../../../../services/util.service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {FundCodeRef} from '../../../../../finance/models/fund-code-ref.model';

@Component({
  selector: 'lc-approval-gain',
  templateUrl: './approval-gain.component.html'
})

export class ApprovalGainComponent implements OnInit {
  public collapsed: boolean = false;
  public isApprovalGainEditing: boolean = false;
  public isLoadingAcquisitionSpecialties: boolean = false;
  public isLoadingSOSs: boolean = false;

  public acquisitionSpecialtyOptions: TextValue[] = [];
  public equipmentCopy: Asset;
  public sosOptions: TextValue[] = [];

  constructor(public medicalEquipmentService: MedicalEquipmentService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public onCancelApprovalGainEdit() {
    this.isApprovalGainEditing = false;
    this.medicalEquipmentService.editingAnyComponent = false;
    this.medicalEquipmentService.selectedEquipment = this.equipmentCopy;
  }

  public onAcquisitionSpecialtyChange() {
  }

  public onEditApprovalGainInformation() {
    this.isApprovalGainEditing = true;
    this.medicalEquipmentService.editingAnyComponent = true;
    this.equipmentCopy = this.utilService.deepCopy(this.medicalEquipmentService.selectedEquipment);
  }

  public onSaveApprovalGainInformation() {
    this.isApprovalGainEditing = false;
  }

  public onSOSChange() {
  }
}
