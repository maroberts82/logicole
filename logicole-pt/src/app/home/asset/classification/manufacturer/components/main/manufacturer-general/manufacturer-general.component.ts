import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ManufacturerDetailsService} from '../../../services/manufacturer-details.service';
import {AssetClassificationService} from '../../../../services/asset-classification.service';
import {ManufacturerDetail} from '../../../models/manufacturer-detail.model';
import {UtilService} from '../../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {NotificationMessages} from '../../../constants/notification-messages';
import {AssetClassificationApiService} from '../../../../services/asset-classification-api.service';
import {ManufacturerSearchService} from '../../../services/manufacturer-search.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-manufacturer-general',
  templateUrl: './manufacturer-general.component.html'
})
export class ManufacturerGeneralComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public isGeneralEditing: boolean = false;

  public manufacturerCopy: ManufacturerDetail;

  @ViewChild('editGeneralInformationForm') public editGeneralInformationForm: NgForm;

  constructor(private notificationService: NotificationService,
              private assetClassificationApiService: AssetClassificationApiService,
              public assetClassificationService: AssetClassificationService,
              public manufacturerDetailsService: ManufacturerDetailsService,
              private manufacturerSearchService: ManufacturerSearchService,
              public utilService: UtilService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelGeneralInformationEdit() {
    this.isGeneralEditing = false;
    this.assetClassificationService.editingAnyComponent = false;
    this.manufacturerCopy = this.manufacturerDetailsService.currentManufacturerRecord;
  }

  public onEditGeneralInformation() {
    this.isGeneralEditing = true;
    this.assetClassificationService.editingAnyComponent = true;
    this.manufacturerCopy = this.utilService.deepCopy(this.manufacturerDetailsService.currentManufacturerRecord);
  }

  public onSaveGeneralInformation(): void {
    if (this.editGeneralInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editGeneralInformationForm));
    } else {
      this.assetClassificationApiService.saveManufacturerRecord(this.manufacturerCopy)
        .pipe(
          takeUntil(this.destroy$),
        ).subscribe((response: ManufacturerDetail) => {
          if (response) {
            this.notificationService.successMsg(NotificationMessages.MANUFACTURER_SAVE_SUCCESS);
            this.manufacturerDetailsService.currentManufacturerRecord = response;
            this.manufacturerDetailsService.setCurrentPreviousMfrRef();
            this.manufacturerSearchService.refreshManufacturerSearch$.next(true);
            this.isGeneralEditing = false;
            this.assetClassificationService.editingAnyComponent = false;
          }
        });
    }
  }
}
