import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NomenclatureRequestDetailsComponent} from '../../components/nomenclature-request-details/nomenclature-request-details.component';
import {RouteConstants} from '@lc-constants/*';
import {ManufacturerRequest} from '../../models/manufacturer-request.model';
import {NomenclatureRequest} from '../../models/nomenclature-request.model';
import {ManufacturerRequestDetailsComponent} from '../../components/manufacturer-request-details/manufacturer-request-details.component';

@Component({
  selector: 'lc-new-classification-request',
  templateUrl: './new-classification-request.component.html'
})
export class NewClassificationRequestComponent implements OnInit , OnDestroy {

  public types: Array<string> = ['Manufacturer', 'Nomenclature'];
  public selectedType: string = '';

  @ViewChild('manufacturerRequestDetails')
  public manufacturerRequestDetails: ManufacturerRequestDetailsComponent;

  @ViewChild('nomenclatureRequestDetails', { static: false })
  public nomenclatureRequestDetails: NomenclatureRequestDetailsComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public classificationRequestService: ClassificationRequestService,
              private utilService: UtilService) { }

  public ngOnInit() {
    this.classificationRequestService.selectedManufacturerRequest = new ManufacturerRequest();
    this.classificationRequestService.selectedNomenclatureRequest = new NomenclatureRequest();
    this.selectedType = '';
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack() {
    this.navigationService.back();
  }

  public submit() {
    if (this.selectedType === 'Nomenclature') {
      if (this.nomenclatureRequestDetails.editNomenclatureForm.valid) {
        this.classificationRequestService.submitNomenclatureRequestForReview(this.classificationRequestService.selectedNomenclatureRequest)
          .pipe(takeUntil(this.destroy$))
          .subscribe(() => {
            this.notificationService.successMsg('Nomenclature request successfully submitted for review');
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_NOMENCLATURE_REQUEST_MANAGEMENT);
          });
      } else {
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.nomenclatureRequestDetails.editNomenclatureForm));
      }
    } else if (this.selectedType === 'Manufacturer') {
      if (this.manufacturerRequestDetails.manufacturerRequestGeneral.editGeneralInformationForm.valid
        && this.manufacturerRequestDetails.manufacturerRequestContact.editContactInformationForm.valid
        && this.manufacturerRequestDetails.manufacturerRequestKnownAs.editKnownAsInformationForm.valid) {
        this.classificationRequestService.submitManufacturerRequestForReview(this.classificationRequestService.selectedManufacturerRequest)
          .pipe(takeUntil(this.destroy$))
          .subscribe(_ => {
            this.notificationService.successMsg('Manufacturer request successfully submitted for review');
            this.navigationService.navigateToState(RouteConstants.EQUIPMENT_MANUFACTURER_REQUEST_MANAGEMENT);
          });
      } else {
        if (this.manufacturerRequestDetails.manufacturerRequestGeneral.editGeneralInformationForm.invalid) {
          this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.manufacturerRequestDetails.manufacturerRequestGeneral.editGeneralInformationForm));
        } else if (this.manufacturerRequestDetails.manufacturerRequestContact.editContactInformationForm.invalid) {
          this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.manufacturerRequestDetails.manufacturerRequestContact.editContactInformationForm));
        } else if (this.manufacturerRequestDetails.manufacturerRequestKnownAs.editKnownAsInformationForm.invalid) {
          this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.manufacturerRequestDetails.manufacturerRequestKnownAs.editKnownAsInformationForm));
        }
      }
    }
  }
}
