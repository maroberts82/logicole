import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {COBieApiService} from '../../../services/cobie-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {COBieFileExport} from '../../models/cobie-file-export.model';
import {takeUntil} from 'rxjs/operators';
import {saveAs} from 'file-saver';
import {NotificationService} from '@lc-services/*';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-cobie-export',
  templateUrl: './cobie-export.component.html'
})
export class COBieExportComponent implements OnInit, OnDestroy {

  @Input() public isLoading = false;
  @Output() public refreshClicked = new EventEmitter();

  public allCobieFileExports: Array<COBieFileExport> = [];
  public displayedCobieFileExports: Array<COBieFileExport> = [];

  @ViewChild('cobieFileExportWrapper', {static: true})
  public cobieFileExportWrapperComponent: LcDataWrapperComponent;
  public cobieFileExportWrapperSettings: LcDataWrapperSettings = {
    id: 'cobieFileExportWrapper',
    title: 'COBie Exports',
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
      {name: 'processingStatus', label: 'Processing Status', sortable: true, filterable: true, exportable: true},
      {name: 'exportTemplateOnly', label: 'Template Only', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter COBie Exports',
      ariaLabel: 'Filter COBie Exports'
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'fileRef.uploadedFileName'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'cobieFileExports',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    showExport: false,
  };

  @ViewChild('deleteExportMessageBox', {static: true}) public deleteExportMessageBox: LcMessageBoxComponent;
  public deleteExportMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public canShowDownloadExports: boolean = false;
  public canShowDeleteExports: boolean = false;
  private exportToDelete: COBieFileExport;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private cobieApiService: COBieApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.canShowDownloadExports = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_EXPORT_DOWNLOAD);
    this.canShowDeleteExports = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_COBIE_EXPORT_DELETE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public populateDataList(dataList: COBieFileExport[]): void {
    this.cobieFileExportWrapperComponent.populateDataList(dataList);
  }

  public onDownloadClicked(cobieFileExport: COBieFileExport): void {
    this.cobieApiService.downloadCOBieFile(cobieFileExport.fileRef.fileId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((response) => {
        const file = new Blob([response], {type: 'text/plain;charset=utf-8'});
        saveAs(file, cobieFileExport.fileRef.uploadedFileName);
      }, () => {
        this.notificationService.errorMsg('Error retrieving the file. Please contact your system administrator.');
      });
  }

  public onDeleteClicked(cobieFileExport: COBieFileExport): void {
    this.exportToDelete = cobieFileExport;
    this.deleteExportMessageBox.showDialog();
  }

  public confirmDeleteExport(action: string) {
    if (action === 'Yes') {
      this.cobieApiService.deleteCOBieExportFile(this.exportToDelete.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((response) => {
          if (response) {
            this.refreshClicked.emit();
            this.notificationService.successMsg('COBie Export File deleted.');
          } else {
            this.notificationService.errorMsg('COBie Export File could not be deleted.');
          }
        });
    } else {
      this.exportToDelete = null;
    }
  }

  public allDataUpdated(data: COBieFileExport[]): void {
    this.allCobieFileExports = data || [];
  }

  public dataDisplayUpdated(data: COBieFileExport[]): void {
    this.displayedCobieFileExports = data || [];
  }

  public refreshButtonClicked(): void {
    this.refreshClicked.emit();
  }
}
