import {Component, OnInit, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {Assemblage} from '../../models/assemblage.model';
import {AllowanceImport} from '../../models/allowance-import.model';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {AllowanceUploadApiService} from '../../services/allowance-upload-api.service';
import {AllowanceUploadService} from '../../services/allowance-upload.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Attachment, MessageBoxConfiguration} from '@lc-app-models';
import {UtilService} from '../../../../services/util.service';
import {AllowanceItemImport} from '../../models/allowance-item-import.model';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';

@Component({
  selector: 'lc-assemblage-allowance-upload',
  templateUrl: './assemblage-allowance-upload.component.html'
})
export class AssemblageAllowanceUploadComponent implements OnInit {

  public maxFileSize: number;

  public isAllSelected: boolean;
  public importsLoading: boolean = false;
  public itemImportsLoading: boolean = false;
  public instancesLoading: boolean = false;
  public displayInstances: boolean = true;

  public publishedDateMessage: string = '';

  public attachment: Attachment = null;

  public selectedAllowanceImport: AllowanceImport = null;
  public allowanceImportToDelete: AllowanceImport = new AllowanceImport();
  public allowanceImportToViewErrors: AllowanceImport = new AllowanceImport();

  public allowanceItemImportToDelete: AllowanceItemImport = new AllowanceItemImport();
  public allowanceItemImportToViewErrors: AllowanceItemImport = new AllowanceItemImport();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('deleteAllowanceImportMessageBox', { static: true })
  public deleteAllowanceImportMessageBox: LcMessageBoxComponent;
  public deleteAllowanceImportMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('deleteAllowanceItemImportMessageBox', { static: true })
  public deleteAllowanceItemImportMessageBox: LcMessageBoxComponent;
  public deleteAllowanceItemImportMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('viewAllowanceImportErrorsMessageBox', { static: true })
  public viewAllowanceImportErrorsMessageBox: LcMessageBoxComponent;
  public viewAllowanceImportErrorsMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true
  };

  @ViewChild('viewAllowanceItemImportErrorsMessageBox', { static: true })
  public viewAllowanceItemImportErrorsMessageBox: LcMessageBoxComponent;
  public viewAllowanceItemImportErrorsMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true
  };

  @ViewChild('publishedDateMessageBox', { static: true })
  public publishedDateMessageBox: LcMessageBoxComponent;
  public publishedDateMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  @ViewChild('importWrapper')
  public importWrapperComponent: LcDataWrapperComponent;
  public importWrapperSettings: LcDataWrapperSettings = {
    id: 'allowanceImportWrapper',
    title: 'Allowance Update Files',
    showRefresh: false,
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'publishedDate', label: 'Published Date', filterable: true, sortable: true, exportable: true},
      {name: 'associatedOrganization', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'type', label: 'Type', filterable: true, sortable: true, exportable: true},
      {name: 'fileName', label: 'File Name', filterable: true, sortable: true, exportable: true},
      {name: 'uploadedBy', label: 'Uploaded By', filterable: true, sortable: true, exportable: true},
      {name: 'processingStatus', label: 'Status', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Associated Organization',
          fieldName: 'associatedOrganization'
        },
        {
          header: 'Published Date',
          fieldName: 'publishedDate'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Type',
          fieldName: 'type'
        },
        {
          header: 'File Name',
          fieldName: 'fileName'
        },
        {
          header: 'Uploaded By',
          fieldName: 'uploadedBy'
        },
        {
          header: 'Status',
          fieldName: 'processingStatus'
        }
      ],
      generateHeaders: true,
      fileName: 'allowanceImportFiles',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public importPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  @ViewChild('itemImportWrapper')
  public itemImportWrapperComponent: LcDataWrapperComponent;
  public itemImportWrapperSettings: LcDataWrapperSettings = {
    id: 'allowanceItemImportWrapper',
    title: 'Allowance Item Update Files',
    showRefresh: false,
    dataFields: [
      {name: 'itemId', label: 'Item ID', filterable: true, sortable: true, exportable: true},
      {name: 'allowQuantity', label: 'Allow Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'criticalCode', label: 'Critical Code', filterable: true, sortable: true, exportable: true},
      {name: 'criticalQuantity', label: 'Critical Quantity', filterable: true, sortable: true, exportable: true},
      {name: 'fileName', label: 'File Name', filterable: true, sortable: true, exportable: true},
      {name: 'uploadedBy', label: 'Uploaded By', filterable: true, sortable: true, exportable: true},
      {name: 'processingStatus', label: 'Status', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Item ID',
          fieldName: 'itemId'
        },
        {
          header: 'Allow Quantity',
          fieldName: 'allowQuantity'
        },
        {
          header: 'Critical Code',
          fieldName: 'criticalCode'
        },
        {
          header: 'Critical Quantity',
          fieldName: 'criticalQuantity'
        },
        {
          header: 'File Name',
          fieldName: 'fileName'
        },
        {
          header: 'Uploaded By',
          fieldName: 'uploadedBy'
        },
        {
          header: 'Status',
          fieldName: 'processingStatus'
        }
      ],
      generateHeaders: true,
      fileName: 'allowanceItemImportFiles',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public itemImportPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  @ViewChild('instancesWrapper')
  public instancesWrapperComponent: LcDataWrapperComponent;
  public instancesWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageInstancesWrapper',
    title: 'Assemblage Instance Selection',
    showRefresh: false,
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true, exportable: true},
      {name: 'publishedDate', label: 'Published Date', filterable: true, sortable: true, exportable: true},
      {name: 'associatedOrganizationRef.code', label: 'Associated Organization', filterable: true, sortable: true, exportable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true, exportable: true},
      {name: 'type', label: 'Type', filterable: true, sortable: true, exportable: true},
      {name: 'buildControlNumber', label: 'Build Control Number', filterable: true, sortable: true, exportable: true},
      {name: 'stockNumber', label: 'Stock Number', filterable: true, sortable: true, exportable: true}
    ],
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Assemblage',
          fieldName: 'assemblage'
        },
        {
          header: 'Published Date',
          fieldName: 'publishedDate'
        },
        {
          header: 'Associated Organization',
          fieldName: 'associatedOrganizationRef.code'
        },
        {
          header: 'Description',
          fieldName: 'description'
        },
        {
          header: 'Type',
          fieldName: '.type'
        },
        {
          header: 'Build Control Number',
          fieldName: 'buildControlNumber'
        },
        {
          header: 'Stock Number',
          fieldName: 'stockNumber'
        }
      ],
      generateHeaders: true,
      fileName: 'assemblageInstances',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };
  public instancesPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];

  constructor(private notificationService: NotificationService,
              private stateNavigationService: StateNavigationService,
              public utilService: UtilService,
              public assemblageService: AssemblageService,
              public assemblageApiService: AssemblageApiService,
              public allowanceUploadService: AllowanceUploadService,
              public allowanceUploadApiService: AllowanceUploadApiService) {}

  public ngOnInit() {

    this.getMaxFileSize();
    this.getAllowanceImports();
  }

  public getMaxFileSize() {

    this.allowanceUploadService.getMaxFileSize().subscribe(
      (result) => { this.maxFileSize = result; },
      () => { this.notificationService.errorMsg('Error loading page'); });
  }

  public getAllowanceImports(): void {

    this.importsLoading = true;

    this.clearAllowanceImports();
    this.clearAllowanceItemImports();
    this.clearInstances();

    this.allowanceUploadApiService.getAllowanceImports()
      .pipe(
        finalize(() => { this.importsLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(
        response => { this.processAllowanceImportResponse(response); });
  }

  private processAllowanceImportResponse(response) {
    const allowanceImports = response;
    for (let i = 0; i < allowanceImports.length; i++) {
      this.allowanceUploadService.allAllowanceImports[i] = new AllowanceImport(allowanceImports[i]);
    }
    if (this.importWrapperComponent) {
      this.importWrapperComponent.populateDataList(this.allowanceUploadService.allAllowanceImports);
    }
  }

  public importAllDataUpdated(data: any): void {
    this.allowanceUploadService.allAllowanceImports = data.length ? data : [];
  }

  public importDisplayDataUpdated(data: any): void {
    this.allowanceUploadService.displayedAllowanceImports = data.length ? data : [];
  }

  public itemImportAllDataUpdated(data: any): void {
    this.allowanceUploadService.allAllowanceItemImports = data.length ? data : [];
  }

  public itemImportDisplayDataUpdated(data: any): void {
    this.allowanceUploadService.displayedAllowanceItemImports = data.length ? data : [];
  }

  public rowSelected(row: AllowanceImport) {
    this.selectedAllowanceImport = row;
    this.displayInstances = true;
    this.getAllowanceItemImports(row.id);
    this.getAssemblageInstances(row.identifier, row.increment, row.subAssemblage);
  }

  public trackActiveSectionSummary(index: number, allowanceImport: AllowanceImport) {
    return allowanceImport.id;
  }

  public getAllowanceItemImports(allowanceItemImportId: string): void {

    this.itemImportsLoading = true;
    this.clearAllowanceItemImports();

    this.allowanceUploadApiService.getRelatedAllowanceItemImports(allowanceItemImportId)
      .pipe(
        finalize(() => { this.itemImportsLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(
        response => {
          this.processAllowanceItemImportsResponse(response);
          this.setDisplayInstances(this.selectedAllowanceImport);
        });
  }

  private processAllowanceItemImportsResponse(allowanceItemImports) {
    for (let i = 0; i < allowanceItemImports.length; i++) {
      this.allowanceUploadService.allAllowanceItemImports[i] = new AllowanceItemImport(allowanceItemImports[i]);
    }
    if (this.itemImportWrapperComponent) {
      this.itemImportWrapperComponent.populateDataList(this.allowanceUploadService.allAllowanceItemImports);
    }
  }

  public getAssemblageInstances(identifier: string, increment: string, subAssemblage: string): void {

    this.instancesLoading = true;
    this.clearInstances();

    this.assemblageApiService.getAssemblages(identifier, increment, subAssemblage)
      .pipe(
        finalize(() => { this.instancesLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(
        response => { this.processAssemblageInstancesResponse(response); });
  }

  private processAssemblageInstancesResponse(response) {
    const assemblageInstances = response;
    for (let i = 0; i < assemblageInstances.length; i++) {
      assemblageInstances[i].assemblage =
        assemblageInstances[i].identifier.concat(' ').concat(
          assemblageInstances[i].increment).concat(' ').concat(
          assemblageInstances[i].instance).concat(' ').concat(
          assemblageInstances[i].subAssemblage);
      this.assemblageService.allAssemblageInstances[i] = new Assemblage(assemblageInstances[i]);
    }
    if (this.instancesWrapperComponent) {
      this.instancesWrapperComponent.populateDataList(this.assemblageService.allAssemblageInstances);
    }
  }

  public setDisplayInstances(allowanceImport: AllowanceImport) {

    this.displayInstances = true;

    if (allowanceImport.processingStatus === 'Processed' || allowanceImport.processingStatus === 'Processed with Errors') {
      this.displayInstances = false;
    }

    if (allowanceImport.errors.length > 0) {
      this.displayInstances = false;
    } else {
      for (let i = 0; i < this.allowanceUploadService.allAllowanceItemImports.length; i++) {
        if (this.allowanceUploadService.allAllowanceItemImports[i].errors.length > 0) {
          this.displayInstances = false;
        }
      }
    }
  }

  public instancesAllDataUpdated(data: any): void {
    this.assemblageService.allAssemblageInstances = data.length ? data : [];
  }

  public instancesDisplayDataUpdated(data: any): void {
    this.assemblageService.displayedAssemblageInstances = data.length ? data : [];
  }

  public applyChanges(): void {

    const allowanceImport = this.selectedAllowanceImport;
    if (this.assemblageService.allAssemblageInstances) {
      this.allowanceUploadApiService.processAllowanceImports(this.getSelectedInstances(), this.selectedAllowanceImport)
        .pipe(
          finalize(() => {
            this.displayErrors();
            this.refreshViewWithRowSelected(allowanceImport);
          }),
          takeUntil(this.destroy$))
        .subscribe(
          () => { this.notificationService.successMsg('Allowance Update files successfully processed'); },
          () => { this.notificationService.errorMsg('Allowance Update files could not be processed'); }
        );
    }
  }

  private getSelectedInstances() {
    const instances: Assemblage[] = [];
    for (let i = 0; i < this.assemblageService.allAssemblageInstances.length; i++) {
      const instance = this.assemblageService.allAssemblageInstances[i];
      if (instance.selected) {
        instances.push(instance);
      }
    }
    return instances;
  }

  public processChangesDisabled(): boolean {

    if (this.allowanceUploadService.allAllowanceItemImports.length === 0) {
      return true;
    }

    let disabled: boolean = true;
    for (let i = 0; i < this.assemblageService.allAssemblageInstances.length; i++) {
      if (this.assemblageService.allAssemblageInstances[i].selected) {
        disabled = false;
        break;
      }
    }

    return disabled;
  }

  private displayErrors() {
    this.allowanceUploadApiService.getRelatedAllowanceItemImports(this.selectedAllowanceImport.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(allowanceItemImports => {
        if (allowanceItemImports) {
          for (let i = 0; i < allowanceItemImports.length; i++) {
            for (let j = 0; j < allowanceItemImports[i].errors.length; j++) {
              this.notificationService.errorMsg(allowanceItemImports[i].errors[j]);
            }
          }
        }
      });
  }

  public refreshView() {
    this.getAllowanceImports();
    this.clearInstances();
  }

  public refreshViewWithRowSelected(allowanceImport: AllowanceImport) {
    this.getAllowanceImports();
    this.clearInstances();
    this.rowSelected(allowanceImport);
  }

  public viewAllowanceImportErrors(allowanceImport: AllowanceImport) {
    this.allowanceImportToViewErrors = allowanceImport;
    this.viewAllowanceImportErrorsMessageBox.showDialog();
  }

  public viewAllowanceItemImportErrors(allowanceItemImport: AllowanceItemImport) {
    this.allowanceItemImportToViewErrors = allowanceItemImport;
    this.viewAllowanceItemImportErrorsMessageBox.showDialog();
  }

  public getAllowanceImportErrorMessages(): string {
    let msg = '';

    for (let i = 0; i < this.allowanceImportToViewErrors.errors.length; i++) {
      msg += this.allowanceImportToViewErrors.errors[i] + '<br/>';
    }

    return msg;
  }

  public getAllowanceItemImportErrorMessages(): string {
    let msg = '';

    for (let i = 0; i < this.allowanceItemImportToViewErrors.errors.length; i++) {
      msg += this.allowanceItemImportToViewErrors.errors[i] + '<br/>';
    }

    return msg;
  }

  public editImport(allowanceImport: AllowanceImport) {

    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteAssemblageConstants.ASSEMBLAGE_ALLOWANCE_UPLOAD_CORRECTION,
      {'allowanceImport': allowanceImport});
  }

  public editItemImport(allowanceItemImport: AllowanceItemImport) {

    this.stateNavigationService.navigateToStateWithDataParameters(
      RouteAssemblageConstants.ASSEMBLAGE_ALLOWANCE_UPLOAD_CORRECTION,
      {'allowanceItemImport': allowanceItemImport});
  }

  public deleteAllowanceImport(allowanceImport: AllowanceImport) {
    this.allowanceImportToDelete = allowanceImport;
    this.deleteAllowanceImportMessageBox.showDialog();
  }

  public deleteAllowanceItemImport(allowanceItemImport: AllowanceItemImport) {
    this.allowanceItemImportToDelete = allowanceItemImport;
    this.deleteAllowanceItemImportMessageBox.showDialog();
  }

  public confirmAllowanceImportDeletion(value) {
    if (value === 'Yes') {
      this.deleteAllowanceImportById();
    } else {
      this.allowanceImportToDelete = new AllowanceImport();
    }
  }

  public confirmAllowanceItemImportDeletion(value) {
    if (value === 'Yes') {
      this.deleteAllowanceItemImportById();
    } else {
      this.allowanceItemImportToDelete = new AllowanceItemImport();
    }
  }

  public getAllowanceImportDeletionConfirmationMessage(): string {
    if (this.allowanceImportToDelete.assemblage) {
      return 'Are you sure you want to delete ' + this.allowanceImportToDelete.assemblage + '?';
    } else {
      return 'Are you sure you want to delete ' + this.allowanceImportToDelete.fileName + '?';
    }
  }

  public getAllowanceItemImportDeletionConfirmationMessage(): string {
    if (this.allowanceItemImportToDelete.itemId) {
      return 'Are you sure you want to delete ' + this.allowanceItemImportToDelete.itemId + '?';
    } else {
      return 'Are you sure you want to delete ' + this.allowanceItemImportToDelete.fileName + '?';
    }
  }

  public processChanges() {

    this.publishedDateMessage = '';

    for (let i = 0; i < this.assemblageService.allAssemblageInstances.length; i++) {

      if (this.assemblageService.allAssemblageInstances[i].selected) {

        const instanceDate = this.utilService.formatDateToCompare(this.assemblageService.allAssemblageInstances[i].publishedDate);
        const importDate = this.utilService.formatDateToCompare(this.selectedAllowanceImport.publishedDate);

        if (instanceDate > importDate) {
          this.publishedDateMessage += this.assemblageService.allAssemblageInstances[i].assemblage + '<br/>';
        }
      }
    }

    if (this.publishedDateMessage.length > 0) {
      this.publishedDateMessageBox.showDialog();
    } else {
      this.applyChanges();
    }
  }

  public confirmProcessChanges(value) {
    if (value === 'Yes') {
      this.applyChanges();
    } else {
      this.publishedDateMessage = '';
    }
  }

  public getProcessChangesConfirmationMessage(): string {
    return 'Published Date in the Allowance Import file is before the Published Date for the following Instances:<br/><br/>' +
      this.publishedDateMessage +
      '<br/>Would you like to continue?';
  }

  public onSelectAllSwitchClick(): void {
    this.assemblageService.allAssemblageInstances.forEach(group => group['selected'] = this.isAllSelected);
  }

  public deleteAllowanceImportById() {

    this.importsLoading = true;
    this.allowanceUploadApiService.deleteAllowanceImportById(this.allowanceImportToDelete.id)
      .pipe(
        finalize(() => { this.importsLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllowanceImports();
        this.clearAllowanceItemImports();
        this.clearInstances();
        this.allowanceImportToDelete = new AllowanceImport();
      });
  }

  public deleteAllowanceItemImportById() {

    this.itemImportsLoading = true;
    this.allowanceUploadApiService.deleteAllowanceItemImportById(this.allowanceItemImportToDelete.id)
      .pipe(
        finalize(() => { this.itemImportsLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(_ => {
        this.getAllowanceImports();
        this.clearAllowanceItemImports();
        this.clearInstances();
        this.allowanceItemImportToDelete = new AllowanceItemImport();
      });
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  private clearAllowanceImports() {
    this.allowanceUploadService.allAllowanceImports = [];
    this.allowanceUploadService.displayedAllowanceImports = [];
  }

  private clearAllowanceItemImports() {
    this.allowanceUploadService.allAllowanceItemImports = [];
    this.allowanceUploadService.displayedAllowanceItemImports = [];
  }

  private clearInstances() {
    this.assemblageService.allAssemblageInstances = [];
    this.assemblageService.displayedAssemblageInstances = [];
  }
}
