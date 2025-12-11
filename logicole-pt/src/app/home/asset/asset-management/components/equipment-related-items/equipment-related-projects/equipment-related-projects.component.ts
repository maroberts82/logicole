import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';
import {ProjectSummary} from '../../../../../real-property/project/models/project-summary.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {AssetService} from '../../../services/asset.service';
import {UtilService} from '../../../../../../services/util.service';
import {ProjectService} from '../../../../../real-property/services/project.service';

@Component({
  selector: 'lc-equipment-related-projects',
  templateUrl: './equipment-related-projects.component.html',
  styleUrls: []
})
export class EquipmentRelatedProjectsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isProjectsLoading: boolean = false;

  public canViewSelectedProject: string = ElementConstants.REAL_PROPERTY_PROJECT_VIEW;
  public projectSummaries: ProjectSummary[] = [];

  @ViewChild('projectsDataWrapper', {static: true})
  public projectsDataWrapper: LcDataWrapperComponent;
  public projectsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'projectsDataWrapper',
    title: 'Projects',
    isInnerObject: true,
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
        {header: 'Project Number', fieldName: 'projectNumber'},
        {header: 'Project Title', fieldName: 'projectTitle'},
        {header: 'Project Type', fieldName: 'projectType'},
        {header: 'Last Completed Milestone', fieldName: 'lastCompletedMilestoneCode'},
        {header: 'Actual Comp/Cancel Date', fieldName: 'projectActualCompOrCancelDate'},
        {header: 'Capital Improvement Reason', fieldName: 'capitalImprovementCode'},
        {header: 'Capital Improvement Placed in Service Date', fieldName: 'placedInServiceDate'},
        {header: 'Capital Improvement Recorded Cost', fieldName: 'recordedCost'},
        {header: 'Capital Improvement Estimated Useful Adjustment Qty (Years)', fieldName: 'estimatedUsefulQuantity'}
      ],
      generateHeaders: true,
      fileName: 'Projects',
      exportAsExcelCsv: false,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  constructor(public assetService: AssetService,
              private projectService: ProjectService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.onLoadProjects();
    this.utilService.subscribeToRefresh(this.destroy$,
      this.assetService.refreshRelatedProjects$,
      this.onLoadProjects.bind(this));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onLoadProjects() {
    this.isProjectsLoading = true;
    this.assetService.getProjectsByAssetId(this.assetService.selectedAsset.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProjectsLoading = false; }))
      .subscribe((projectSummaries: ProjectSummary[]) => {
        this.projectSummaries = projectSummaries;
        this.projectsDataWrapper.populateDataList(this.projectSummaries);
    });
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.projectSummaries = allData || [];
  }

  public selectProjectSummary(selectedProjectSummary: ProjectSummary): void {
    this.projectService.displaySingleProject(selectedProjectSummary);
  }
}
