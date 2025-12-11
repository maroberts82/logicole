import {Component, ElementRef, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {BusinessContactsService} from './services/business-contacts.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {BusinessContactSearch} from './models/business-contact-search.model';
import {UtilService} from '../../../services/util.service';
import {LoggerService} from '@lc-logger-service';
import {BusinessContactsApiService} from './services/business-contacts-api-service';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {ElementUtilitiesConstants} from '../constants/element-utilities.constants';

class SelectionWrapper {
  public text?: string;
}

@Component({
  selector: 'lc-business-contacts',
  templateUrl: './business-contacts.component.html'
})
export class BusinessContactsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingData: boolean = false;
  public businessContactsList: Array<BusinessContactSearch> = [];

  public newElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_CREATE;

  @ViewChild('businessContactsDataWrapper', {static: true})
  public businessContactsDataWrapper: LcDataWrapperComponent;
  public businessContactsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'businessContactsDataWrapper',
    title: 'Business Contacts',
    titleIcon: 'fas fa-hard-hat',
    dataFields: [
      {label: 'Business Name', name: 'name', sortable: true, filterable: true, exportable: false},
      {label: 'Type', name: 'allTypes', sortable: true, filterable: true, exportable: false},
      {label: 'Contact', name: 'allContactNames', sortable: true, filterable: true, exportable: false},
      {label: 'Division', name: 'allContactDivisionsUpperCase', sortable: true, filterable: true, exportable: false},
      {label: 'Phone', name: 'allContactPhoneNumbers', sortable: true, filterable: true, exportable: false},
      {label: 'Address', name: 'address', sortable: true, filterable: true, exportable: false},
      {label: 'Managed By', name: 'managedBy', sortable: true, filterable: true, exportable: false}
    ],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  @ViewChild('businessContactsTable', {static: true})
  public businessContactsTable: ElementRef<HTMLTableElement>;

  public loadingContactTypes: boolean = false;
  public contactTypesOptions: SelectionWrapper[] = [];
  public businessContactsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';

  public searchText: string = '';
  public selectedStatus: string = this.ACTIVE;

  constructor(private navigationService: StateNavigationService,
              private logger: LoggerService,
              public businessContactsService: BusinessContactsService,
              public businessContactsApiService: BusinessContactsApiService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadContactTypes();
    this.subscribeToBusinessContactsAfterUpdate();
    this.businessContactsService.newBusinessContact = false;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToBusinessContactsAfterUpdate() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.businessContactsService.refreshBusinessContactList$,
      this.refreshSummaryTableAndRestoreCompleteState.bind(this));
  }

  public refreshSummaryTableAndRestoreCompleteState(): void {
    if (this.searchText) {
      this.executeSearch();
    }
  }

  public executeSearch(): void {

    this.businessContactsService.loadBusinessContactsList = true;

    const searchInput = new SearchInput();

    searchInput.searchText = this.searchText;
    searchInput.searchCriteria = this.buildSearchCriteria(this.selectedStatus);

    this.businessContactsService.getAllBusinessContactsSearch(searchInput)
      .pipe(
        finalize(() => this.businessContactsService.loadBusinessContactsList = false),
        takeUntil(this.destroy$),
      )
      .subscribe((businessContactsSearch) => {
        this.businessContactsList = businessContactsSearch.map(search => new BusinessContactSearch(search));
        this.flattenTypes();
        this.businessContactsDataWrapper.populateDataList(this.businessContactsList);
      });
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'newBusinessContact') {
      this.createNewBusinessContact();
    }
  }

  public setStatusFilter(status: string) {
    this.selectedStatus = status;
    this.businessContactsList = [];
    this.executeSearch();
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.businessContactsList = allData || [];
  }

  public createNewBusinessContact() {
    this.businessContactsService.createNewBusinessContact();
  }

  public allDataUpdated(data: any[]): void {

  }

  public refreshButtonClicked(): void {
    this.executeSearch();
  }

  public selectBusinessContactSummary(id: string): void {
    this.businessContactsService.newBusinessContact = false;
    this.businessContactsService.getBusinessContactById(id);
  }

  private flattenTypes(): void {
    for (const contact of this.businessContactsList) {
      let i: number = 0;
      contact.allTypes = '';
      for (const type of contact.types) {
        i++;
        contact.allTypes += type + (i < contact.types.length ? ', ' : '');
      }
    }
  }

  private loadContactTypes() {
    this.loadingContactTypes = true;
    const contactTypesSubscription = this.businessContactsApiService.getBusinessContactTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((contactTypes: string[]) => {
        contactTypes.sort();
        this.contactTypesOptions = contactTypes.map(val => ({text: val}));
      });
    contactTypesSubscription.add(() => this.loadingContactTypes = false);
  }

  public buildSearchCriteria(selectedStatus: string): SearchCriterion[] {
    const searchCriteria: SearchCriterion[] = [];
    if (selectedStatus === this.ACTIVE || selectedStatus === this.INACTIVE) {
      const criteria: SearchCriterion = new SearchCriterion();
      criteria.propName = 'isActive';
      criteria.method = 'in';
      const propertyValues: boolean[] = [];
      propertyValues.push(selectedStatus === this.ACTIVE);
      criteria.propValues = propertyValues;
      searchCriteria.push(criteria);
    }
    return searchCriteria;
  }

  public setSearchTextValue(value?: string) {
    this.searchText = value || '';
  }
}
