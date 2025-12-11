import {AfterContentChecked, Component, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {DatePipe} from '@angular/common';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepProject} from '../../models/slep-project';
import {SlepApiService} from '../../services/slep-api.service';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {SlepLot} from '../../models/slep-lot';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';

@Component({
  selector: 'app-add-project',
  templateUrl: './add-project.component.html'
})
export class AddProjectComponent implements OnInit, AfterContentChecked {
  @ViewChild('addProjectForm', {static: true}) public addProjectForm: NgForm;

  public submitting: boolean = false;
  public selectedProjectStartDate: any = new Date();
  public slepProject: SlepProject = new SlepProject();
  public isLoading: boolean = false;


  @ViewChild('addProjectDataWrapperComponent')
  public addProjectDataWrapperComponent: LcDataWrapperComponent;
  public addProjectDataWrapperSettings: LcDataWrapperSettings = {
    id: 'addProjectDataWrapper',
    title: 'Lots Assigned to Project',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: true},
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'origExpDate', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: true},
      {name: 'expDate', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: true}
    ],
    showRefresh: false,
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
        {name: 'origExpDate', label: 'Original Expiration Date'},
        {name: 'expDate', label: 'Current Expiration Date'}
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
          header: 'Original Expiration Date',
          fieldName: 'origExpDate'
        },
        {
          header: 'Current Expiration Date',
          fieldName: 'expDate'
        }
      ],
      fileName: 'slepAddProject'
    },
  };

  private addLotstoProjectButton: LcHeaderButton = {
    actionId: 'assignLotsButton',
    text: 'Add Lots to New Project',
    icon: 'fa-plus',
    tooltipSettings: {
      text: 'Select lots to assign to the project.',
      placement: 'right',
      ariaLabel: 'Select lots to assign to the project.'
    }
  };

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public projectManagementApiService: ProjectManagementApiService,
              public projectManagementStateService: ProjectManagementStateService,
              public slepApiService: SlepApiService,
              public datepipe: DatePipe,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.setProjectStartDateAsString('isInit');
    this.addProjectDataWrapperSettings.headerButtons.push(this.addLotstoProjectButton);
  }

  public ngAfterContentChecked(): void {
    if (this.projectManagementStateService.newLotsRepopulateNeeded) {
      this.addProjectDataWrapperComponent.populateDataList(this.projectManagementStateService.allNewLots);
      this.projectManagementStateService.newLotsRepopulateNeeded = false;
    }
  }

  public setProjectStartDateAsString(isInit?: string): void {
    if (!isInit) {
      this.selectedProjectStartDate = this.addProjectForm.controls.startDate.value;
    }
    const date = this.selectedProjectStartDate;
    if (date && date.toString() !== 'Invalid Date') {
      this.slepProject.startDate = this.datepipe.transform(this.selectedProjectStartDate, 'MM/dd/yyyy');
    } else {
      this.slepProject.startDate = '';
    }
  }

  public submit(): void {
    this.submitting = true;

    if (this.isProjectFormValid()) {
      const data = this.projectManagementApiService.unflattenProjectDetailsData(this.slepProject, this.projectManagementStateService.allNewLots);

      this.projectManagementApiService.addProject(data).subscribe(
        () => {
          this.notificationService.successMsg('New project has been submitted.');
          this.submitting = false;
          this.goToProjectManagement();
        },
        () => {
          this.submitting = false;
        }
      );
    } else {
      this.submitting = false;
    }
  }

  public goToAddLotsToProject(): void {
    this.navigationService.navigateToState(RouteConstants.SLEP_ADD_LOTS_TO_NEW_PROJECT);
  }

  public goToProjectManagement(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_PROJECT_MANAGEMENT, null, true);
  }

  private isProjectFormValid(): boolean {
    let isValid: boolean = false;
    const errorMessage = this.utilService.getFormValidationError(this.addProjectForm);
    this.slepProject.assignedLots = this.projectManagementStateService.allNewLots;

    if (errorMessage != null) {
      this.notificationService.errorMsgWithHtml(errorMessage);
    } else if (this.slepProject.assignedLots.length < 1) {
      this.notificationService.warningMsg('Project must have at least 1 lot assigned.');
    } else if (this.slepProject.assignedLots.length > 250) {
      this.notificationService.warningMsg('Project cannot have more than 250 lots. Please remove the extra lots and try again.');
    } else {
      isValid = true;
    }

    return isValid;
  }

  public removeLot(deletedLot: SlepLot): void {
    const allIndex = this.projectManagementStateService.allNewLots.findIndex(lot => lot.lotNum === deletedLot.lotNum);
    this.projectManagementStateService.allNewLots.splice(allIndex, 1);
    const displayIndex = this.projectManagementStateService.displayedNewLots.findIndex(lot => lot.lotNum === deletedLot.lotNum);
    this.projectManagementStateService.displayedNewLots.splice(displayIndex, 1);
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allNewLots = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedNewLots = data.length ? data : [];
  }
}
