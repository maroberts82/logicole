import {Component, OnInit, ViewChild} from '@angular/core';
import {Asset} from '../../../../asset-management/models/asset.model';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {LoggerService} from '@lc-logger-service';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {TransferToComponent} from '../../../components/transfer/transfer-to/transfer-to.component';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {NotificationService} from '../../../../../../services/core';
import {OrganizationRef} from '@lc-app-models';

@Component({
  selector: 'medical-equipment-transfer-select',
  templateUrl: './transfer-select.component.html',
  styles: []
})
export class TransferSelectComponent implements OnInit {
  public medicalEquipment: Asset;
  public toOrganization: OrganizationRef;
  public toCustomer: OrganizationRef;

  @ViewChild('transferToComponent')
  public transferToComponent: TransferToComponent;

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition,
              private utilService: UtilService,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
  }

  private getTransitionParams(params): void {
    if (params && params.medicalEquipment) {
      this.medicalEquipment = params.medicalEquipment;
      this.toOrganization = params.toOrganization || null;
      this.toCustomer = params.toCustomer || null;
    } else {
      this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  public goToMedicalEquipmentBulkUpdateConfirm(): void {
    const transferToComponent: TransferToComponent = this.transferToComponent;
    const transferToForm: NgForm = this.transferToComponent.transferToForm;
    if (transferToForm.valid) {
      this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_CONFIRM, {
        'medicalEquipment': this.medicalEquipment,
        'toOrganization': transferToComponent.toOrganization,
        'toCustomer': transferToComponent.toCustomer
      });
    } else {
      const errorMsg: string = this.utilService.getFormValidationError(transferToForm);
      this.notificationService.errorMsgWithHtml(errorMsg);
    }
  }

  public goBack(): void {
    const id = this.medicalEquipment.id;
    this.navigationService.navigateToStateWithDataParameters(
        RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, { id }
    );
  }

}
