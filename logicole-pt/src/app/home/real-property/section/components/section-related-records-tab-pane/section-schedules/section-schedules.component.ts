import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcSearchFiltersComponent} from '@lc-common-components';
import {SectionService} from '../../../../services/section.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '../../../../../../constants';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {Schedule} from '../../../../../asset/maintenance-schedule/models/schedule.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-section-schedules',
  templateUrl: './section-schedules.component.html',
  styles: []
})

export class SectionSchedulesComponent implements OnInit, OnDestroy {
  public sectionSchedules: Schedule [] = [];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public canViewSelectedSchedules: boolean = false;
  public isLoadingSchedules: boolean = false;

  @ViewChild('schedulesDataWrapper')
  public schedulesDataWrapper: LcDataWrapperComponent;
  public schedulesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'schedulesDataWrapper',
    title: 'Related Schedules',
    isInnerObject: false,
    dataFields: [
      {label: 'Schedule Identifier', name: 'scheduleIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Procedure Identifier', name: 'maintenanceProcedureRef.procedureIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Equipment Identifier', name: 'assetRefsDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Quality Assurance', name: 'isQualityAssuranceRequiredDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Quality Control', name: 'isQualityControlRequiredDisplay', sortable: true, filterable: true, exportable: true},
      {label: 'Start Date', name: 'startDate', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {label: 'End Date', name: 'endDate', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {label: 'Frequency', name: 'maintenanceProcedureRef.frequencyRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Recurrence', name: 'recurrence.recurrenceType', sortable: false, filterable: false, exportable: false},
      {label: 'Estimated Cost', name: 'estimatedCost', sortable: true, filterable: true, exportable: true, dataType: 'money'},
    ],
    filterSettings: {
      placeholder: "Filter Schedules",
      ariaLabel: "Filter Schedules"
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'sectionSchedules',
      exportAsExcelCsv: false
    },
    isCollapsible: true,
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild('schedulesTable', {static: true})
  public schedulesTable: ElementRef<HTMLTableElement>;

  @ViewChild(LcSearchFiltersComponent, {static: true})
  public searchFiltersComponent: LcSearchFiltersComponent;

  constructor(private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public sectionService: SectionService,
              public utilService: UtilService,
              public datePipe: DmlesDatePipe){
  }

  public ngOnInit() {
    this.canViewScheduleDetails();
    this.loadSectionSchedules();
    this.subscribeToSchedulesAfterUpdate();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public canViewScheduleDetails(){
    this.canViewSelectedSchedules = (this.permissionService.checkElements(ElementConstants.ASSET_MAINTENANCE_SCHEDULES));
  }
  public subscribeToSchedulesAfterUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.sectionService.refreshSchedulesList$,
      this.populateSchedules.bind(this)
    );
  }

  public loadSectionSchedules() {
    this.populateSchedules();
  }

  public populateSchedules(): void {
    this.sectionSchedules = [];
    const assetIds: string[] = [];

    if (this.sectionService.selectedSection.assetRefList) {
      for (const assetRef of this.sectionService.selectedSection.assetRefList) {
        assetIds.push(assetRef.id);
      }
      this.isLoadingSchedules = true;
      this.sectionService.getSchedulesByAssetIds(assetIds)
        .pipe(takeUntil(this.destroy$))
        .subscribe( schedules => {
          this.sectionSchedules = this.mapExtraFields(schedules);
          if ( this.schedulesDataWrapper ) {
            this.schedulesDataWrapper.populateDataList(this.sectionSchedules);
          }
          this.isLoadingSchedules = false;
        });
    }

  }

  private mapExtraFields(schedules: Schedule[]) {
    return schedules.map( schedule => {
         return {
           ...schedule,
           assetRefsDisplay: this.createAssetRefsForDisplay(schedule),
           isQualityAssuranceRequiredDisplay: schedule.isQualityAssuranceRequired ? 'Yes' : 'No',
           isQualityControlRequiredDisplay: schedule.isQualityControlRequired ? 'Yes' : 'No'
         };
      });
  }
  private createAssetRefsForDisplay(schedule: Schedule): string {
    let assetRefsDisplay: string = '';

    if (!this.utilService.isArrayNullOrEmpty(schedule.assetRefs)) {
      for (const assetRef of schedule.assetRefs) {
        assetRefsDisplay += assetRef.identifier;
      }
      return assetRefsDisplay;
    }
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.sectionSchedules = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public refreshButtonClicked(): void {
    this.populateSchedules();
  }

  public selectSchedule(selectedSchedule: Schedule): void {
    if (selectedSchedule != null) {
      this.navigationService.navigateToStateWithDataParameters(
        RouteConstants.ASSET_MAINTENANCE_SCHEDULES_DETAIL,
        {'id': selectedSchedule.id}, true);
    }
  }
}
