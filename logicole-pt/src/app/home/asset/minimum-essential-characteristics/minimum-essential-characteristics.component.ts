import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../services/permission.service';
import {UtilService} from '../../../services/util.service';
import {MinimumEssentialCharacteristics} from './models/minimum-essential-characteristics.model';
import {MinimumEssentialCharacteristicsApiService} from './services/minimum-essential-characteristics-api.service';
import {AssetLookupService} from '../services/asset-lookup.service';

@Component({
  selector: 'lc-minimum-essential-characteristics',
  templateUrl: './minimum-essential-characteristics.component.html'
})
export class MinimumEssentialCharacteristicsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;
  public isLoadingDeviceCodes: boolean = false;
  public hasEditPermission: boolean;
  public hasViewSelected1691Permission: boolean;

  public mecData: MinimumEssentialCharacteristics[];
  public displayData: MinimumEssentialCharacteristics[];
  public editData: MinimumEssentialCharacteristics[];
  public editRow: MinimumEssentialCharacteristics = null;
  public newMecRecord: MinimumEssentialCharacteristics = null;
  public mecRecordForDeletion: MinimumEssentialCharacteristics = new MinimumEssentialCharacteristics();
  public deviceCodes: string[] = [];

  @ViewChild('existsInNerMessageBox', { static: true })
  public existsInNerMessageBox: LcMessageBoxComponent;
  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('mecDataWrapper')
  public mecDataWrapper: LcDataWrapperComponent;
  public mecDataWrapperSettings: LcDataWrapperSettings = {
    id: 'mecDataWrapper',
    title: 'Minimum Essential Characteristics (MEC)',
    headerButtons: [],
    dataFields: [
      {label: 'Joint Schedule Number', name: 'jsn', filterable: true, sortable: true},
      {label: 'Device Codes', name: 'deviceCodes', filterable: true, sortable: true},
      {label: 'Nomenclature', name: 'nomenclature', filterable: true, sortable: true},
      {label: 'Description', name: 'description', filterable: true, sortable: true},
      {label: 'Managed By', name: 'managedByNodeRef.name', filterable: true, sortable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Joint Schedule Number', fieldName: 'jsn'},
        {header: 'Device Codes', fieldName: 'deviceCodesCsvFormat'},
        {header: 'Nomenclature', fieldName: 'nomenclature'},
        {header: 'Description', fieldName: 'description'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'minimumEssentialCharacteristics',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(public assetLookupService: AssetLookupService,
              private loginService: LoginService,
              private minimumEssentialCharacteristicsApiService: MinimumEssentialCharacteristicsApiService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.ASSET_REFERENCE_DATA_MEC_EDIT);
    this.hasViewSelected1691Permission = this.permissionService.checkElements(ElementConstants.ASSET_REFERENCE_DATA_VIEW);
    (this.hasEditPermission && !this.assetLookupService.milStd1691Data) ? this.loadMilitaryStandard1691Data() : this.loadMecData();
    this.loadDeviceCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadMilitaryStandard1691Data() {
    this.isLoading = true;
    this.minimumEssentialCharacteristicsApiService.getAllMilitaryStandard1691()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
        this.assetLookupService.milStd1691Data = responseData;
        this.loadMecData();
      });
  }

  private loadMecData() {
    this.isLoading = true;
    this.mecData = [];
    this.minimumEssentialCharacteristicsApiService.getAllMinimumEssentialCharacteristics()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe((responseData: MinimumEssentialCharacteristics[]) => {
        if (!this.utilService.isArrayNullOrEmpty(responseData)) {
          for (let i: number = 0; i < responseData.length; i++) {
            if (!this.utilService.isArrayNullOrEmpty(responseData[i].deviceCodes)) {
              responseData[i].deviceCodesCsvFormat = responseData[i].deviceCodes.join(', ');
            }
            if (this.hasEditPermission) {
              const found = this.assetLookupService.milStd1691Data.find(d => d.jsn === responseData[i].jsn);
              if (!found) {
                responseData[i].isEditAndDeleteAllowed = true;
              }
            }
          }
        }
        this.mecData = responseData;
        if (this.mecDataWrapper && this.mecData != null) {
          this.mecDataWrapper.populateDataList(this.mecData);
        }
      });
  }

  public loadDeviceCodes(): void {
    this.isLoadingDeviceCodes = true;
    this.minimumEssentialCharacteristicsApiService.getAllDeviceCodes()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isLoadingDeviceCodes = false; }))
      .subscribe((devices) => {
        if (!this.utilService.isArrayNullOrEmpty(devices)) {
          for (const device of devices) {
            this.deviceCodes.push(device.deviceCode);
          }
        }
      });
  }

  public trackById(index: number, data: MinimumEssentialCharacteristics): string {
    return data.id;
  }

  public isEditingThisRow(record: MinimumEssentialCharacteristics): boolean {
    return this.editRow != null && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow != null;
  }

  public editClicked(record: MinimumEssentialCharacteristics): void {
    this.editRow = record;
    this.editData = this.displayData.map(obj => new MinimumEssentialCharacteristics(obj));
  }

  public addingMec(): boolean {
    return this.newMecRecord === null;
  }

  public addMec() {
    this.newMecRecord = new MinimumEssentialCharacteristics();
  }

  public cancelSaveNewMec() {
    this.newMecRecord = null;
  }

  public saveNewMec() {
    this.isLoading = true;
    this.minimumEssentialCharacteristicsApiService.addMinimumEssentialCharacteristic(this.newMecRecord)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        this.newMecRecord = null;
        this.loadMecData();
      });
  }

  public saveClicked(record: MinimumEssentialCharacteristics): void {
    this.isLoading = true;
    this.minimumEssentialCharacteristicsApiService.updateMinimumEssentialCharacteristic(record)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        this.editRow = null;
        this.editData = null;
      });
  }

  private deleteMec(record: MinimumEssentialCharacteristics) {
    this.isLoading = true;
    this.minimumEssentialCharacteristicsApiService.deleteMinimumEssentialCharacteristic(record.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        this.loadMecData();
      });
  }

  public cancelClicked(): void {
    this.displayData = this.editData;
    this.editRow = null;
  }

  public checkIfMecRefExistsInActiveEquipmentRequests(mec: MinimumEssentialCharacteristics) {
    this.minimumEssentialCharacteristicsApiService.checkIfMecRefExistsInActiveEquipmentRequests(mec.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((mecRefExists: boolean) => {
        this.mecRecordForDeletion = mec;
        mecRefExists ? this.existsInNerMessageBox.showDialog() : this.messageBox.showDialog();
      });
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteMec(this.mecRecordForDeletion);
    } else {
      this.mecRecordForDeletion = new MinimumEssentialCharacteristics();
    }
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.mecRecordForDeletion.nomenclature}`;
  }

  public onViewDetails(event, jsn: string): void {
    event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.ASSET_LOOKUP_1691_DETAILS, {jsn: jsn});
  }

}
