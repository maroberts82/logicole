import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementCustodianConstants} from '../constants/element-custodian.constants';
import {RouteCustodianConstants} from '../constants/route-custodian.constants';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {UtilService} from '../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {CustodianService} from '../services/custodian.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {CustomerCustodian} from '../models/customer-custodian.model';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'custodian-management',
  templateUrl: './custodian-management.component.html',
  styles: []
})
export class CustodianManagementComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public createElement: string = ElementCustodianConstants.ASSET_CUSTODIAN_CREATE;

  public loadingData: boolean = false;

  public allCustomerCustodianList: Array<CustomerCustodian> = [];
  public filteredCustomerCustodianList: Array<CustomerCustodian> = [];
  public displayCustomerCustodianList: Array<CustomerCustodian> = [];

  public ALL_CUSTOMERS: string = 'ALL_CUSTOMERS';
  public CUSTOMERS_WITH_CUSTODIANS: string = 'CUSTOMERS_WITH_CUSTODIANS';
  public scopeFilter: string = this.ALL_CUSTOMERS;

  public isCustodianSearched: boolean = false;
  public canCreateCustodian: boolean = false;

  @ViewChild('custodiansDataWrapper', {static: true}) public custodiansDataWrapper: LcDataWrapperComponent;

  public custodiansDataWrapperSettings: LcDataWrapperSettings = {
    id: 'custodiansDataWrapper',
    title: 'Custodians',
    titleIcon: 'fas fa-hard-hat',
    dataFields: [
      {label: 'Organization', name: 'custodian.managedByNodeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Customer ID', name: 'customerRef.organizationIdentifier', sortable: true, filterable: true, exportable: true},
      {label: 'Customer Name', name: 'customerRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Custodian Name', name: 'custodian.profileRef.fullName', sortable: true, filterable: true, exportable: true},
      {label: 'Custodian Phone', name: 'custodian.phoneNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Custodian Email', name: 'custodian.email', sortable: true, filterable: true, exportable: true},
      {label: 'Last Inventory Date', name: 'custodian.lastInventoryDate', sortable: true, filterable: true, exportable: true},
      {label: 'Next Inventory Date', name: 'custodian.nextInventoryDate', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        { header: 'Organization', fieldName: 'custodian.managedByNodeRef.name' },
        { header: 'Customer ID', fieldName: 'customerRef.organizationIdentifier' },
        { header: 'Customer Name', fieldName: 'customerRef.name' },
        { header: 'Custodian Name', fieldName: 'custodian.profileRef.fullName' },
        { header: 'Custodian Phone', fieldName: 'custodian.phoneNumber' },
        { header: 'Custodian Email', fieldName: 'custodian.email' },
        { header: 'Last Inventory Date', fieldName: 'custodian.lastInventoryDateFormatForCsv'},
        { header: 'Next Inventory Date', fieldName: 'custodian.nextInventoryDateFormatForCsv'}
      ],
      generateHeaders: true,
      fileName: 'custodians',
      exportAsExcelCsv: true,
    },
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public custodiansPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(public custodianService: CustodianService,
              private navigationService: StateNavigationService,
              public utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.subscribeToCustodianUpdate();
    this.populateCustodians();
    this.checkPermissions();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public subscribeToCustodianUpdate() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.custodianService.refreshCustodianList$,
      this.populateCustodians.bind(this));
  }

  private checkPermissions(): void {
    this.canCreateCustodian = this.permissionService.checkElements(this.createElement);
    this.custodianService.checkCustodianEditPermission();
  }

  public populateCustodians(): void {
    this.isCustodianSearched = true;
    this.loadingData = true;
    this.custodianService.getCustomerCustodiansBySite().pipe(
      map((results: Array<CustomerCustodian>) => this.orderByCustomerOrganizationIdentifier(results)),
      takeUntil(this.destroy$),
      finalize(() => this.loadingData = false)
    ).subscribe((results: Array<CustomerCustodian>) => {
      this.processCustodianSearchResults(results);
    });
  }

  public dataDisplayUpdated(allData: Array<CustomerCustodian>): void {
    this.displayCustomerCustodianList = allData || [];
  }

  public refreshButtonClicked(): void {
    this.populateCustodians();
  }

  public selectCustodian(id: string): void {
    const params = { id };
    this.navigationService.navigateToStateWithDataParameters(RouteCustodianConstants.CUSTODIAN_DETAILS, params);
  }

  public goToNewCustodianView() {
    this.navigationService.navigateTo(RouteCustodianConstants.CUSTODIAN_NEW);
  }

  public orderByCustomerOrganizationIdentifier(results: Array<CustomerCustodian>): Array<CustomerCustodian> {
    return results.slice(0).sort((a: CustomerCustodian, b: CustomerCustodian) => {
      return (a.custodian?.customerRef?.organizationIdentifier > b.custodian?.customerRef?.organizationIdentifier) ? 1 : -1;
    });
  }

  public setScopeFilter(filter: string) {
    this.scopeFilter = filter;
    if (this.scopeFilter === this.CUSTOMERS_WITH_CUSTODIANS) {
      this.displayCustomerCustodianList = this.filteredCustomerCustodianList;
      this.custodiansDataWrapper.populateDataList(this.filteredCustomerCustodianList);
    } else {
      this.displayCustomerCustodianList = this.allCustomerCustodianList;
      this.custodiansDataWrapper.populateDataList(this.allCustomerCustodianList);
    }
  }

  private processCustodianSearchResults(results: any): void {
    this.allCustomerCustodianList = new Array<CustomerCustodian>();
    const custodianSearchResults = results;
    for (let i = 0; i < custodianSearchResults.length; i++) {
      let custodianSearch: CustomerCustodian = new CustomerCustodian();
      custodianSearch = custodianSearchResults[i];

      custodianSearch.custodian.lastInventoryDateFormatForCsv = !this.utilService.isNullOrEmpty(custodianSearch.custodian.lastInventoryDate)
        ? new Date(custodianSearch.custodian.lastInventoryDate).toString() : null;
      custodianSearch.custodian.nextInventoryDateFormatForCsv = !this.utilService.isNullOrEmpty(custodianSearch.custodian.nextInventoryDate)
        ? new Date(custodianSearch.custodian.nextInventoryDate).toString() : null;

      this.allCustomerCustodianList.push(custodianSearch);
    }

    this.filteredCustomerCustodianList = this.allCustomerCustodianList.filter(record => record.custodian.id);
    this.setScopeFilter(this.scopeFilter);

    if (this.custodiansDataWrapper) {
      this.custodiansDataWrapper.populateDataList(this.allCustomerCustodianList);
    }
  }
}
