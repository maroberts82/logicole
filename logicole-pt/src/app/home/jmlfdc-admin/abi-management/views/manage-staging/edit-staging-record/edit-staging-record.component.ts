import {Component, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiStagingManagementApiService} from '../../../services/abi-staging-management-api.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {AbiRecordNavigationService} from '../../../services/abi-record-navigation.service';
import {AbiUtilityApiService} from '../../../services/abi-utility-api.service';
import {FieldValidationStatus} from '../../../models/field-validation-status.model';
import {ApprovalRequestResult} from '../../../models/approval-request-result.model';
import {ApprovalResult} from '../../../models/approval-result.model';
import {AbiTypeaheadApiService} from '../../../services/abi-typeahead-api.service';
import {AbiStagingMoveRecordsApiService} from '../../../services/abi-staging-move-records-api.service';
import {AbiCatalogStagingRecord} from '../../../models/abi-catalog-staging-record.model';
import {UtilService} from '../../../../../../services/util.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {EhrItemWarningComponent} from '../../../components/ehr-item-warning/ehr-item-warning.component';
import {DropDownListsApiService} from '../../../../../catalog/services/drop-down-lists-api/drop-down-lists-api.service';

@Component({
  selector: 'lc-edit-staging-record',
  templateUrl: './edit-staging-record.component.html'
})
export class EditStagingRecordComponent implements OnInit {

