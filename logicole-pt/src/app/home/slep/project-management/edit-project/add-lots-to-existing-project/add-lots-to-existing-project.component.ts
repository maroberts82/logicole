import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../../services/project-management-api.service';
import {SlepProject} from '../../../models/slep-project';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {ProjectManagementStateService} from '../../services/project-management-state.service';
import {UtilService} from '../../../../../services/util.service';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';

@Component({
  selector: 'app-add-lots-to-existing-project',
  templateUrl: './add-lots-to-existing-project.component.html'
})
export class AddLotsToExistingProjectComponent implements OnInit, OnDestroy {

  public isLoading: boolean = false;
  public isAllSelected: boolean;

  public slepProject: SlepProject = new SlepProject();

  @ViewChild('addLotsToProjectDataWrapperComponent')
  public addLotsToProjectDataWrapperComponent: LcDataWrapperComponent;
  public addLotsToProjectDataWrapperSettings: LcDataWrapperSettings = {
    id: 'addLotsToProjectDataWrapper',
    title: 'Add Lots to Project',
    titleIcon: 'fas fa-grip-horizontal',
    dataFields: [
      {name: 'nsn', label: 'NSN', filterable: true, sortable: true, exportable: true},
      {name: 'nomenclature', label: 'Nomenclature', filterable: true, sortable: true, exportable: true},
      {name: 'lotNum', label: 'Lot Number', filterable: true, sortable: true, exportable: true},
      {name: 'manufacturer', label: 'Manufacturer', filterable: true, sortable: true, exportable: true},
      {name: 'ndc', label: 'NDC', filterable: true, sortable: true, exportable: true},
      {name: 'status', label: 'Lot Status', filterable: true, sortable: true, exportable: true},
      {name: 'origExpDateFormatted', label: 'Original Expiration Date', filterable: true, sortable: true, exportable: true, dataType: 'date'},
      {name: 'expDateFormatted', label: 'Current Expiration Date', filterable: true, sortable: true, exportable: true, dataType: 'date'},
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
        {name: 'origExpDateFormatted', label: 'Original Expiration Date'},
        {name: 'expDateFormatted', label: 'Current Expiration Date'}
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
          fieldName: 'origExpDateFormatted'
        },
        {
          header: 'Current Expiration Date',
          fieldName: 'expDateFormatted'
        }
      ],
      fileName: 'slepAddLotsToExistingProject'
    },
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public projectManagementApiService: ProjectManagementApiService,
              private datePipe: DmlesDatePipe,
              private utilService: UtilService,
              public projectManagementStateService: ProjectManagementStateService) {
  }

  public ngOnInit(): void {
    this.loadAddableLots();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadAddableLots(): void {

    this.isLoading = true;

    this.projectManagementStateService.allLotsToAddToExistingProject = [];
    this.projectManagementStateService.displayedLotsToAddToExistingProject = [];
    this.projectManagementStateService.selectedLotsToAddToExistingProject = [];

    this.projectManagementApiService.getAddableLotNumbers()
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => {

        // only add items to the list that are not already on the project
        const lotsOnProject = this.projectManagementStateService.allLotsToEdit;
        this.projectManagementStateService.allLotsToAddToExistingProject = response.filter(function (newLot) {
          for (let i = 0; i < lotsOnProject.length; i++) {
            if (lotsOnProject[i].nsn === newLot.nsn && lotsOnProject[i].lotNum === newLot.lotNum) {
              return false;
            }
          }
          return true;
        });

        this.processResponse();
      });
  }

  public onSelectAllSwitchClick(): void {
    this.projectManagementStateService.allLotsToAddToExistingProject.forEach(slepLot => slepLot['selected'] = this.isAllSelected);
  }

  public addLotsToExistingProject(): void {
    this.setSelectedSlepLots();
    if (this.projectManagementStateService.selectedLotsToAddToExistingProject.length > 0) {
      for (let i: number = 0; i < this.projectManagementStateService.selectedLotsToAddToExistingProject.length; i++) {
        this.projectManagementStateService.selectedLotsToAddToExistingProject[i].isEditing = true;
        this.projectManagementStateService.selectedLotsToAddToExistingProject[i].isNew = true;
        this.projectManagementStateService.newLotsToAddToExistingProject.push(Object.assign({}, this.projectManagementStateService.selectedLotsToAddToExistingProject[i]));
      }
      this.projectManagementStateService.selectedLotsToAddToExistingProject = [];
      this.goToEditProject();
    } else {
      this.notificationService.errorMsg('At least one lot must be selected.');
    }
  }

  public goToEditProject(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_EDIT_PROJECT, null, true);
  }

  public goToProjectManagement(): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.SLEP_PROJECT_MANAGEMENT, null, true);
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allLotsToAddToExistingProject = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedLotsToAddToExistingProject = data.length ? data : [];
  }

  private processResponse() {
    if (this.addLotsToProjectDataWrapperComponent) {
      const lots = this.projectManagementStateService.allLotsToAddToExistingProject;
      if (!this.utilService.isNullOrUndefined(lots)) {
        for (let i = 0; i < lots.length; i++) {
          lots[i].expDateFormatted = this.datePipe.transform(lots[i].expDate);
          lots[i].origExpDateFormatted = this.datePipe.transform(lots[i].origExpDate);
        }
      }

      this.addLotsToProjectDataWrapperComponent.populateDataList(this.projectManagementStateService.allLotsToAddToExistingProject);
    }
  }

  private setSelectedSlepLots() {
    this.projectManagementStateService.selectedLotsToAddToExistingProject = [];
    for (let i: number = 0; i < this.projectManagementStateService.allLotsToAddToExistingProject.length; i++) {
      if (this.projectManagementStateService.allLotsToAddToExistingProject[i].selected) {
        this.projectManagementStateService.selectedLotsToAddToExistingProject.push(this.projectManagementStateService.allLotsToAddToExistingProject[i]);
      }
    }
  }
}
