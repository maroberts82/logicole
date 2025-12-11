import {Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from './services/project-management-api.service';
import {ProjectManagementStateService} from './services/project-management-state.service';
import {SlepProject} from '../models/slep-project';
import {PermissionService} from '../../../services/permission.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {DatePipe} from '@angular/common';
import {UtilService} from '../../../services/util.service';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-project-management',
  templateUrl: './project-management.component.html'
})
export class ProjectManagementComponent implements OnInit {

  public isLoading: boolean = false;
  public hasEditPermission: boolean;
  public showOnlyVerifiableProjects: boolean = false;

  @ViewChild('projectManagementDataWrapperComponent')
  public projectManagementDataWrapperComponent: LcDataWrapperComponent;
  public projectManagementDataWrapperSettings: LcDataWrapperSettings = {
    id: 'projectManagementDataWrapper',
    title: 'Project Management',
    titleIcon: 'fas fa-tasks',
    dataFields: [
      {name: 'projectId', label: 'Project ID', filterable: true, sortable: true, exportable: true},
      {name: 'startDate', label: 'Start Date', filterable: true, sortable: true, exportable: true},
      {name: 'endDate', label: 'End Date', filterable: true, sortable: true, exportable: true},
      {name: 'estimatedFdaCostAmt', label: 'FDA Estimated Testing Cost', filterable: true, sortable: true, exportable: true},
      {name: 'finalFdaCostAmt', label: 'FDA Final Testing Cost', filterable: true, sortable: true, exportable: true},
      {name: 'comment', label: 'Comments', filterable: true, sortable: true, exportable: true}
    ],

    sortSettings: {
      sortFields: [
        {name: 'projectId', label: 'Project ID'},
        {name: 'startDate', label: 'Start Date'},
        {name: 'endDate', label: 'End Date'},
        {name: 'estimatedFdaCostAmt', label: 'FDA Estimated Testing Cost'},
        {name: 'finalFdaCostAmt', label: 'FDA Final Testing Cost'},
        {name: 'comment', label: 'Comments'},
      ], defaultSortField: 'projectId',
    },
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Project ID',
          fieldName: 'projectId'
        },
        {
          header: 'Start Date',
          fieldName: 'startDate'
        },
        {
          header: 'End Date',
          fieldName: 'endDate'
        },
        {
          header: 'FDA Estimated Testing Cost',
          fieldName: 'estimatedFdaCostAmt'
        },
        {
          header: 'FDA Final Testing Cost',
          fieldName: 'finalFdaCostAmt'
        },
        {
          header: 'Comments',
          fieldName: 'comment'
        }
      ],
      fileName: 'slepProjectManagement'
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true,
  };

  private addProjectButton: LcHeaderButton = {
    actionId: 'goToAddProject',
    text: 'Add New Project',
    icon: 'fa-plus',
    tooltipSettings: {
      text: 'Click to add a new Project',
      placement: 'right',
      ariaLabel: 'Create a record for a new SLEP project and assign lots to the project.'
    }
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private utilService: UtilService,
              private dmlesDatePipe: DmlesDatePipe,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private projectManagementApiService: ProjectManagementApiService,
              public projectManagementStateService: ProjectManagementStateService) {
  }

  public ngOnInit(): void {
    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_PROJECT_MANAGE);
    if (this.hasEditPermission) {
      this.projectManagementDataWrapperSettings.headerButtons.push(this.addProjectButton);
    }
    this.loadProjects();
  }

  public loadProjects(): void {

    this.isLoading = true;

    this.projectManagementStateService.allProjectsView = [];
    this.projectManagementStateService.displayedProjectsView = [];

    this.projectManagementApiService.getProjectList(true)
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => { this.processResponse(response); });
  }

  private processResponse(response) {
    const slepProjects = response;

    for (let i = 0; i < slepProjects.length; i++) {
      if (!this.utilService.isNullOrEmpty(slepProjects[i].startDate)) {
        slepProjects[i].startDate = this.dmlesDatePipe.transform(slepProjects[i].startDate);
      }
      if (!this.utilService.isNullOrEmpty(slepProjects[i].endDate)) {
        slepProjects[i].endDate = this.dmlesDatePipe.transform(slepProjects[i].endDate);
      }
      if (this.showOnlyVerifiableProjects) {
        if (slepProjects[i].action.indexOf('Verify') > -1){
          this.projectManagementStateService.allProjectsView.push(new SlepProject(slepProjects[i]));
        }
      } else {
        this.projectManagementStateService.allProjectsView[i] = new SlepProject(slepProjects[i]);
      }
    }

    if (this.projectManagementDataWrapperComponent) {
      this.projectManagementDataWrapperComponent.populateDataList(this.projectManagementStateService.allProjectsView);
    }
  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allProjectsView = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedProjectsView = data.length ? data : [];
  }

  public goToAddProject(): void {
    this.navigationService.navigateToState(RouteConstants.SLEP_ADD_PROJECT);
  }

  public goToEditProject(slepProject: SlepProject): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_EDIT_PROJECT, {'slepProject': slepProject});
  }

  public goToVerifyProject(slepProject: SlepProject): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_VERIFY_PROJECT, {'slepProject': slepProject});
  }

  public goToViewProject(slepProject: SlepProject): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_VIEW_PROJECT, {'slepProject': slepProject});
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public needsVerification(slepProject: SlepProject): boolean {
    return slepProject.action.indexOf('Verify') > -1;
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.goToAddProject();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }
}
