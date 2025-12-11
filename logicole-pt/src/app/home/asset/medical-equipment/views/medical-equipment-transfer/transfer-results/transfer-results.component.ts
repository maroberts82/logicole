import {Component, OnInit} from '@angular/core';
import {RouteMedicalEquipmentConstants} from '../../../constants/route-medical-equipment.constants';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {Transition} from '@uirouter/core';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {LoggerService} from '@lc-logger-service';
import {Observable, of} from 'rxjs';
import {finalize} from 'rxjs/operators';
import {MedicalEquipmentTransferRequest} from '../../../models/medical-equipment-transfer-request.model';
import {Asset} from '../../../../asset-management/models/asset.model';
import {OrganizationRef} from '@lc-app-models';

@Component({
  selector: 'medical-equipment-transfer-results',
  templateUrl: './transfer-results.component.html',
  styles: []
})
export class TransferResultsComponent implements OnInit {
  public medicalEquipment: Asset;
  public medicalEquipmentList$: Observable<Array<Asset>> = of([]);

  public toOrganization: OrganizationRef = new OrganizationRef();
  public toCustomer: OrganizationRef = new OrganizationRef();

  public isLoadingMedicalEquipment: boolean = false;

  constructor(private navigationService: StateNavigationService,
              private transition: Transition,
              private medicalEquipmentService: MedicalEquipmentService,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.getTransitionParams(this.transition.params());
    this.saveMedicalEquipmentTransfer();
  }

  private getTransitionParams(params): void {
    if (params && params.medicalEquipment) {
      this.medicalEquipment = params.medicalEquipment;
      this.toOrganization = params.toOrganization;
      this.toCustomer = params.toCustomer;
    } else {
      this.navigationService.navigateTo(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_MANAGEMENT);
    }
  }

  private saveMedicalEquipmentTransfer(): void {
    this.isLoadingMedicalEquipment = true;
    const medicalEquipmentTransferRequest = new MedicalEquipmentTransferRequest({
      ids: Array.of(this.medicalEquipment.id),
      organizationRef: this.toOrganization,
      customerRef: this.toCustomer
    });
    this.medicalEquipmentList$ = this.medicalEquipmentService.saveMedicalEquipmentTransfer(medicalEquipmentTransferRequest)
      .pipe(finalize(() => this.isLoadingMedicalEquipment = false));
  }

  public goToMedicalEquipmentDetails(): void {
    const id: string = this.medicalEquipment.id;
    this.navigationService.navigateToStateWithDataParameters(RouteMedicalEquipmentConstants.MEDICAL_EQUIPMENT_DETAILS, { id });
  }

}
