import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../../services/project-management-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {ProjectManagementStateService} from '../../services/project-management-state.service';
import {Subject} from 'rxjs';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {SlepProject} from '../../../models/slep-project';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'app-add-lots-to-new-project',
  templateUrl: './add-lots-to-new-project.component.html'
})
export class AddLotsToNewProjectComponent implements OnInit, OnDestroy {

  public isLoading: boolean = false;
  public isAllSelected: boolean = false;

  @ViewChild('addProjectLotsDataWrapperComponent')
  public addProjectLotsDataWrapperComponent: LcDataWrapperComponent;
  public addProjectLotsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'addProjectLotsDataWrapper',
    title: 'Lots Assigned to Project',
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
      fileName: 'slepAddProjectLots'
    },
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private dmlesDatePipe: DmlesDatePipe,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public projectManagementApiService: ProjectManagementApiService,
              public projectManagementStateService: ProjectManagementStateService) {
  }

  public ngOnInit(): void {
    this.getAddableLotNumbers();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addLotsToNewProject(): void {
    this.setSelectedLots();
    const selectedData = this.projectManagementStateService.selectedNewLotsToAdd;
    if (selectedData.length > 0) {
      this.projectManagementStateService.allNewLots = selectedData.concat(this.projectManagementStateService.allNewLots);
      this.projectManagementStateService.displayedNewLots = selectedData.concat(this.projectManagementStateService.displayedNewLots);
      this.projectManagementStateService.newLotsRepopulateNeeded = true;
      this.notificationService.successMsg('The selected lot(s) have been added to your project.');
      this.goToAddProject();
    } else {
      this.notificationService.errorMsg('No lot(s) selected.');
    }
  }

  public onSelectAllSwitchClick(): void {
    this.projectManagementStateService.allNewLotsToAdd.forEach(slepLot => slepLot['selected'] = this.isAllSelected);
  }

  public trackById(index: number, record: any): string {
    return record.id;
  }

  public goToAddProject(): void {
    this.navigationService.navigateToState(RouteConstants.SLEP_ADD_PROJECT);
  }

  public goToProjectManagement(): void {
    this.navigationService.navigateToState(RouteConstants.SLEP_PROJECT_MANAGEMENT);
  }

  public getAddableLotNumbers(): void {

    this.isLoading = true;

    this.projectManagementApiService.getAddableLotNumbers()
      .pipe(
        finalize(() => { this.isLoading = false; }),
        takeUntil(this.destroy$))
      .subscribe(response => {

        // only add items to the list that are not already on the project
        const lotsOnProject = this.projectManagementStateService.allNewLots;
        this.projectManagementStateService.allNewLotsToAdd = response.filter(function (newLot) {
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

  private processResponse() {
    if (this.addProjectLotsDataWrapperComponent) {
      for (let i = 0; i < this.projectManagementStateService.allNewLotsToAdd.length; i++) {
        if (!this.utilService.isNullOrEmpty(this.projectManagementStateService.allNewLotsToAdd[i].origExpDate)) {
          this.projectManagementStateService.allNewLotsToAdd[i].origExpDate = this.dmlesDatePipe.transform(this.projectManagementStateService.allNewLotsToAdd[i].origExpDate);
        }
        if (!this.utilService.isNullOrEmpty(this.projectManagementStateService.allNewLotsToAdd[i].expDate)) {
          this.projectManagementStateService.allNewLotsToAdd[i].expDate = this.dmlesDatePipe.transform(this.projectManagementStateService.allNewLotsToAdd[i].expDate);
        }
      }
      this.addProjectLotsDataWrapperComponent.populateDataList(this.projectManagementStateService.allNewLotsToAdd);
    }
  }

  public allDataUpdated(data: any): void {
    this.projectManagementStateService.allNewLotsToAdd = data.length ? data : [];
  }

  public dataDisplayUpdated(data: any): void {
    this.projectManagementStateService.displayedNewLotsToAdd = data.length ? data : [];
  }

  private setSelectedLots() {
    this.projectManagementStateService.selectedNewLotsToAdd = [];
    for (let i: number = 0; i < this.projectManagementStateService.allNewLotsToAdd.length; i++) {
      if (this.projectManagementStateService.allNewLotsToAdd[i].selected) {
        this.projectManagementStateService.selectedNewLotsToAdd.push(this.projectManagementStateService.allNewLotsToAdd[i]);
      }
    }
  }
}
