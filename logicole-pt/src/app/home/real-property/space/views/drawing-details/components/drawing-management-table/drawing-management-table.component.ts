import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {DrawingSummary} from '../../../../models/drawing-summary.model';
import {LoggerService, NotificationService, StateNavigationService} from '../../../../../../../services/core';
import {PermissionService} from '../../../../../../../services/permission.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {SpaceService} from '../../../../../services/space.service';
import {FloorService} from '../../../../../services/floor.service';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {DrawingService} from '../../../../../services/drawing.service';

@Component({
  selector: 'lc-drawing-management-table',
  templateUrl: './drawing-management-table.component.html'
})
export class DrawingManagementTableComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public isDashboard: boolean = false;
  @Input() public isLoading: boolean = false;
  @Input() public allDrawingSummaries: Array<DrawingSummary> = [];
  public displayedDrawingSummaries: Array<DrawingSummary> = [];

  @Output() public refreshClicked: EventEmitter<any> = new EventEmitter();

  @ViewChild('drawingsWrapper', {static: true})
  public drawingsWrapperComponent: LcDataWrapperComponent;
  public drawingsWrapperSettings: LcDataWrapperSettings = {
    id: 'drawingsWrapper',
    title: 'Drawings',
    dataFields: [
      {name: 'drawingName', label: 'Drawing Name', sortable: true, filterable: true, exportable: true},
      {name: 'unitOfMeasure', label: 'Unit of Measure', sortable: true, filterable: true, exportable: true},
      {name: 'fileSizeStr', label: 'File Size', sortable: false, filterable: true, exportable: true},
      {name: 'drawing.fileRef.fileSize', label: 'File Size', sortable: true, filterable: false, exportable: false},
      {name: 'drawing.fileRef.uploadDateTime', label: 'Uploaded Date', sortable: true, filterable: true, exportable: true, dataType: 'dateTime'},
      {name: 'drawing.fileRef.uploadedByName', label: 'Uploaded By', sortable: true, filterable: true, exportable: true},
      {name: 'installationName', label: 'Installation Name', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'floorRef.identifier', label: 'Floor Number', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter Drawings',
      ariaLabel: 'Filter Drawings'
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'drawingName'
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'drawings',
      exportAsExcelCsv: false,
    },
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };

  public drawingsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public canShowAdvanced: boolean = false;
  public canShowBulkUpload: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private bulkUploadHeaderButton: LcHeaderButton = {
    text: 'Bulk Upload',
    actionId: 'bulkUpload',
    icon: 'fas fa-upload'
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingService: DrawingService,
              private floorService: FloorService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private spaceApiService: SpaceApiService,
              private stateNavigationService: StateNavigationService,
              private spaceService: SpaceService) {
  }

  public ngOnInit() {
    this.canShowAdvancedOptions();
    if (this.canShowAdvanced) {
      this.drawingsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges() {
    this.populateDataList();
  }

  public onDrawingRowClicked(drawingSummary: DrawingSummary): void {
    this.drawingService.selectedDrawingSummary = new DrawingSummary(drawingSummary);
    this.spaceService.getFloorById(drawingSummary.floorRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((floor) => {
        this.floorService.setSelectedFloor(floor);
        if (this.isDashboard) {
          this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_DASHBOARD_DETAILS);
        } else {
          this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_VIEW);
        }
      });
  }

  public allDataUpdated(data: DrawingSummary[]): void {
    this.allDrawingSummaries = data || [];
  }

  public dataDisplayUpdated(data: DrawingSummary[]): void {
    this.displayedDrawingSummaries = data || [];
  }

  public populateDataList(): void {
    this.drawingsWrapperComponent.populateDataList(this.allDrawingSummaries);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'bulkUpload':
        this.goToBulkUpload();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public onRefreshButtonClicked(): void {
    this.refreshClicked.emit();
  }

  public toggleAllCheckboxes(selected: boolean): void {
    this.isAllSelected = selected;
    for (let i = 0; i < this.allDrawingSummaries.length; i++) {
      this.allDrawingSummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.populateDataList();
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;
    this.canShowBulkUpload = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_DRAWING_BULK_UPLOAD);

    if (this.canShowBulkUpload) {
      this.canShowAdvanced = true;
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;

    if (this.canShowBulkUpload) {
      this.addHeaderButton(this.bulkUploadHeaderButton);
    }

    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.bulkUploadHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.drawingsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.drawingsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private goToBulkUpload(): void {
    this.drawingService.selectedDrawingSummaries = [];
    for (let i: number = 0; i < this.allDrawingSummaries.length; i++) {
      const drawingSummary: DrawingSummary = this.allDrawingSummaries[i];
      if (drawingSummary.selected) {
        this.drawingService.selectedDrawingSummaries.push(drawingSummary);
      }
    }

    if (this.drawingService.selectedDrawingSummaries.length === 0) {
      this.notificationService.errorMsg('At least one drawing must be selected to do a bulk upload.');
    } else if (this.drawingService.selectedDrawingSummaries.length > 10) {
      this.notificationService.errorMsg('Please limit your selection to 10 drawings for bulk upload.');
    } else {
      this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_BULK_UPLOAD);
    }
  }
}
