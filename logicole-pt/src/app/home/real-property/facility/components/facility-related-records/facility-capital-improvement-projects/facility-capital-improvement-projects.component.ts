import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {switchMap, takeUntil} from 'rxjs/operators';
import {ProjectApiService} from '../../../../services/project-api.service';
import {ProjectSummary} from '../../../../project/models/project-summary.model';
import {FacilityService} from '../../../../services/facility.service';
import {ProjectService} from '../../../../services/project.service';
import {ElementConstants} from '../../../../../../constants';
import {Facility} from '../../../../models/facility.model';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-facility-capital-improvement-projects',
  templateUrl: './facility-capital-improvement-projects.component.html'
})
export class FacilityCapitalImprovementProjectsComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public facility: Facility;

  private facilityUpdated$: Subject<string> = new Subject<string>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoading: boolean = false;
  public canViewSelectedProject: string = ElementConstants.REAL_PROPERTY_PROJECT_VIEW;
  public projectSummaries: ProjectSummary[] = [];

  @ViewChild('capitalImprovementProjectsDataWrapper', {static: true})
  public capitalImprovementProjectsDataWrapper: LcDataWrapperComponent;
  public capitalImprovementProjectsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'capitalImprovementProjectsDataWrapper',
    title: 'Related Projects',
    isInnerObject: false,
    isCollapsible: true,
      dataFields: [
      {label: 'Project Number', name: 'projectNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Project Title', name: 'projectTitle', sortable: true, filterable: true, exportable: true},
      {label: 'Project Type', name: 'projectType', sortable: true, filterable: true, exportable: true},
      {label: 'Last Completed Milestone', name: 'lastCompletedMilestoneCode', sortable: true, filterable: true, exportable: true},
      {label: 'Actual Comp/Cancel Date', name: 'projectActualCompOrCancelDate', sortable: true, filterable: true, exportable: true},
      {label: 'Capital Improvement Reason', name: 'capitalImprovementCode', sortable: true, filterable: true, exportable: true},
      {label: 'Capital Improvement Placed in Service Date', name: 'placedInServiceDate', sortable: true, filterable: true, exportable: true},
      {label: 'Capital Improvement Recorded Cost', name: 'recordedCost', sortable: true, filterable: true, exportable: true},
      {label: 'Capital Improvement Estimated Useful Adjustment Qty (Years)', name: 'estimatedUsefulQuantity', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'projectNumber', label: 'Project Number'},
        {name: 'projectTitle', label: 'Project Title'},
        {name: 'projectType', label: 'Project Type'},
        {name: 'lastCompletedMilestoneCode', label: 'Last Completed Milestone'},
        {name: 'projectActualCompOrCancelDate', label: 'Actual Comp/Cancel Date'},
        {name: 'capitalImprovementCode', label: 'Capital Improvement Reason'},
        {name: 'placedInServiceDate', label: 'Capital Improvement Placed in Service Date'},
        {name: 'recordedCost', label: 'Capital Improvement Recorded Cost'},
        {name: 'estimatedUsefulQuantity', label: 'Capital Improvement Estimated Useful Adjustment Qty (Years)'}
      ],
      defaultSortField: 'projectActualCompOrCancelDate'
    },
    exportSettings: {
      columns: [
        {
          header: 'Project Number',
          fieldName: 'projectNumber'
        },
        {
          header: 'Project Title',
          fieldName: 'projectTitle'
        },
        {
          header: 'Project Type',
          fieldName: 'projectType'
        },
        {
          header: 'Last Completed Milestone',
          fieldName: 'lastCompletedMilestoneCode'
        },
        {
          header: 'Actual Comp/Cancel Date',
          fieldName: 'projectActualCompOrCancelDate'
        },
        {
          header: 'Capital Improvement Reason',
          fieldName: 'capitalImprovementCode'
        },
        {
          header: 'Capital Improvement Placed in Service Date',
          fieldName: 'placedInServiceDate'
        },
        {
          header: 'Capital Improvement Recorded Cost',
          fieldName: 'recordedCost'
        },
        {
          header: 'Capital Improvement Estimated Useful Adjustment Qty (Years)',
          fieldName: 'estimatedUsefulQuantity'
        }
      ],
      generateHeaders: true,
      fileName: 'capitalImprovementProjects',
      exportAsExcelCsv: false,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public capitalImprovementProjectsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private facilityService: FacilityService,
              private projectApiService: ProjectApiService,
              private projectService: ProjectService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadCapitalImprovementProjects();
    this.facilityUpdated$.next(this.facility.id);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.facilityUpdated$.next(changes.facility.currentValue.id);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadCapitalImprovementProjects() {
    this.facilityUpdated$
      .pipe(
        switchMap(facilityId => {
          this.isLoading = true;
          return this.projectApiService.getAllProjectsByFacilityId(facilityId);
        }),
        takeUntil(this.destroy$)
      )
      .subscribe((projectSummaries: ProjectSummary[]) => {
        this.projectSummaries = projectSummaries;
        this.capitalImprovementProjectsDataWrapper.populateDataList(this.projectSummaries);
        this.isLoading = false;
      });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.projectSummaries = allData || [];
  }

  public selectProjectSummary(selectedProjectSummary: ProjectSummary): void {
    this.projectService.displaySingleProject(selectedProjectSummary);
  }
}
