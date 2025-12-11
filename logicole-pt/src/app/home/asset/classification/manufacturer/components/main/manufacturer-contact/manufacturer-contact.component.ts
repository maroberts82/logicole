import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {AssetClassificationService} from '../../../../services/asset-classification.service';
import {ManufacturerDetailsService} from '../../../services/manufacturer-details.service';
import {UtilService} from '../../../../../../../services/util.service';
import {ManufacturerDetail} from '../../../models/manufacturer-detail.model';
import {NgForm} from '@angular/forms';
import {NotificationMessages} from '../../../constants/notification-messages';
import {AssetClassificationApiService} from '../../../../services/asset-classification-api.service';
import {ManufacturerSearchService} from '../../../services/manufacturer-search.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-manufacturer-contact',
  templateUrl: './manufacturer-contact.component.html'
})
export class ManufacturerContactComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public isContactInformationEditing: boolean = false;

  public currentManufacturerDetail: ManufacturerDetail;
  public manufacturerCopy: ManufacturerDetail;

  @ViewChild('editContactInformationForm') public editContactInformationForm: NgForm;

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

  public onCancelContactInformationEdit() {
    this.isContactInformationEditing = false;
    this.assetClassificationService.editingAnyComponent = false;
    this.manufacturerCopy = this.manufacturerDetailsService.currentManufacturerRecord;
  }

  public onEditContactInformation() {
    this.isContactInformationEditing = true;
    this.assetClassificationService.editingAnyComponent = true;
    this.manufacturerCopy = this.utilService.deepCopy(this.manufacturerDetailsService.currentManufacturerRecord);
  }

  public onSaveContactInformation(): void {
    if (this.editContactInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editContactInformationForm));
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
            this.isContactInformationEditing = false;
            this.assetClassificationService.editingAnyComponent = false;
          }
        });
    }
  }
}