  public approvalRequestResult: ApprovalRequestResult = null;
  public approvalResult: ApprovalResult = null;
  public confirmMessage: string;
  private confirmActionName: string;
  public fieldValidationsResult: FieldValidationStatus;
  @ViewChild('confirmationMessageBox', { static: true })
  public confirmationMessageBox: LcMessageBoxComponent;
  public confirmationMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showCloseButton: false,
    showOkCancelButtons: false,
    showLargeModal: false
  };

  constructor(private logger: LoggerService,
              public abiStagingManagementService: AbiStagingManagementApiService,
              public abiRecordNavigationService: AbiRecordNavigationService,
              private abiDropDownListsService: DropDownListsApiService,
              private abiTypeAheadService: AbiTypeaheadApiService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private abiUtilityService: AbiUtilityApiService,
              private abiStagingMoveRecordsService: AbiStagingMoveRecordsApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.approvalRequestResult = null;
    this.fieldValidationsResult = null;
    window.scroll(0, 0);
    this.abiDropDownListsService.loadDropDownLists();
    this.abiRecordNavigationService.isProductEhr();
  }

  public requestApprovalForRecord(): void {
    const valid = this.validateRecord(this.abiRecordNavigationService.selectedRecord);
    if (valid) {
      this.abiStagingManagementService.requestApprovalForRecord(this.abiRecordNavigationService.selectedRecord).subscribe(response => {
        this.approvalRequestResult = response;
        if (this.approvalRequestResult.approvalCanBeRequested) {
          this.notificationService.successMsg('The record has been updated to request approval.');
        } else {
          this.notificationService.errorMsg('The record could not be updated to request approval.');
        }
        this.abiRecordNavigationService.selectedRecord = this.approvalRequestResult.recordRequestingApproval;
        this.abiStagingManagementService.setInitialRecord(this.abiRecordNavigationService.selectedRecord);
        this.abiStagingManagementService.updateProductsDataRecord(this.abiRecordNavigationService.selectedRecord);
      });
    }
  }

  public approveRecord(): void {
    const valid = this.validateRecord(this.abiRecordNavigationService.selectedRecord);
    if (valid) {
      this.abiStagingManagementService.approveRecord(this.abiRecordNavigationService.selectedRecord).subscribe(response => {
        this.approvalResult = response;
        if (this.approvalResult.isApproved) {
          this.abiRecordNavigationService.selectedRecord = this.approvalResult.approvedRecord;
          this.abiStagingManagementService.setInitialRecord(this.abiRecordNavigationService.selectedRecord);
          this.abiStagingManagementService.updateProductsDataRecord(this.abiRecordNavigationService.selectedRecord);
          this.notificationService.successMsg('The record has been approved.');
        } else {
          this.notificationService.errorMsg('The record could not be approved.');
        }
      });
    }
  }

  public onSaveRecord(): void {
    const valid = this.validateRecord(this.abiRecordNavigationService.selectedRecord);
    if (valid) {
      this.abiStagingManagementService.updateRecord(this.abiRecordNavigationService.selectedRecord).subscribe(response => {
        this.approvalRequestResult = null;
        this.approvalResult = null;
        this.notificationService.successMsg('Changes have been saved.');
        this.abiRecordNavigationService.selectedRecord = response;
        this.abiStagingManagementService.setInitialRecord(this.abiRecordNavigationService.selectedRecord);
        this.abiStagingManagementService.updateProductsDataRecord(this.abiRecordNavigationService.selectedRecord);
        if (this.abiRecordNavigationService.selectedRecord.recordStatus === 'Published') {
          const idList: Array<string> = [];
          const id: string = this.abiRecordNavigationService.selectedRecord.id;
          idList.push(id);
          this.abiStagingMoveRecordsService.moveStagingRecordsToProduction(idList).subscribe(response => {
            const moveResponse: any = response;
            if (this.listContainsValue(moveResponse.idsThatWereMoved, id)) {
              this.notificationService.successMsg('Record has been published to Production.', null);
            } else if (this.listContainsValue(moveResponse.idsThatWereNotMoved, id)) {
              this.notificationService.errorMsg('Error - Record could not be published to Production.', null);
            }
          });
        }
        if (this.confirmActionName === 'SaveOrDiscard') {
          this.navigationService.back();
        }
      });
    }
  }

  public onResetRecordToPendingApproval(): void {
    this.requestApprovalForRecord();
  }

  public onResetRecord(): void {
    window.scroll(0, 0);
    this.confirmMessage = 'Are you sure you wish to reset this record to Incomplete?';
    this.confirmActionName = 'ResetRecord';
    this.confirmationMessageBox.showDialog();
  }

  public onDeleteRecord(): void {
    window.scroll(0, 0);
    this.confirmMessage = 'Are you sure you wish to delete this record?';
    this.confirmActionName = 'DeleteRecord';
    this.confirmationMessageBox.showDialog();
  }

  public goBack(): void {
    if (this.abiRecordNavigationService.selectedRecordHasChanges(false)) {
      this.confirmMessage = 'You have unsaved changes. Do you want to save your changes?';
      this.confirmActionName = 'SaveOrDiscard';
      this.confirmationMessageBox.showDialog();
    } else {
      window.scroll(0, 0);
      this.navigationService.back();
    }
  }

  public isFormComplete(): boolean {
    return true;
  }

  public onPageChanged(currentPageNumber: number): void {
    this.abiStagingManagementService.goToPageIndex(currentPageNumber - 1);
    this.onCloseRequestApprovalResult();
    this.onCloseApprovalResult();
  }


  public showRequestApprovalButton(): boolean {
    let showRequestApprovalButton: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      switch (this.abiRecordNavigationService.selectedRecord.recordStatus) {
        case 'Unverified':
        case 'Verified':
        case 'Incomplete':
          showRequestApprovalButton = true;
          break;
        default:
          break;
      }
    }
    return showRequestApprovalButton;
  }

  public showResetToPendingApprovalButton(): boolean {
    let showResetToPendingApprovalButton: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      if (this.abiRecordNavigationService.selectedRecord.recordStatus === 'Published') {
        showResetToPendingApprovalButton = true;
      } else {
      }
    }
    return showResetToPendingApprovalButton;
  }

  public showResetButton(): boolean {
    let showResetButton: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      switch (this.abiRecordNavigationService.selectedRecord.recordStatus) {
        case 'Approved':
        case 'Published':
        case 'PendingApproval':
          showResetButton = true;
          break;
        default:
          break;
      }
    }
    return showResetButton;
  }

  public showDeleteButton(): boolean {
    let showDeleteButton: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      const record = this.abiRecordNavigationService.selectedRecord;
      if (record.catalogSource === 'MergeInitiated') {
        showDeleteButton = true;
      } else {
        showDeleteButton = true;
        if (!this.abiUtilityService.isNullOrUndefined(record.preferredProductIndicator)) {
          if (record.preferredProductIndicator.toUpperCase() !== 'N') {
            showDeleteButton = false;
          }
        }
        if (!this.abiUtilityService.isNullOrUndefined(record.mmcPreferredProductIdentifier)) {
          showDeleteButton = false;
        }
        if (!this.abiUtilityService.isNullOrUndefined(record.siteCount)) {
          if (record.siteCount > 0) {
            showDeleteButton = false;
          }
        }
        if (!this.abiUtilityService.isNullOrUndefined(record.equipmentCount)) {
          if (record.equipmentCount > 0) {
            showDeleteButton = false;
          }
        }
        if (showDeleteButton) {
          if ((record.catalogSource.toUpperCase() === 'RESEARCH') &&
            (this.abiUtilityService.isNullOrUndefined(record.approvalNote))) {
            showDeleteButton = false;
          }
        }
      }
    }
    return showDeleteButton;
  }

  public showApproveButton(): boolean {
    let showApproveButton: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      if (this.abiRecordNavigationService.selectedRecord.recordStatus === 'PendingApproval') {
        showApproveButton = true;
      }
    }
    return showApproveButton;
  }

  private onConfirmYesClicked(): void {
    window.scroll(0, 0);
    switch (this.confirmActionName) {
      case 'DiscardChanges':
        this.notificationService.successMsg('Changes to the record have been discarded.');
        this.abiStagingManagementService.resetSelectedRecord();
        break;
      case 'SaveOrDiscard':
        this.onSaveRecord();
        return;
      case 'ResetRecord':
        const id = this.abiRecordNavigationService.selectedRecord.id;
        this.abiStagingManagementService.markRecordIncomplete(id).subscribe(response => {
          this.abiStagingManagementService.setInitialRecord(response);
          this.abiStagingManagementService.resetSelectedRecord();
          this.abiStagingManagementService.updateProductsDataRecord(this.abiRecordNavigationService.selectedRecord);
          this.notificationService.successMsg('The record has been reset to Incomplete.');
        });
        break;
      case 'DeleteRecord':
        this.abiStagingManagementService.deleteRecord(this.abiRecordNavigationService.selectedRecord).subscribe(() => {
          const list: Array<any> = this.abiRecordNavigationService.getProductsData();
          list.splice(this.abiRecordNavigationService.selectedRecordIndex, 1);
          this.abiRecordNavigationService.setProductsData(list);
          if (this.abiRecordNavigationService.getProductsData().length === 0) {
            this.goBack();
          }
          this.abiRecordNavigationService.selectedRecordIndex++;
          if (this.abiRecordNavigationService.selectedRecordIndex >= this.abiRecordNavigationService.getProductsData().length) {
            this.abiRecordNavigationService.selectedRecordIndex--;
          }
          const currentPageNumber = this.abiRecordNavigationService.selectedRecordIndex;
          this.abiStagingManagementService.setInitialRecord(this.abiRecordNavigationService.getProductsData()[currentPageNumber]);
          this.abiStagingManagementService.resetSelectedRecord();
          this.notificationService.successMsg('The record has been deleted.');
        });
    }
    this.confirmActionName = null;
  }

  public showReadonlyView(): boolean {
    let showReadonlyView: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      const recordStatus = this.abiRecordNavigationService.selectedRecord.recordStatus;
      switch (recordStatus) {
        case 'Approved':
        case 'Published':
          showReadonlyView = true;
          break;
        default:
          showReadonlyView = false;
          break;
      }
    }
    return showReadonlyView;
  }

  public packagingEditorModeIsEnabled(): boolean {
    return this.abiStagingManagementService.packagingEditModeEnabled;
  }

  public onCloseRequestApprovalResult(): void {
    this.approvalRequestResult = null;
  }

  public onCloseApprovalResult(): void {
    this.approvalResult = null;
  }

  public onCloseFieldValidationsResult(): void {
    this.fieldValidationsResult = null;
  }

  public showSaveButton(): boolean {
    let showSaveButton: boolean = false;
    if (this.abiStagingManagementService && this.abiRecordNavigationService.selectedRecord) {
      const recordStatus = this.abiRecordNavigationService.selectedRecord.recordStatus;
      switch (recordStatus) {
        case 'Approved':
          showSaveButton = false;
          break;
        case 'Published':
          showSaveButton = (this.abiStagingManagementService.allowPublishedRecordEditing);
          break;
        default:
          showSaveButton = true;
          break;
      }
    }
    return showSaveButton;
  }

  private listContainsValue(list: Array<string>, value: string): boolean {
    let listContainsValue: boolean = false;
    if (list !== null) {
      const index: number = list.indexOf(value);
      listContainsValue = (index !== -1);
    }
    return listContainsValue;
  }

  private validateRecord(record: AbiCatalogStagingRecord): boolean {
    let recordValid = true;

    if (this.utilService.isNullOrEmpty(record.enterpriseProductIdentifier)) {
      recordValid = false;
      this.notificationService.errorMsg('Enterprise Product Identifier is a required field.');
    }
    if (this.utilService.isNullOrEmpty(record.enterpriseProductIdentifierType)) {
      recordValid = false;
      this.notificationService.errorMsg('Enterprise Product Identifier Type is a required field.');
    } else {
      switch (record.enterpriseProductIdentifierType) {
        case 'GTIN':
          if (record.enterpriseProductIdentifier && record.enterpriseProductIdentifier.length !== 14) {
            recordValid = false;
            this.notificationService.errorMsg(`Enterprise Product Identifier of type GTIN '${record.enterpriseProductIdentifier}' must be 14 numeric characters.`);
          }
          break;
        case 'NDC':
          if (record.enterpriseProductIdentifier && record.enterpriseProductIdentifier.length !== 11) {
            recordValid = false;
            this.notificationService.errorMsg(`Enterprise Product Identifier of type NDC '${record.enterpriseProductIdentifier}' must be 11 numeric characters.`);
          }
          break;
        default:
          break;
      }
    }

    if (this.utilService.isNullOrEmpty(record.manufacturer)) {
      recordValid = false;
      this.notificationService.errorMsg('Manufacturer is a required field.');
    }

    if (this.utilService.isNullOrEmpty(record.ndc) && this.utilService.isNullOrEmpty(record.manufacturerCatalogNumber)) {
      recordValid = false;
      this.notificationService.errorMsg('Either an NDC or Manufacturer Catalog Number is required.');
    } else if (!this.utilService.isNullOrEmpty(record.ndc) && record.ndc.length !== 11) {
      recordValid = false;
      this.notificationService.errorMsg(`NDC '${record.ndc}' must be 11 numeric characters.`);
    }

    if (this.utilService.isNullOrEmpty(record.commodityType)) {
      recordValid = false;
      this.notificationService.errorMsg('Commodity Type is a required field.');
    }

    if (this.utilService.isNullOrEmpty(record.clinicalDescription)) {
      recordValid = false;
      this.notificationService.errorMsg('Clinical Description is a required field.');
    }

    if (this.utilService.isNullOrEmpty(record.shortItemDescription)) {
      recordValid = false;
      this.notificationService.errorMsg('Short Item Description is a required field.');
    }

    if (this.utilService.isNullOrEmpty(record.longItemDescription)) {
      recordValid = false;
      this.notificationService.errorMsg('Long Item Description is a required field.');
    }

    const packaging = record.packaging;
    if (packaging !== null && packaging.length > 0) {
      for (let i = 0; i < packaging.length; i++) {
        const pd = packaging[i];
        if (!this.utilService.isNullOrEmpty(pd.gtin) && pd.gtin.length !== 14) {
          recordValid = false;
          this.notificationService.errorMsg(`Packaging Level ${i + 1}: GTIN '${pd.gtin}' must be 14 numeric characters.`);
        }
        if (pd.nsn) {
          for (let j = 0; j < pd.nsn.length; j++) {
            const nsn = pd.nsn[j];
            if (this.utilService.isNullOrEmpty(nsn) || nsn.length !== 13) {
              recordValid = false;
              this.notificationService.errorMsg(`Packaging Level ${i + 1} NSN ${j + 1} '${nsn}' must be 13 numeric characters.`);
            }
          }
        }
      }
    }
    return recordValid;
  }

  public confirmationButtonClicked(value: string): void {
    if (value === 'Yes') {
      this.onConfirmYesClicked();
    } else if (value === 'No' && this.confirmActionName === 'SaveOrDiscard') {
      this.navigationService.back();
    }
  }

  public filesUpdated(): void {
    if (this.showSaveButton()) {
      this.onSaveRecord();
    }
  }
}
