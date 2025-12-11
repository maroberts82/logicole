import {ChangeDetectorRef, Component, EventEmitter, OnDestroy, OnInit, Output} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {Review} from '../../models/review.model';
import {RequestApiService} from '../../services/request-api.service';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {TrainingItem} from '../../models/training-item.model';
import {ExtraItem} from '../../models/extra-item.model';
import {ElementConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-maintenance-content',
  templateUrl: './maintenance-content.component.html'
})
export class MaintenanceContentComponent implements OnInit, OnDestroy {

  public maintenanceSectionName = RequestSection.MAINTENANCE_INFORMATION;
  public comment: string;
  public installationRequired: boolean;
  public literatureTypes: Array<any> = [];
  public provideMaintenance: boolean;
  public tmdeRequired: boolean;
  public trainingLocations: Array<any> = [];
  public errorMsg: string;
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_MAINTENANCE;
  public review: Review;
  public collapsed = true;
  public installationOptions = ['Extended', 'Turnkey', 'In House'];
  @Output() public submitReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public holdReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cdr: ChangeDetectorRef,
              private notificationService: NotificationService,
              public requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.subscribeToBuildRequestRefresh();
    this.setInitFields();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setInitFields(): void {
    this.loadTrainingLocations();
    this.loadLiteratureTypes();
    this.setBooleanFlags();
    this.verifyMaintenanceForm();
  }

  public subscribeToBuildRequestRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.buildRequest$,
      this.refreshMaintComponent.bind(this)
    );
  }

  public refreshMaintComponent(): void {
    this.cdr.detectChanges();
    this.requestService.request.maintenanceInformation.estimatedAnnualServiceCost = null;
    this.setInitFields();
  }

  public saveMaintenance(): void {
    if (this.requestService.request.requestInformation.requestTitle) {
      this.requestService.saveMaintenance();
    }
  }

  private loadLiteratureTypes(): void {
    this.requestApiService.getLiteratureTypes().subscribe(types => {
      this.literatureTypes = this.utilService.sortByName(types, 'literatureTypeTx').map(type => type.literatureTypeTx);
    });
  }

  private loadTrainingLocations(): void {
    this.requestApiService.getTrainingLocations().subscribe(types => {
      this.trainingLocations = this.utilService.sortByName(types, 'trainingLocationTypeTx').map(type => type.trainingLocationTypeTx);
    });
  }

  private setBooleanFlags(): void {
    this.provideMaintenance = !!this.requestService.request.maintenanceInformation.maintenanceExplanation;
    this.tmdeRequired = !!this.requestService.request.maintenanceInformation.tmdeRequired;
    this.installationRequired = !!this.requestService.request.maintenanceInformation.installationRequired;
  }

  public setAcceptanceInspection(): void {
    if (!this.requestService.request.maintenanceInformation.acceptanceInspection) {
      this.requestService.request.maintenanceInformation.maintProvidedByContract = false;
      this.requestService.request.maintenanceInformation.maintProvidedByGovtAgency = false;
      this.requestService.request.maintenanceInformation.maintProvidedByOrganization = false;
      this.requestService.request.maintenanceInformation.maintenanceActivity = '';
      this.requestService.request.maintenanceInformation.estimatedAnnualServiceCost = null;
    }
    this.verifyMaintenanceForm();
  }

  public verifyMaintenanceForm(): void {
    // When this is set to false we want to clear out the requirements entered
    if (!this.installationRequired) {
      this.requestService.request.maintenanceInformation.installationRequired = '';
      this.requestService.request.maintenanceInformation.installationRequirements = [];
    }
    if (!this.tmdeRequired) {
      this.requestService.request.maintenanceInformation.tmdeRequired = '';
    }
    this.requestService.verifyMaintenanceForm(this.installationRequired,
      this.provideMaintenance,
      this.tmdeRequired);
  }

  public getSupportTechs(): TrainingItem[] {
    return this.requestService.request.requestInformation.training.filter(trainee => trainee.trainees === 'Support Tech');
  }

  public getRepairParts(): ExtraItem[] {
    return this.requestService.request.requestInformation.extraItems.filter(part => part.type === 'Repair Part');
  }

  public submitReview(formValid: boolean): void {
    this.submitReviewClicked.emit(formValid);
  }

  public holdReview(): void {
    this.holdReviewClicked.emit();
  }

}
