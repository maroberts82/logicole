import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {takeUntil, tap} from 'rxjs/operators';
import {ProjectJournalAction} from '../../models/project-journal-action-model';
import {ProjectService} from '../../../services/project.service';
import {ProjectApiService} from '../../../services/project-api.service';
import {ProjectDetailsTabs, TabGroups, TabManagerService} from '../../../../../services/tab-manager.service';

@Component({
  selector: 'lc-project-journal-action-info',
  templateUrl: './project-journal-action-info.component.html'
})
export class ProjectJournalActionInfoComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public projectJournalActionList: Array<ProjectJournalAction> = [];
  public isLoading: boolean = false;
  public projectManagementElement: string = ElementConstants.REAL_PROPERTY_PROJECT_MANAGEMENT;

  @ViewChild('projectJournalActionDataWrapper', {static: true})
  public projectJournalActionDataWrapper: LcDataWrapperComponent;
  public projectJournalActionDataSettings: LcDataWrapperSettings = {
    id: 'projectJournalActionDataWrapper',
    title: 'Project Journal Actions Due Info',
    headerButtons: [],
    dataFields: [
      {name: 'projectNumber', label: 'Project Number', sortable: true, filterable: true, exportable: true},
      {name: 'siteRef.name', label: 'Site', sortable: true, filterable: true, exportable: true},
      {name: 'title', label: 'Project Title', sortable: true, filterable: true, exportable: true},
      {name: 'actionRequired', label: 'Action Required', sortable: true, filterable: true, exportable: true},
      {name: 'actionRequiredDate', label: 'Action Required Date', sortable: true, filterable: true, exportable: true},
      {name: 'journalSubject', label: 'Journal Subject', sortable: true, filterable: true, exportable: true},
      {name: 'projectStatus', label: 'Project Status', sortable: true, filterable: true, exportable: true},
      {name: 'constructionFiscalYear', label: 'Construction Fiscal Year', sortable: true, filterable: true, exportable: true},
      {name: 'journalDate', label: 'Journal Date', sortable: true, filterable: true, exportable: true}
      ],
    sortSettings: {
      sortFields: [
        {name: 'projectNumber', label: 'Project Number'},
        {name: 'siteRef.name', label: 'Site'},
        {name: 'title', label: 'Project Title'},
        {name: 'actionRequired', label: 'Action Required'},
        {name: 'actionRequiredDate', label: 'Action Required Date'},
        {name: 'journalSubject', label: 'Journal Subject'},
        {name: 'projectStatus', label: 'Project Status'},
        {name: 'constructionFiscalYear', label: 'Construction Fiscal Year'},
        {name: 'journalDate', label: 'Journal Date'}
      ],
      sortDirection: '',
      defaultSortField: 'actionRequired'
    },
    exportSettings: {
      columns: [
        {header: 'Project Number', fieldName: 'projectNumber'},
        {header: 'Site Name', fieldName: 'siteRef.name'},
        {header: 'Project Title', fieldName: 'title'},
        {header: 'Action Required', fieldName: 'actionRequired'},
        {header: 'Action Required Date', fieldName: 'actionRequiredDate', dataType: 'date'},
        {header: 'Journal Subject', fieldName: 'journalSubject'},
        {header: 'Project Status', fieldName: 'projectStatus'},
        {header: 'Construction Fiscal Year', fieldName: 'constructionFiscalYear'},
        {header: 'Journal Date', fieldName: 'journalDate', dataType: 'date'}
      ],
      generateHeaders: true,
      fileName: 'projectJournalActionInfo',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true,
    isInnerObject: true
  };

  constructor(private projectService: ProjectService,
              private projectApiService: ProjectApiService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private tabManagerService: TabManagerService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(this.projectManagementElement)) {
      this.loadData();
      this.subscribeToRefresh();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public dataDisplayUpdated(data: ProjectJournalAction[]): void {
    if (data && data.length > 0) {
      this.projectJournalActionList = data || [];
    }
  }

  public onJournalActionClick(project: ProjectJournalAction) {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {
      id: project.id,
    }).then(_ => {
      this.tabManagerService.setSelectedTab(TabGroups.RP_PROJECTS, ProjectDetailsTabs.journalsTab.id);
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public onRefresh() {
    this.loadData();
  }

  public trackActions(index: number, record: ProjectJournalAction) {
    return record.id;
  }

  private loadData() {
    this.isLoading = true;

    this.projectApiService.getProjectsByJournalActionInfo().pipe(
      tap(() => {
        this.isLoading = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((projectJournalActions: ProjectJournalAction[]) => {
      this.projectJournalActionList = projectJournalActions;
      if (this.projectJournalActionDataWrapper) {
        this.projectJournalActionDataWrapper.populateDataList(this.projectJournalActionList);
      }

    });

  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.projectService.refreshJournalActionStats$,
      this.loadData.bind(this));
  }
}

