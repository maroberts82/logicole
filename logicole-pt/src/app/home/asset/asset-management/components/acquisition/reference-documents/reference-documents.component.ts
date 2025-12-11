import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {Asset} from '../../../models/asset.model';
import {ElementConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {AssetApiService} from '../../../services/asset-api.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {AssetService} from '../../../services/asset.service';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {ReferenceDocument} from '../../../models/reference-document.model';

@Component({
  selector: 'lc-reference-documents',
  templateUrl: './reference-documents.component.html',
  styleUrls: []
})
export class ReferenceDocumentsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public assetCopy: Asset;
  public displayReferenceDocuments: Array<ReferenceDocument> = [];
  public newReferenceDocument: ReferenceDocument;
  public referenceDocumentsInEdit: Map<string, ReferenceDocument> = new Map<string, ReferenceDocument>();
  public referenceDocumentsList: Array<ReferenceDocument> = [];
  public referenceDocumentsListCopy: Array<ReferenceDocument> = [];

  public collapsed: boolean = false;
  public isEditing: boolean = false;

  public readonly editRpeElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public readonly updateReferenceDocumentsElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;
  public readonly removeReferenceDocumentsElement: string = ElementConstants.ASSET_MANAGEMENT_EDIT_RPE;

  @ViewChild(LcDataWrapperComponent) public referenceDocumentsDataWrapperComponent: LcDataWrapperComponent;

  public referenceDocumentsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'EquipmentReferenceDocuments'
  };

  private newReferenceDocumentHeaderButton: LcHeaderButton = {
    actionId: 'newReferenceDocument', text: 'New', icon: 'fa-plus'
  };

  public referenceDocumentsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'referenceDocumentsDataWrapper',
    title: 'Reference Documents',
    headerButtons: [],
    isInnerObject: true,
    dataFields: [
      {label: 'Reference Document', name: 'text', filterable: true, sortable: true, exportable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.referenceDocumentsExportSettings,
    showRefresh: true
  };

  constructor(private assetApiService: AssetApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public assetService: AssetService,
              public utilService: UtilService) { }

  public ngOnInit() {
    this.updateDataWrapperButtons();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshReferenceDocuments$,
      this.loadReferenceDocuments.bind(this));
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadReferenceDocuments(): void {
    if (this.assetService.selectedAsset.referenceDocuments) {
      this.referenceDocumentsDataWrapperComponent.populateDataList(this.assetService.selectedAsset.referenceDocuments);
    }
  }

  public onAddReferenceDocument(): void {
    if (this.isReferenceDocumentValid(this.newReferenceDocument)) {
      this.assetService.addReferenceDocument(this.newReferenceDocument)
        .pipe(takeUntil(this.destroy$))
        .subscribe(asset => {
          this.notificationService.successMsg('Reference Document added successfully');
          this.newReferenceDocument = null;
          this.refreshReferenceDocuments();
        });
    }
  }

  public onCancelNewReferenceDocument() {
    this.newReferenceDocument = null;
  }

  public onCancelRemove(referenceDocument: ReferenceDocument): void {
    referenceDocument.isMarkedForDelete = false;
    this.isEditing = false;
  }

  public onCancelUpdate(referenceDocument: ReferenceDocument): void {
    this.referenceDocumentsInEdit.delete(referenceDocument.referenceDocumentId);
    this.isEditing = false;
  }

  public onConfirmRemove(referenceDocument: ReferenceDocument): void {
    this.assetService.removeReferenceDocument(referenceDocument).pipe(
      takeUntil(this.destroy$)
    ).subscribe(refDoc => {
      this.notificationService.successMsg('Reference Document removed successfully');
      this.refreshReferenceDocuments();
    });
    this.isEditing = false;
  }

  public onEditReferenceDocument(referenceDocument: ReferenceDocument): void {
    this.isEditing = true;
    this.referenceDocumentsInEdit.set(referenceDocument.referenceDocumentId, this.utilService.deepCopy(referenceDocument));
  }

  public onNewReferenceDocument(): void {
    this.newReferenceDocument = new ReferenceDocument();
  }

  public onRefreshReferenceDocuments(): void {
    this.refreshReferenceDocuments();
  }

  public onRemoveReferenceDocument(referenceDocument: ReferenceDocument): void {
    this.isEditing = true;
    referenceDocument.isMarkedForDelete = true;
  }

  public onReferenceDocumentsDisplayUpdated(referenceDocuments: ReferenceDocument[]): void {
    if (referenceDocuments) {
      this.displayReferenceDocuments = referenceDocuments;
    }
  }


  public onUpdateReferenceDocument(referenceDocument: ReferenceDocument): void {
    if (this.isReferenceDocumentValid(referenceDocument)) {
      this.assetService.saveReferenceDocument(referenceDocument)
        .pipe(takeUntil(this.destroy$))
        .subscribe(asset => {
          this.notificationService.successMsg('Reference Document updated successfully');
          this.refreshReferenceDocuments();
          this.referenceDocumentsInEdit.delete(referenceDocument.referenceDocumentId);
        });
    }
    this.isEditing = false;
  }

  private isReferenceDocumentValid(referenceDocument: ReferenceDocument): boolean {
    let isValid: boolean = true;
    let errMsg: string = '';

    if (this.utilService.isStringNullOrEmpty(referenceDocument.text)) {
      errMsg = 'Reference Document is required';
      isValid = false;
    }

    if (!isValid) {
      this.notificationService.errorMsg(errMsg);
    }
    return isValid;
  }


  public updateDataWrapperButtons(): void {
    this.referenceDocumentsDataWrapperSettings.headerButtons = [];

    if (!this.newReferenceDocument && this.permissionService.checkElements(this.editRpeElement)) {
      this.referenceDocumentsDataWrapperSettings.headerButtons.push(this.newReferenceDocumentHeaderButton);
    }
  }

  private refreshReferenceDocuments(): void {
    this.assetService.getAssetRecordById(this.assetService.selectedAsset.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(asset => {
      this.referenceDocumentsDataWrapperComponent.populateDataList(asset.referenceDocuments);
    });
  }
}
