import {Component, OnInit, ViewChild} from '@angular/core';
import {EhrSiteCustomer} from '../models/ehr-site-customer';
import {DmlssHost} from '../../dmlss-host/models/dmlss-host.model';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlssHostApiService} from '../../dmlss-host/services/dmlss-host-api.service';
import {UtilService} from '../../../../services/util.service';
import {EhrExternalApiService} from '../services/ehr-external-api.service';
import {EhrInternalApiService} from '../services/ehr-internal-api.service';
import {DmlesDateTimePipe} from '../../../../pipes/dmles-date-time.pipe';

@Component({
  selector: 'lc-ehr-site-customer-management',
  templateUrl: './ehr-site-customer-management.component.html',
  styleUrls: []
})
export class EhrSiteCustomerManagementComponent implements OnInit {

  public ehrSiteCustomers: Array<EhrSiteCustomer> = [];
  public dmlssHosts: Array<DmlssHost> = [];

  public loadingEhrSiteCustomers: boolean = false;

  @ViewChild('ehrSiteCustomerWrapper', { static: true })
  public ehrSiteCustomerWrapperComponent: LcDataWrapperComponent;
  public ehrSiteCustomerWrapperSettings: LcDataWrapperSettings = {
    id: 'ehrSiteCustomerWrapper',
    title: 'Manage Sites and Customers',
    titleIcon: 'fas fa-users',
    filterSettings: {
      fields: [
        'siteName',
        'siteOrgId',
        'dmlssHost',
        'dmlssIp',
        'customerName',
        'customerOrgId',
        'sendItemCatalogEnabledFlag',
        'ehrLastItemSyncDateFormatted',
        'sendEquipmentCatalogFlag',
        'ehrLastEquipmentSyncDateFormatted',
        'lastDmlssSyncDateFormatted'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'siteName', label: 'Site Name'},
        {name: 'siteOrgId', label: 'Site Org ID'},
        {name: 'dmlssHost', label: 'DMLSS Host'},
        {name: 'dmlssIp', label: 'DMLSS IP'},
        {name: 'customerName', label: 'Customer Name'},
        {name: 'customerOrgId', label: 'Customer Org ID'},
        {name: 'sendItemCatalogEnabledFlag', label: 'Send Item Catalog?'},
        {name: 'ehrLastItemSyncDateFormatted', label: 'Last Item Sync'},
        {name: 'sendEquipmentCatalogEnabledFlag', label: 'Send Equipment Catalog?'},
        {name: 'ehrLastEquipmentSyncDateFormatted', label: 'Last Equipment Sync'},
        {name: 'lastDmlssSyncDateFormatted', label: 'Customer Sync Date'},
      ],
      sortDirection: '',
      defaultSortField: 'siteName'
    },
    exportSettings: {
      columns: [
        {fieldName: 'siteName', header: 'Site Name'},
        {fieldName: 'siteOrgId', header: 'Site Org ID'},
        {fieldName: 'dmlssHost', header: 'DMLSS Host'},
        {fieldName: 'dmlssIp', header: 'DMLSS IP'},
        {fieldName: 'customerName', header: 'Customer Name'},
        {fieldName: 'customerOrgId', header: 'Customer Org ID'},
        {fieldName: 'sendItemCatalogEnabled', header: 'Send Item Catalog?'},
        {fieldName: 'ehrLastItemSyncDateFormatted', header: 'Last Item Sync'},
        {fieldName: 'sendEquipmentCatalogEnabled', header: 'Send Equipment Catalog?'},
        {fieldName: 'ehrLastEquipmentSyncDateFormatted', header: 'Last Equipment Sync'},
        {fieldName: 'lastDmlssSyncDateFormatted', header: 'Customer Sync Date'},
      ],
      generateHeaders: true,
      fileName: 'ehrSiteCustomer',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  constructor(private logger: LoggerService, private utilService: UtilService,
              private dateTimePipe: DmlesDateTimePipe,
              public loginService: LoginService,
              private dmlssHostApiService: DmlssHostApiService,
              public notificationService: NotificationService,
              private ehrExternalApiService: EhrExternalApiService,
              private ehrInternalApiService: EhrInternalApiService) {
  }

  public ngOnInit() {
    this.loadEhrSiteCustomers();
  }

  public loadEhrSiteCustomers(): void {
    this.loadingEhrSiteCustomers = true;
    this.dmlssHostApiService.getAllDmlssHosts().subscribe((hosts) => {
      this.dmlssHosts = hosts;
      this.ehrInternalApiService.getCustomerOrgs().subscribe((customers) => {
        this.ehrSiteCustomers = [];
        for (const customer of customers) {
          this.loadCustomerDisplay(customer);
          this.ehrSiteCustomers.push(customer);
        }
        this.ehrSiteCustomerWrapperComponent.populateDataList(this.ehrSiteCustomers);
        this.loadingEhrSiteCustomers = false;
      });
    });
  }

  public siteCustomerDisplayUpdated(data: any): void {
    this.ehrSiteCustomers = data.length ? data : [];
  }

  public trackActiveData(index: number, data: EhrSiteCustomer) {
    return data.id;
  }

  public itemEnabledChanged(data: EhrSiteCustomer): void {
    data.sendItemCatalogEnabledFlag = (data.sendItemCatalogEnabled) ? 'N' : 'Y';
    this.ehrInternalApiService.saveCustomerOrg(data).subscribe((customer) => {
      this.loadCustomerDisplay(customer);
      data = customer;
    });
  }

  public equipmentEnabledChanged(data: EhrSiteCustomer): void {
    data.sendEquipmentCatalogEnabledFlag = (data.sendEquipmentCatalogEnabled) ? 'N' : 'Y';
    this.ehrInternalApiService.saveCustomerOrg(data).subscribe((customer) => {
      this.loadCustomerDisplay(customer);
      data = customer;
    });
  }

  public resetItemCatalogSyncDate(position: number) {
    const customer: EhrSiteCustomer = this.ehrSiteCustomers[position];
    this.ehrInternalApiService.resetItemCatalogSyncDate(customer.id).subscribe( (response) => {
      this.loadCustomerDisplay(response);
      this.ehrSiteCustomers[position] = response;
    });
  }

  public resetEquipmenbtCatalogSyncDate(position: number) {
    const customer: EhrSiteCustomer = this.ehrSiteCustomers[position];
    this.ehrInternalApiService.resetEquipmentCatalogSyncDate(customer.id).subscribe( (response) => {
      this.loadCustomerDisplay(response);
      this.ehrSiteCustomers[position] = response;
    });
  }

  private loadCustomerDisplay(customer: EhrSiteCustomer): void {
    const dmlssHost: DmlssHost = this.dmlssHosts.find(host => host.dodaac === customer.siteOrgId);

    if (dmlssHost) {
      customer.dmlssHost = dmlssHost.hostname;
      customer.dmlssIp = dmlssHost.ip;
    }

    if (!this.utilService.isNullOrEmpty(customer.sendItemCatalogEnabledFlag)) {
      customer.sendItemCatalogEnabled = (customer.sendItemCatalogEnabledFlag) === 'Y' ? true : false;
    }

    if (!this.utilService.isNullOrEmpty(customer.sendEquipmentCatalogEnabledFlag)) {
      customer.sendEquipmentCatalogEnabled = (customer.sendEquipmentCatalogEnabledFlag) === 'Y' ? true : false;
    }

    customer.lastDmlssSyncDateFormatted = this.dateTimePipe.transform(customer.lastDmlssSyncDate);
    customer.ehrLastEquipmentSyncDateFormatted = this.dateTimePipe.transform(customer.ehrLastEquipmentSyncDate);
    customer.ehrLastItemSyncDateFormatted = this.dateTimePipe.transform(customer.ehrLastItemSyncDate);
  }
}
