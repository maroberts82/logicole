import { Component, OnInit } from '@angular/core';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {LoggerService} from '@lc-logger-service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {MedicalEquipmentLossRequest} from '../../../models/medical-equipment-loss-request.model';

@Component({
  selector: 'lc-loss-confirm',
  templateUrl: './loss-confirm.component.html',
  styles: []
})
export class LossConfirmComponent implements OnInit {
  public medicalEquipment: Asset;
  public medicalEquipmentList: Array<Asset>;
  public medicalEquipmentLossRequest: MedicalEquipmentLossRequest;

  constructor(private navigationService: StateNavigationService,
              private transition: Transition,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
  }

  private getTransitionParams(params): void {
    if (params && params.medicalEquipment && params.medicalEquipmentLossRequest) {
      this.medicalEquipment = params.medicalEquipment;
      this.medicalEquipmentLossRequest = params.medicalEquipmentLossRequest;
      this.medicalEquipmentList = Array.of(this.medicalEquipment);
    } else {
      this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  public goToMedicalEquipmentLossResults(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_RESULTS, {
      'medicalEquipment': this.medicalEquipment,
      'medicalEquipmentLossRequest': this.medicalEquipmentLossRequest
    });
  }

  public goBack(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_SELECT, {
      'medicalEquipment': this.medicalEquipment,
      'medicalEquipmentLossRequest': this.medicalEquipmentLossRequest
    });
  }

}
