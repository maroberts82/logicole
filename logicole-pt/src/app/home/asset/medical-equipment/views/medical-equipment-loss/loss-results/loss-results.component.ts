import {Component, OnInit} from '@angular/core';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {LoggerService} from '@lc-logger-service';
import {Asset} from '../../../../asset-management/models/asset.model';
import {finalize} from 'rxjs/operators';
import {Observable, of} from 'rxjs';
import {MedicalEquipmentLossRequest} from '../../../models/medical-equipment-loss-request.model';

@Component({
  selector: 'medical-equipment-loss-results',
  templateUrl: './loss-results.component.html',
  styles: []
})
export class LossResultsComponent implements OnInit {
  public medicalEquipment: Asset = new Asset();
  public medicalEquipmentList$: Observable<Array<Asset>> = of([]);
  public medicalEquipmentLossRequest: MedicalEquipmentLossRequest = new MedicalEquipmentLossRequest();

  public isLoadingMedicalEquipment: boolean = false;

  constructor(private medicalEquipmentService: MedicalEquipmentService,
              private navigationService: StateNavigationService,
              private transition: Transition,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
    this.saveMedicalEquipmentLoss();
  }

  private getTransitionParams(params): void {
    if (params && params.medicalEquipment && params.medicalEquipmentLossRequest) {
      this.medicalEquipment = params.medicalEquipment;
      this.medicalEquipmentLossRequest = params.medicalEquipmentLossRequest;
    } else {
      this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  private saveMedicalEquipmentLoss(): void {
    this.isLoadingMedicalEquipment = true;
    this.medicalEquipmentLossRequest.ids = Array.of(this.medicalEquipment.id);
    this.medicalEquipmentList$ = this.medicalEquipmentService.saveMedicalEquipmentLoss(this.medicalEquipmentLossRequest)
      .pipe(finalize(() => this.isLoadingMedicalEquipment = false));
  }

  public goToMedicalEquipmentDetails(): void {
    const id: string = this.medicalEquipment.id;
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, { id });
  }

}
