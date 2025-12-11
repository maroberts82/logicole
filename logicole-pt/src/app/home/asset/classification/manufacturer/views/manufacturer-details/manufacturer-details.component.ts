import {Component, Injectable, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ManufacturerDetailsService} from '../../services/manufacturer-details.service';
import {ManufacturerSearchService} from '../../services/manufacturer-search.service';
import {ManufacturerDetail} from '../../models/manufacturer-detail.model';
import {Transition} from '@uirouter/angular';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {AssetClassificationService} from '../../../services/asset-classification.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {AssetManagementBulkUpdateService} from '../../../../asset-management/services/asset-management-bulk-update.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';

@Component({
  selector: 'lc-manufacturer-details',
  templateUrl: './manufacturer-details.component.html',
})

@Injectable()

export class ManufacturerDetailsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public canEditIsActive: boolean = false;
  public showPocTab: boolean = false;
  public isLoadingManufacturer: boolean = false;

  public editElement: string = ElementConstants.ASSET_MANUFACTURER_EDIT;
  private siteNodeTypeId: string = '58efd83044c0a5e103d6f53f';

  public editingTab: string = null;

  public currentPage: number = 1;

  @ViewChild('editMainForm') public editMainForm: NgForm;
  @ViewChild('editContactInfoForm') public editContactInfoForm: NgForm;

  public setIsActiveMessageBoxText: string = '';
  public setIsActiveMessageBoxTitle: string = '';
  @ViewChild('setIsActiveMessageBox')
  public setIsActiveMessageBox: LcMessageBoxComponent;
  public setIsActiveMessageBoxConfig: MessageBoxConfiguration = {
    showLargeModal: false,
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    parentCloseModal: true,
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  constructor(public assetClassificationApiService: AssetClassificationApiService,
              public assetClassificationService: AssetClassificationService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService,
              public manufacturerDetailsService: ManufacturerDetailsService,
              private logger: LoggerService,
              private loginService: LoginService,
              private manufacturerSearchService: ManufacturerSearchService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private transition: Transition,
              private utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.assetClassificationService.editingAnyComponent = false;

    if (this.transition.params() && this.transition.params().id) {
      this.loadManufacturerDetails(this.transition.params().id);
    } else if (this.manufacturerDetailsService.currentManufacturerRecord && !this.utilService.isStringNullOrEmpty(this.manufacturerDetailsService.currentManufacturerRecord.id)) {
      this.loadManufacturerDetails(this.manufacturerDetailsService.currentManufacturerRecord.id);
    } else {
      this.navigationService.navigateToState(RouteConstants.EQUIPMENT_MANUFACTURER);
    }

    this.canEditIsActive = this.permissionService.checkElements(this.editElement);
    this.showPocTab = this.loginService.getCurrentUser().profile.nodeTypeRef.id === this.siteNodeTypeId;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public isPaginationVisible(): boolean {
    return ((this.assetManagementBulkUpdateService.selectedManufacturers && this.assetManagementBulkUpdateService.selectedManufacturers.length > 1) &&
      !this.assetClassificationService.editingAnyComponent);
  }

  public loadManufacturerDetails(manufacturerId: string): void {
    this.isLoadingManufacturer = true;
    this.manufacturerDetailsService.currentManufacturerRecord = new ManufacturerDetail();
    this.assetClassificationApiService.getManufacturerRecord(manufacturerId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoadingManufacturer = false)
      ).subscribe((manufacturer: ManufacturerDetail) => {
      if (manufacturer) {
        this.manufacturerDetailsService.currentManufacturerRecord = this.parseManufacturerRecord(manufacturer);
      }
    });
  }

  public onGoBack(): void {
    this.navigationService.back();
  }

  public onPageChanged(index: number): void {
    this.manufacturerSearchService.currentManufacturerChanged(index);

    const selectedManufacturer = this.assetManagementBulkUpdateService.selectedManufacturers[index];
    this.loadManufacturerDetails(selectedManufacturer.id);
  }

  private parseManufacturerRecord(manufacturerDetail: ManufacturerDetail): ManufacturerDetail {
    const parsedManufacturerRecord = new ManufacturerDetail();
    parsedManufacturerRecord.id = manufacturerDetail.id;

    if (null === parsedManufacturerRecord.manufacturerName) {
      parsedManufacturerRecord.errorRecord = true;
      this.notificationService.warningMsg('No Record Details Found');
    }

    if (parsedManufacturerRecord.errorRecord) {
      parsedManufacturerRecord.manufacturerName = 'N/A';
      parsedManufacturerRecord.isActive = false;
    } else {
      parsedManufacturerRecord.manufacturerName = manufacturerDetail.manufacturerName;
      parsedManufacturerRecord.applicationCode = manufacturerDetail.applicationCode;
      parsedManufacturerRecord.isActive = manufacturerDetail.isActive;
      parsedManufacturerRecord.isActiveInEcri = manufacturerDetail.isActiveInEcri;
      parsedManufacturerRecord.phoneNumber = manufacturerDetail.phoneNumber;
      parsedManufacturerRecord.secondaryPhoneNumber = manufacturerDetail.secondaryPhoneNumber;
      parsedManufacturerRecord.faxNumber = manufacturerDetail.faxNumber;
      parsedManufacturerRecord.emailAddress = manufacturerDetail.emailAddress;
      parsedManufacturerRecord.website = manufacturerDetail.website;
      parsedManufacturerRecord.manufacturerCode = manufacturerDetail.manufacturerCode;
      parsedManufacturerRecord.dunsCode = manufacturerDetail.dunsCode;
      parsedManufacturerRecord.cageCode = manufacturerDetail.cageCode;
      parsedManufacturerRecord.address = manufacturerDetail.address;
      parsedManufacturerRecord.updatedDateTime = manufacturerDetail.updatedDateTime;
      parsedManufacturerRecord.updatedBy = manufacturerDetail.updatedBy;
      parsedManufacturerRecord.managedByNodeRef = manufacturerDetail.managedByNodeRef;
      if (manufacturerDetail.previousManufacturerRef != null) {
        parsedManufacturerRecord.previousManufacturerRef = manufacturerDetail.previousManufacturerRef;
      }
      if (manufacturerDetail.currentManufacturerRef != null) {
        parsedManufacturerRecord.currentManufacturerRef = manufacturerDetail.currentManufacturerRef;
      }
    }

    return parsedManufacturerRecord;
  }

  public showIsActiveMessageBox(isActive: boolean): void {
    const activeText: string = isActive ? 'Active' : 'Inactive';
    this.setIsActiveMessageBoxTitle = 'Set Inactive/Set Active Warning';
    this.setIsActiveMessageBoxText = 'This Manufacturer will set to ' + activeText + '. Select Yes to continue.';
    this.setIsActiveMessageBox.showDialog();
  }

  public confirmSetIsActive(value): void {
    if (value === 'Yes') {
      this.assetClassificationApiService.setManufacturerIsActive(
        this.manufacturerDetailsService.currentManufacturerRecord.id, this.manufacturerDetailsService.currentManufacturerRecord.isActive)
        .pipe(takeUntil(this.destroy$))
        .subscribe(record => {
          this.manufacturerDetailsService.currentManufacturerRecord = record;
          const activeText = record.isActive ? 'Active' : 'Inactive';
          this.notificationService.successMsg(this.manufacturerDetailsService.currentManufacturerRecord.manufacturerName + ' has been set to ' + activeText);
          this.setIsActiveMessageBox.hideDialog();
          this.manufacturerSearchService.refreshManufacturerSearch$.next(true);
        });
    } else {
      this.manufacturerDetailsService.currentManufacturerRecord.isActive = !this.manufacturerDetailsService.currentManufacturerRecord.isActive;
      this.setIsActiveMessageBox.hideDialog();
    }
  }

  public editing(editing: string | null): void {
    this.canEditIsActive = !!editing;
    this.editingTab = editing;
  }
}
