import {Component, OnInit, ViewChild} from '@angular/core';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {PermissionService} from '../../../../services/permission.service';
import {Transition} from '@uirouter/core';
import {SlepProject} from '../../models/slep-project';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SlepLot} from '../../models/slep-lot';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-view-project',
  templateUrl: './view-project.component.html'
})
export class ViewProjectComponent implements OnInit {

  private transitionParams: any;

  public hasEditPermission: boolean;
  public isLoading: boolean = false;

  public slepProject: SlepProject = new SlepProject();

  @ViewChild('viewProjectDataWrapperComponent')
  public viewProjectDataWrapperComponent: LcDataWrapperComponent;
  public viewProjectDataWrapperSettings: LcDataWrapperSettings = {
    id: 'viewProjectDataWrapper',
    title: 'Lots Assigned to Project',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: true},
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'fdaStatus', label: 'New Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'origExpDate', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'expDate', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'newExpDate', label: 'New Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'fdaDecision', label: 'FDA Decision', filterable: true, sortable: true, exportable: true},
      {name: 'fdaDecisionDate', label: 'FDA Decision Date', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 20
    },
    sortSettings: {
      sortFields: [
        {name: 'nsn', label: 'NSN'},
        {name: 'nomenclature', label: 'Nomenclature'},
        {name: 'lotNum', label: 'Lot Number'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'ndc', label: 'NDC'},
        {name: 'status', label: 'Lot Status'},
        {name: 'fdaStatus', label: 'New Lot Status'},
        {name: 'origExpDate', label: 'Original Expiration Date'},
        {name: 'expDate', label: 'Current Expiration Date'},
        {name: 'newExpDate', label: 'New Expiration Date'},
        {name: 'fdaDecision', label: 'FDA Decision'},
        {name: 'fdaDecisionDate', label: 'FDA Decision Date'}
      ], defaultSortField: 'nsn',
    },
    exportSettings: {
      columns: [
        {
          header: 'NSN',
          fieldName: 'nsn'
        },
        {
          header: 'Nomenclature',
          fieldName: 'nomenclature'
        },
        {
          header: 'Lot Number',
          fieldName: 'lotNum'
        },
        {
          header: 'Manufacturer',
          fieldName: 'manufacturer'
        },
        {
          header: 'NDC',
          fieldName: 'ndc'
        },
        {
          header: 'Lot Status',
          fieldName: 'status'
        },
        {
          header: 'New Lot Status',
          fieldName: 'fdaStatus'
        },
        {
          header: 'Original Expiration Date',
          fieldName: 'origExpDate'
        },
        {
          header: 'Current Expiration Date',
          fieldName: 'expDate'
        },
        {
          header: 'New Expiration Date',
          fieldName: 'newExpDate'
        },
        {
          header: 'FDA Decision',
          fieldName: 'fdaDecision'
        },
        {
          header: 'FDA Decision Date',
          fieldName: 'fdaDecisionDate'
        }
      ],
      fileName: 'slepViewProject'
    },
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public projectManagementApiService: ProjectManagementApiService,
              public projectManagementStateService: ProjectManagementStateService,
              private transition: Transition,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit(): void {

    this.hasEditPermission = this.permissionService.checkElements(ElementConstants.SLEP_PROJECT_MANAGE);

    this.transitionParams = this.transition.params();
    this.slepProject = this.transitionParams.slepProject;

    if (this.slepProject) {
      this.loadProjectDetails();
    }
  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allAssignedLotsView = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedAssignedLotsView = data.length ? data : [];
  }

  public goToProjectManagement(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_PROJECT_MANAGEMENT, null, true);
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public loadProjectDetails(): void {

    this.isLoading = true;

    this.projectManagementStateService.allAssignedLotsView = [];
    this.projectManagementStateService.displayedAssignedLotsView = [];

    this.projectManagementApiService.getProjectDetails(this.slepProject.projectId, false)
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => {
        this.slepProject = response;
        this.slepProject.assignedLots = this.projectManagementApiService.flattenProjectDetailsData(response);
        this.processResponse();
      });
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  private processResponse() {
    for (let i = 0; i < this.slepProject.assignedLots.length; i++) {
      this.projectManagementStateService.allAssignedLotsView[i] = new SlepLot(this.slepProject.assignedLots[i]);

      this.projectManagementStateService.allAssignedLotsView[i].fdaDecisionDate = this.datePipe.transform(
        this.projectManagementStateService.allAssignedLotsView[i].fdaDecisionDate);
      this.projectManagementStateService.allAssignedLotsView[i].expDate = this.datePipe.transform(
        this.projectManagementStateService.allAssignedLotsView[i].expDate);
      this.projectManagementStateService.allAssignedLotsView[i].newExpDate = this.datePipe.transform(
        this.projectManagementStateService.allAssignedLotsView[i].newExpDate);
      this.projectManagementStateService.allAssignedLotsView[i].origExpDate = this.datePipe.transform(
        this.projectManagementStateService.allAssignedLotsView[i].origExpDate);
    }
    if (this.viewProjectDataWrapperComponent) {
      this.viewProjectDataWrapperComponent.populateDataList(this.projectManagementStateService.allAssignedLotsView);
    }
  }
}
