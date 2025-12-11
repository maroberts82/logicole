import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {COBieFileImport} from '../../models/cobie-file-import.model';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-cobie-import',
  templateUrl: './cobie-import.component.html'
})
export class COBieImportComponent implements OnInit, OnDestroy {

  @Input() public isLoading = false;
  @Output() public refreshClicked = new EventEmitter();

  public allCobieFileImports: Array<COBieFileImport> = [];
  public displayedCobieFileImports: Array<COBieFileImport> = [];

  @ViewChild('cobieFileImportWrapper', {static: true})
  public cobieFileImportWrapperComponent: LcDataWrapperComponent;
  public cobieFileImportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieFileImportWrapper',
    title: 'COBie Imports',
    isInnerObject: true,
    dataFields: [
      {name: 'fileRef.uploadedFileName', label: 'File Name', sortable: true, filterable: true, exportable: true},
      {name: 'fileSizeStr', label: 'File Size', sortable: false, filterable: true, exportable: true},
      {name: 'fileRef.fileSize', label: 'File Size', sortable: true, filterable: false, exportable: false},
      {name: 'fileRef.uploadDateTime', label: 'Uploaded Date', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'fileRef.uploadedByName', label: 'Uploaded By', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'processingStatus', label: 'Processing Status', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter COBie Imports',
      ariaLabel: 'Filter COBie Imports'
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'fileRef.uploadedFileName'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieFileImports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    showExport: false,
  };

  @ViewChild('deleteImportMessageBox', {static: true}) public deleteImportMessageBox: LcMessageBoxComponent;
  public deleteImportMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public canShowDeleteImports: boolean = false;
  private importToDelete: COBieFileImport;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.canShowDeleteImports = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_IMPORT_DELETE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public populateDataList(dataList: COBieFileImport[]): void {
    this.cobieFileImportWrapperComponent.populateDataList(dataList);
  }

  public onCOBieFileClicked(cobieFileImport: COBieFileImport): void {
    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_COBIE_DETAILS, {
      'cobieFileImport': cobieFileImport
    });
  }

  public onDeleteClicked(cobieFileImport: COBieFileImport): void {
    this.importToDelete = cobieFileImport;
    this.deleteImportMessageBox.showDialog();
  }

  public confirmDeleteImport(action: string) {
    if (action === 'Yes') {
      this.cobieApiService.deleteCOBieImportFile(this.importToDelete.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response) => {
          if (response) {
            this.refreshClicked.emit();
            this.notificationService.successMsg('COBie Import File deleted.');
          } else {
            this.notificationService.errorMsg('COBie Import File could not be deleted.');
          }
        });
    } else {
      this.importToDelete = null;
    }
  }

  public allDataUpdated(data: COBieFileImport[]): void {
    this.allCobieFileImports = data || [];
  }

  public dataDisplayUpdated(data: COBieFileImport[]): void {
    this.displayedCobieFileImports = data || [];
  }

  public refreshButtonClicked(): void {
    this.refreshClicked.emit();
  }
}
