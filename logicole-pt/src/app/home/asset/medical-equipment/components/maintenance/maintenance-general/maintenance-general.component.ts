import {Component, OnInit} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {TextValue} from '../../../../../../models/text-value.model';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {Asset} from '../../../../asset-management/models/asset.model';


@Component({
  selector: 'lc-maintenance-general',
  templateUrl: './maintenance-general.component.html'
})

export class MaintenanceGeneralComponent implements OnInit {

  public equipmentCopy: Asset;

  public maOptions: TextValue[] = [];
  public maintenanceAssessmentOptions: TextValue[] = [];
  public ogaOptions: TextValue[] = [];
  public operationalStatusOptions: TextValue[] = [];
  public scheduledTeamOptions: TextValue[] = [];
  public siteOptions: TextValue[] = [];
  public technicianOptions: TextValue[] = [];
  public unScheduledTeamOptions: TextValue[] = [];

  public collapsed: boolean = false;
  public isLoadingCommonModels: boolean = false;
  public isLoadingMAs: boolean = false;
  public isLoadingMaintenanceAssessments: boolean = false;
  public isLoadingOGAs: boolean = false;
  public isLoadingOperationalStatus: boolean = false;
  public isLoadingScheduledTeams: boolean = false;
  public isLoadingSites: boolean = false;
  public isLoadingTechnicians: boolean = false;
  public isLoadingUnscheduledTeams: boolean = false;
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

  public onOGAChange(id: String) {
  }

  public onMAChange(id: String) {
  }

  public onMaintenanceAssessmentChange(id: String) {
  }

  public onSaveGeneralInformation() {
    this.isGeneralEditing = false;
  }

  public onScheduledTeamChange(id: String) {
  }

  public onTechnicianChange(id: String) {
  }

  public onUnscheduledTeamChange(id: String) {
  }
}
