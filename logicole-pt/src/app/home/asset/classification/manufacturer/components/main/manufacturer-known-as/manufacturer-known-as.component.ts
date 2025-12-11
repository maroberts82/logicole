import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ManufacturerDetailsService} from '../../../services/manufacturer-details.service';
import {AssetClassificationService} from '../../../../services/asset-classification.service';
import {ManufacturerDetail} from '../../../models/manufacturer-detail.model';
import {UtilService} from '../../../../../../../services/util.service';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {NotificationMessages} from '../../../constants/notification-messages';
import {ManufacturerSearchService} from '../../../services/manufacturer-search.service';
import {AssetClassificationApiService} from '../../../../services/asset-classification-api.service';
import {PermissionService} from '../../../../../../../services/permission.service';
import {ManufacturerRef} from '../../../models/manufacturer-ref.model';

@Component({
  selector: 'lc-manufacturer-previous-current',
  templateUrl: './manufacturer-known-as.component.html'
})
export class ManufacturerKnownAsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public isKnownAsEditing: boolean = false;
  public isLoadingManufacturerOptions: boolean = false;

  public currentManufacturerDetail: ManufacturerDetail;
  public manufacturerCopy: ManufacturerDetail;
  public manufacturerOptions: ManufacturerRef[] = [];

  @ViewChild('editKnownAsInformationForm') public editKnownAsInformationForm: NgForm;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private assetClassificationApiService: AssetClassificationApiService,
              public assetClassificationService: AssetClassificationService,
              public manufacturerDetailsService: ManufacturerDetailsService,
              private manufacturerSearchService: ManufacturerSearchService,
              public utilService: UtilService) { }

  public ngOnInit(): void {
    this.loadManufacturerList();
    this.manufacturerDetailsService.setCurrentPreviousMfrRef();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCancelKnownAsInformationEdit(): void {
    this.isKnownAsEditing = false;
    this.assetClassificationService.editingAnyComponent = false;
    this.manufacturerCopy = this.manufacturerDetailsService.currentManufacturerRecord;
  }

  public onEditKnownAsInformation(): void {
    this.isKnownAsEditing = true;
    this.assetClassificationService.editingAnyComponent = true;
    this.manufacturerCopy = this.utilService.deepCopy(this.manufacturerDetailsService.currentManufacturerRecord);
  }

  public onSaveKnownAsInformation(): void {
    if (this.editKnownAsInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editKnownAsInformationForm));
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
          this.isKnownAsEditing = false;
          this.assetClassificationService.editingAnyComponent = false;
        }
      });
    }
  }

  public loadManufacturerList(): void {
    if (!this.permissionService.checkElements(this.assetClassificationService.editManufacturerElement)) {
      return;
    }
    this.isLoadingManufacturerOptions = true;
    this.assetClassificationApiService.getManufacturerRefsExcludingCurrentRecord(this.manufacturerDetailsService.currentManufacturerRecord.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => { this.isLoadingManufacturerOptions = false; })
      ).subscribe((records: ManufacturerRef[]) => {
        this.manufacturerOptions = records;
        if (this.manufacturerOptions && this.manufacturerOptions.length > 0) {
          records.forEach((record: ManufacturerRef) => {
            record.manufacturerNameCode = this.manufacturerDetailsService.formatManufacturerNameCode(record.manufacturerName, record.manufacturerCode);
          });
        }
      });
  }

  public setPreviousManufacturerRef(previousManufacturerRef: ManufacturerRef): void {
    this.manufacturerCopy.previousManufacturerRef = previousManufacturerRef ? previousManufacturerRef : null;
  }

  public setCurrentManufacturerRef(currentManufacturerRef: ManufacturerRef): void {
    this.manufacturerCopy.currentManufacturerRef = currentManufacturerRef ? currentManufacturerRef : null;
  }

}
