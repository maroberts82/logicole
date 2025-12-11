import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {AssetLookupApiService} from '../../../services/asset-lookup-api.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {SpaceEquipmentCriteria} from '../../models/space-equipment-criteria';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {LoginService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {AssetLookupService} from '../../../services/asset-lookup.service';

@Component({
  selector: 'lc-space-equipment-criteria',
  templateUrl: './space-equipment-criteria.component.html'
})
export class SpaceEquipmentCriteriaComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean;
  public hasCreatePermission: boolean;
  public hasEditPermission: boolean;

  public displayData: SpaceEquipmentCriteria[];
  public editData: SpaceEquipmentCriteria[];
  public secRecord: SpaceEquipmentCriteria = null;
  public secRecordForDeletion: SpaceEquipmentCriteria = new SpaceEquipmentCriteria();
  public editRow: SpaceEquipmentCriteria = null;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('secDataWrapper', {static: true})
  public secDataWrapper: LcDataWrapperComponent;
  public secDataWrapperSettings: LcDataWrapperSettings = {
    id: 'secDataWrapper',
    title: 'Agency Space Equipment Criteria',
    headerButtons: [],
    dataFields: [
      {label: 'Joint Schedule Number', name: 'jsn', filterable: true, sortable: true},
      {label: 'Content Name', name: 'contentName', filterable: true, sortable: true},
      {label: 'Room Code', name: 'roomCode', filterable: true, sortable: true},
      {label: 'Room Name', name: 'roomName', filterable: true, sortable: true},
      {label: 'Quantity', name: 'quantity', filterable: true, sortable: true},
      {label: 'Managed By', name: 'managedByNodeRef.name', filterable: true, sortable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Joint Schedule Number', fieldName: 'jsn'},
        {header: 'Content Name', fieldName: 'contentName'},
        {header: 'Room Code', fieldName: 'roomCode'},
        {header: 'Room Name', fieldName: 'roomName'},
        {header: 'Quantity', fieldName: 'quantity'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'}
      ],
      generateHeaders: true,
      fileName: 'spaceEquipmentCriteria',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  constructor(private assetLookupApiService: AssetLookupApiService,
              public assetLookupService: AssetLookupService,
              private loginService: LoginService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.hasCreatePermission = this.permissionService.checkElements(ElementConstants.ASSET_REFERENCE_DATA_SEC_CREATE);
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.ASSET_REFERENCE_DATA_SEC_EDIT);
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadData() {
    this.isLoading = true;
    this.assetLookupService.secData = [];
    this.assetLookupApiService.getAllSpaceEquipmentCriteria()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(responseData => {
        this.assetLookupService.secData = responseData;
        this.secDataWrapper.populateDataList(this.assetLookupService.secData);
      });
  }

  public trackById(index: number, data: SpaceEquipmentCriteria): string {
    return data.id;
  }

  public isEditingThisRow(record: SpaceEquipmentCriteria): boolean {
    return this.editRow != null && this.editRow.id === record.id;
  }

  public isEditingAnyRow(): boolean {
    return this.editRow != null;
  }

  public editClicked(record: SpaceEquipmentCriteria): void {
    this.editRow = record;
    this.editData = this.displayData.map(obj => new SpaceEquipmentCriteria(obj));
  }

  public addingSec(): boolean {
    return this.secRecord === null;
  }

  public addSec() {
    this.secRecord = new SpaceEquipmentCriteria();
  }

  public cancelSaveNewSec() {
    this.secRecord = null;
  }

  public saveNewSec() {
    this.isLoading = true;
    this.assetLookupApiService.addSpaceEquipmentCriteria(this.secRecord)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        this.secRecord = null;
        this.loadData();
      });
  }

  public saveClicked(record: SpaceEquipmentCriteria): void {
    this.isLoading = true;
    this.assetLookupApiService.updateSpaceEquipmentCriteria(record)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        this.editRow = null;
        this.editData = null;
      });
  }

  private deleteSec(record: SpaceEquipmentCriteria) {
    this.isLoading = true;
    this.assetLookupApiService.deleteSpaceEquipmentCriteria(record.id)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.isLoading = false)
      )
      .subscribe(() => {
        this.loadData();
      });
  }

  public cancelClicked(): void {
    this.displayData = this.editData;
    this.editRow = null;
  }

  public setDeletion(record: SpaceEquipmentCriteria) {
    this.secRecordForDeletion = record;
    this.messageBox.showDialog();
  }

  public confirmDeletion(value) {
    if (value === 'Yes') {
      this.deleteSec(this.secRecordForDeletion);
    } else {
      this.secRecordForDeletion = new SpaceEquipmentCriteria();
    }
  }

  public getDeletionConfirmationMessage(): string {
    return `Are you sure you want to delete ${this.secRecordForDeletion.contentName}`;
  }

}
