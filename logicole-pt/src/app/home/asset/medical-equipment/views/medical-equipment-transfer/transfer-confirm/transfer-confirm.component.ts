import { Component, OnInit } from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {LoggerService} from '@lc-logger-service';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {Asset} from '../../../../asset-management/models/asset.model';
import {OrganizationRef} from '@lc-app-models';

@Component({
  selector: 'medical-equipment-transfer-confirm',
  templateUrl: './transfer-confirm.component.html',
  styles: []
})
export class TransferConfirmComponent implements OnInit {
  public medicalEquipment: Asset;
  public medicalEquipmentList: Array<Asset> = [];
  public toOrganization: OrganizationRef = new OrganizationRef();
  public toCustomer: OrganizationRef = new OrganizationRef();
  public isLoadingMedicalEquipment: boolean = false;

  constructor(private navigationService: StateNavigationService,
              private transition: Transition,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransitionParams();
  }

  private getTransitionParams() {
    const params = this.transition.params();
    if (params && params.medicalEquipment) {
      this.medicalEquipment = params.medicalEquipment;
      this.medicalEquipmentList = Array.of(params.medicalEquipment);
      this.toOrganization = params.toOrganization;
      this.toCustomer = params.toCustomer;
    } else {
      this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  public goToMedicalEquipmentResults(): void {
    const medicalEquipment: Asset = this.medicalEquipment;
    const toOrganization: OrganizationRef = this.toOrganization;
    const toCustomer: OrganizationRef = this.toCustomer;
    this.navigationService.navigateToStateWithDataParameters(
      RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_RESULTS, { medicalEquipment, toOrganization, toCustomer  }
    );
  }

  public goBack(): void {
    const medicalEquipment: Asset = this.medicalEquipment;
    const toOrganization: OrganizationRef = this.toOrganization;
    const toCustomer: OrganizationRef = this.toCustomer;
    this.navigationService.navigateToStateWithDataParameters(
      RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_TRANSFER_SELECT, { medicalEquipment, toOrganization, toCustomer }
    );
  }

}
