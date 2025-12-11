import {Component, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {SlepProject} from '../../models/slep-project';
import {Transition} from '@uirouter/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {SlepLot} from '../../models/slep-lot';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-verify-project',
  templateUrl: './verify-project.component.html'
})
export class VerifyProjectComponent implements OnInit {

  private transitionParams: any;

  public isLoading: boolean = false;
  public isAllSelected: boolean = false;

  public slepProject: SlepProject = new SlepProject();

  private verifyHeaderButton: LcHeaderButton = {
    text: 'Verify Selected Lots',
    actionId: 'verifySelectedLots',
    icon: 'fas fa-thumbs-up'
  };

  @ViewChild('verifyProjectDataWrapperComponent')
  public verifyProjectDataWrapperComponent: LcDataWrapperComponent;
  public verifyProjectDataWrapperSettings: LcDataWrapperSettings = {
    id: 'verifyProjectDataWrapper',
    title: 'Lots Requiring Verification',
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
      fileName: 'slepVerifyProject'
    },
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public projectManagementApiService: ProjectManagementApiService,
              public projectManagementStateService: ProjectManagementStateService,
              private transition: Transition,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit(): void {

    this.transitionParams = this.transition.params();
    this.slepProject = this.transitionParams.slepProject;

    if (this.slepProject) {
      this.loadLots();
      this.addHeaderButton(this.verifyHeaderButton);
    }
  }

  public loadLots(): void {

    this.isLoading = true;

    this.projectManagementStateService.allLotsToVerify = [];
    this.projectManagementStateService.displayedLotsToVerify = [];
    this.projectManagementStateService.selectedLotsToVerify = [];

    this.projectManagementApiService.getProjectDetails(this.slepProject.projectId, true)
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => {
        this.slepProject = response;
        this.slepProject.assignedLots = this.projectManagementApiService.flattenProjectDetailsData(response);
        this.processResponse();
      });

  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allLotsToVerify = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedLotsToVerify = data.length ? data : [];
  }

  public goToProjectManagement(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_PROJECT_MANAGEMENT, null, true);
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public onSelectAllSwitchClick(): void {
    this.projectManagementStateService.allLotsToVerify.forEach(slepLot => slepLot['selected'] = this.isAllSelected);
  }

  public submit(): void {

    this.setSelected();

    if (this.projectManagementStateService.selectedLotsToVerify.length === 0) {
      this.notificationService.errorMsg('No lots were selected for verification.');
    } else {
      const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.selectedLotsToVerify);

      this.projectManagementApiService.verifyProject(data).subscribe(
        () => {
          this.notificationService.successMsg('The selected lot(s) have been verified.');
          this.loadLots();
        }
      );
    }
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'verifySelectedLots':
        this.submit();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  private processResponse() {
    for (let i = 0; i < this.slepProject.assignedLots.length; i++) {
      this.projectManagementStateService.allLotsToVerify[i] = new SlepLot(this.slepProject.assignedLots[i]);

      this.projectManagementStateService.allLotsToVerify[i].origExpDate = this.datePipe.transform(
        this.projectManagementStateService.allLotsToVerify[i].origExpDate);
      this.projectManagementStateService.allLotsToVerify[i].newExpDate = this.datePipe.transform(
        this.projectManagementStateService.allLotsToVerify[i].newExpDate);
      this.projectManagementStateService.allLotsToVerify[i].expDate = this.datePipe.transform(
        this.projectManagementStateService.allLotsToVerify[i].expDate);
      this.projectManagementStateService.allLotsToVerify[i].fdaDecisionDate = this.datePipe.transform(
        this.projectManagementStateService.allLotsToVerify[i].fdaDecisionDate);
    }
    if (this.verifyProjectDataWrapperComponent) {
      this.verifyProjectDataWrapperComponent.populateDataList(this.projectManagementStateService.allLotsToVerify);
    }
  }

  private setSelected() {
    this.projectManagementStateService.selectedLotsToVerify = [];
    for (let i: number = 0; i < this.projectManagementStateService.allLotsToVerify.length; i++) {
      const slepLot: SlepLot = this.projectManagementStateService.allLotsToVerify[i];
      if (slepLot.selected) {
        this.projectManagementStateService.selectedLotsToVerify.push(slepLot);
      }
    }
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.verifyProjectDataWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }
}
