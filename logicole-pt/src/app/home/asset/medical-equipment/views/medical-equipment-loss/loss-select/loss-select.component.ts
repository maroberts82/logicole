import {Component, OnInit, ViewChild} from '@angular/core';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {LoggerService} from '@lc-logger-service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '../../../../../../services/core';
import {LossInformationComponent} from '../../../components/loss/loss-information/loss-information.component';
import {UtilService} from '../../../../../../services/util.service';
import {MedicalEquipmentLossRequest} from '../../../models/medical-equipment-loss-request.model';

@Component({
  selector: 'medical-equipment-loss-select',
  templateUrl: './loss-select.component.html',
  styles: []
})
export class LossSelectComponent implements OnInit {
  @ViewChild('lossInformationComponent', {static: true})
  public lossInformationComponent: LossInformationComponent;

  public medicalEquipment: Asset;
  public medicalEquipmentList: Array<Asset>;
  public medicalEquipmentLossRequest: MedicalEquipmentLossRequest = new MedicalEquipmentLossRequest();

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private transition: Transition,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
  }

  private getTransitionParams(params): void {
    if (params && params.medicalEquipment) {
      this.medicalEquipment = params.medicalEquipment;
      this.medicalEquipmentLossRequest = params.medicalEquipmentLossRequest;
      this.medicalEquipmentList = Array.of(this.medicalEquipment);
    } else {
      this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  public goToMedicalEquipmentLossConfirm(): void {
    const lossInformationComponent: LossInformationComponent = this.lossInformationComponent;
    const lossInformationForm: NgForm = this.lossInformationComponent.lossInformationForm;
    if (lossInformationForm.valid) {
      const medicalEquipmentLossRequest = new MedicalEquipmentLossRequest({
        transactionReasonRef: lossInformationComponent.transactionReasonRef,
        formNumber: lossInformationComponent.formNumber,
        isTransportationRequired: lossInformationComponent.isTransportationRequired,
        receivingAgency: lossInformationComponent.receivingAgency,
        remarks: lossInformationComponent.remarks,
        routingIdentifierCode: lossInformationComponent.routingIdentifierCode,
        dodaacOrganizationName: lossInformationComponent.dodaacOrganizationName
      });
      this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_LOSS_CONFIRM, {
        medicalEquipmentLossRequest,
        'medicalEquipment': this.medicalEquipment,
      });
    } else {
      const errorMsg: string = this.utilService.getFormValidationError(lossInformationForm);
      this.notificationService.errorMsgWithHtml(errorMsg);
    }
  }

  public goBack(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, {
      'id': this.medicalEquipment.id
    });
  }

}
