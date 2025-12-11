import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {takeUntil} from 'rxjs/operators';
import {RouteMedicalEquipmentConstants} from '../../constants/route-medical-equipment.constants';
import {NotificationService} from '@lc-services/*';
import {EquipmentSoftwareInfoComponent} from '../../components/equipment-software-info/equipment-software-info.component';
import {EquipmentSoftwareLicenseComponent} from '../../components/equipment-software-license/equipment-software-license.component';
import {UtilService} from '../../../../../services/util.service';
import {MedicalEquipmentSoftware} from '../../models/medical-equipment-software.model';

@Component({
  selector: 'lc-medical-equipment-software-new',
  templateUrl: './medical-equipment-software-new.component.html',
  styleUrls: []
})
export class MedicalEquipmentSoftwareNewComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild(EquipmentSoftwareInfoComponent, { static: true }) public softwareInfoComponent: EquipmentSoftwareInfoComponent;
  @ViewChild(EquipmentSoftwareLicenseComponent, { static: true }) public softwareLicenseComponent: EquipmentSoftwareLicenseComponent;

  constructor(private navigationService: StateNavigationService,
              private medicalEquipmentService: MedicalEquipmentService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.medicalEquipmentService.selectedSoftware = new MedicalEquipmentSoftware();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.softwareInfoComponent.editGeneralInformationForm.valid && this.softwareLicenseComponent.softwareLicenseForm.valid) {
      this.medicalEquipmentService.saveEquipmentSoftware(this.medicalEquipmentService.selectedSoftware)
        .pipe(takeUntil(this.destroy$))
        .subscribe(record => {
          this.notificationService.successMsg('Medical Equipment Software created');
          this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_DETAILS,
            {
              'id': record.id
            });
        });
    } else {
      let errorMessage: string = '';
      if (!this.softwareInfoComponent.editGeneralInformationForm.valid) {
        errorMessage += this.utilService.getFormValidationError(this.softwareInfoComponent.editGeneralInformationForm);
      }
      if (!this.softwareLicenseComponent.softwareLicenseForm.valid) {
        errorMessage += this.utilService.getFormValidationError(this.softwareLicenseComponent.softwareLicenseForm);
      }
      this.notificationService.errorMsgWithHtml(errorMessage);
    }
  }

}
