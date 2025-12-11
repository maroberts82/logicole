import {Component, ViewChild} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SearchInput} from '../../../../../models/search-input.model';
import {NotificationService} from '@lc-services/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {TechnicianApiService} from '../../services/technician-api.service';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Technician} from '@lc-maintenance-technician-models';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {UtilService} from '../../../../../services/util.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SearchCriterion} from '../../../../../models/search-criterion.model';
import {TeamPreSearchComponent} from '../../component/team-pre-search/team-pre-search.component';

@Component({
  selector: 'lc-technicians',
  templateUrl: './technicians.component.html'
})
export class TechniciansComponent {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public MAINTENANCE_TECHNICIAN_CREATE: string = ElementConstants.MAINTENANCE_TECHNICIAN_CREATE;

  public searchInput: SearchInput = new SearchInput();
  public searchButtonClicked: boolean;
  public isSearchLoading: boolean;
  public maxRecordInfoMessage: string = '';
  public displayTechnicians: Technician[];

  @ViewChild('technicianDataWrapper')
  public technicianDataWrapper: LcDataWrapperComponent;
  public technicianDataWrapperSettings: LcDataWrapperSettings = {
    id: 'technicianDataWrapper',
    title: 'Technicians',
    showRefresh: true,
    sortSettings: {
      defaultSortField: 'fullName',
      sortDirection: ''
    },
    dataFields: [
      {name: 'fullName', label: 'Name', filterable: true, sortable: true, clickCallback: (technician: Technician) => this.viewTechnician(technician.id)},
      {name: 'rankGrade', label: 'Rank/Grade', filterable: true, sortable: true},
      {name: 'title', label: 'Title', filterable: true, sortable: true},
      {name: 'jobClassRef.code', label: 'Job Class', filterable: true, sortable: true},
      {name: 'employeeType', label: 'Employee Type', filterable: true, sortable: true},
      {name: 'dateAssignedDisplay', label: 'Date Assigned', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 25
    }
  };

  @ViewChild(TeamPreSearchComponent)
  public teamPreSearchComponent: TeamPreSearchComponent;

  constructor(private datePipe: DmlesDatePipe,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public sidePanelService: SidePanelService,
              private technicianApiService: TechnicianApiService,
              private utilService: UtilService) {
  }

  public onNewTechnician(): void {
    this.navigationService.navigateToState(RouteConstants.MAINTENANCE_TECHNICIAN_NEW);
  }

  public onSearch(): void {
    if ((!this.searchInput.searchText || this.searchInput.searchText.length < 3) && !this.teamPreSearchComponent.isFilterRequired()) {
      this.notificationService.warningMsg('Enter at least 3 characters in the search text box or select a Team in the Search Options');
      return;
    }
    this.executeTechnicianSearch();
  }

  private executeTechnicianSearch(): void {
    this.searchButtonClicked = true;
    this.isSearchLoading = true;
    this.searchInput.searchCriteria = this.buildSearchCriteria();
    this.technicianApiService.getTechnicianSearchResults(this.searchInput).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSearchLoading = false)
    ).subscribe(response => {
      this.technicianDataWrapper.populateDataList(this.mapExtraFields(response.results));
      this.evaluateRecordLimits(response.total, response.limit);
    });
  }

  private buildSearchCriteria(): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];

    if (this.teamPreSearchComponent.isFilterRequired()) {
      searchCriteria.push(this.teamPreSearchComponent.buildFilter());
    }

    return searchCriteria;
  }

  private mapExtraFields(technicians: Technician[]): Technician[] {
    return technicians.map(technician => {
      return {
        ...technician,
        dateAssignedDisplay: this.utilService.isNullOrEmpty(technician.technicianNodes[0].arrivalDate) ? '' : this.datePipe.transform(technician.technicianNodes[0].arrivalDate)
      };
    });
  }

  private evaluateRecordLimits(total: number, limit: number): void {
    if (total && limit && total > limit) {
      this.maxRecordInfoMessage = `${total} items found. Only ${limit} items have been returned. Please refine your search.`;
      this.notificationService.infoMsg(this.maxRecordInfoMessage);
    } else {
      this.maxRecordInfoMessage = '';
    }
  }

  public viewTechnician(id: string): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MAINTENANCE_TECHNICIAN_DETAILS, {id});
  }

  public onClearSearchInput(): void {
    this.searchButtonClicked = false;
    this.searchInput = new SearchInput();
    this.teamPreSearchComponent.reset();
    this.technicianDataWrapper.populateDataList([]);
  }
}
