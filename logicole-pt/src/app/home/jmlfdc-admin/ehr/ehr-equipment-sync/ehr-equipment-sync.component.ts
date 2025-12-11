import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {UtilService} from '../../../../services/util.service';
import {LoginService, NotificationService} from '../../../../services/core/index';
import {EhrInternalApiService} from '../services/ehr-internal-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {EhrEquipmentRecord} from '../../../equipment/equipment-records/models/ehr-equipment-record.model';
import {EhrSearchCriteria} from '../models/ehr-search-criteria.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {LcSiteCustomerComponent} from '../components/lc-site-customer/lc-site-customer.component';

@Component({
  selector: 'ehr-equipment-sync',
  templateUrl: './ehr-equipment-sync.component.html',
  styles: []
})
export class EhrEquipmentSyncComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public ehrSearch: EhrSearchCriteria;

  @ViewChild('ehrEquipmentSearchForm')
  public ehrEquipmentSearchForm: NgForm;
  @ViewChild('siteCustomerComponent', {static: true})
  private siteCustomerComponent: LcSiteCustomerComponent;

  @ViewChild('ehrEqipmentSyncWrapperView', {static: true})
  private dataWrapper: LcDataWrapperComponent;
  public ehrEquipmentSyncWrapperSettings: LcDataWrapperSettings = {
    id: 'ehrEqipmentSyncWrapper',
    title: 'Manage Equipment Sync Items',
    titleIcon: 'fas',
    filterSettings: {
      fields: [
        'ehrEnabledString',
        'itemId',
        'enterpriseProductIdentifier',
        'manufacturer',
        'nameplateModel',
        'commonModel',
        'meMfgSerialId',
        'meGuid',
        'meEcnId',
        'longItemDescription',
        'deleteInd'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'ehrEnabledString', label: 'EHR Catalog Item'},
        {name: 'itemId', label: 'Item Identifier'},
        {name: 'enterpriseProductIdentifier', label: 'Enterprise Product Identifier'},
        {name: 'manufacturer', label: 'Manufacturer'},
        {name: 'nameplateModel', label: 'Manufacturer Part Number'},
        {name: 'commonModel', label: 'Model Number'},
        {name: 'meMfgSerialId', label: 'Serial Number'},
        {name: 'meGuid', label: 'Control Number'},
        {name: 'meEcnId', label: 'Equipment Control Number'},
        {name: 'longItemDescription', label: 'Long Item Description'},
        {name: 'deleteInd', label: 'Delete Indicator'}
      ],
      sortDirection: '',
      defaultSortField: 'itemId'
    },
    exportSettings: {
      columns: [
        {fieldName: 'ehrEnabledString', header: 'EHR Catalog Item'},
        {fieldName: 'itemId', header: 'Item Identifier'},
        {fieldName: 'enterpriseProductIdentifier', header: 'Enterprise Product Identifier'},
        {fieldName: 'manufacturer', header: 'Manufacturer'},
        {fieldName: 'nameplateModel', header: 'Manufacturer Part Number'},
        {fieldName: 'commonModel', header: 'Model Number'},
        {fieldName: 'meMfgSerialId', header: 'Serial Number'},
        {fieldName: 'meGuid', header: 'Control Number'},
        {fieldName: 'meEcnId', header: 'Equipment Control Number'},
        {fieldName: 'longItemDescription', header: 'Long Item Description'},
        {fieldName: 'deleteInd', header: 'Delete Indicator'}
      ],
      generateHeaders: true,
      fileName: 'ehrEquipmentSyncItems',
      exportAsExcelCsv: true,
    },
    paginationSettings: {
      itemsPerPage: 20
    },
    showRefresh: true
  };

  constructor(private logger: LoggerService, private utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private ehrInternalApiService: EhrInternalApiService) {
  }

  public site: string;
  public customer: string;
  public loadingEhrEquipmentItems: boolean = false;
  public equipmentItems: Array<EhrEquipmentRecord> = [];
  public collapsedDetailsFlag: Array<boolean> = [];

  public ngOnInit() {
    this.ehrSearch = new EhrSearchCriteria();
    this.ehrSearch.isEhrEnabled = true;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public equipmentRecordUpdated(data: any): void {
    this.equipmentItems = data.length ? data : [];
  }

  public setSite(site: string) {
    this.ehrSearch.siteOrgId = site;
  }

  public setCustomer(customer: string) {
    this.ehrSearch.customerOrgId = customer;
  }

  public toggleCollapse(i) {
    this.collapsedDetailsFlag[i] = !this.collapsedDetailsFlag[i];
  }

  // This is for the expanding and collapsing icons
  public setCollapsedFlags(param: boolean) {
    this.collapsedDetailsFlag = [];
    for (let i = 0; i < this.equipmentItems.length; i++) {
      this.collapsedDetailsFlag.push(param);
    }
  }

  public loadEhrEquipmentItems(): void {
    if (this.isValid()) {
      this.loadingEhrEquipmentItems = true;

      this.ehrInternalApiService.getEhrEquipmentRecords(this.ehrSearch)
        .pipe(takeUntil(this.destroy$))
        .subscribe((items) => {
          this.equipmentItems = [];
          for (const item of items) {
            this.getDisplayProperties(item);
            this.equipmentItems.push(item);
          }
          this.dataWrapper.populateDataList(this.equipmentItems);
          this.setCollapsedFlags(true);
          this.loadingEhrEquipmentItems = false;
        }, () => {
          this.loadingEhrEquipmentItems = false;
        });
    }
  }

  public isValid(): boolean {
    let isValid: boolean = true;

    if (this.siteCustomerComponent.siteSelect.invalid) {
      isValid = false;
      this.notificationService.errorMsg('Site is a required field');
    } else if (this.siteCustomerComponent.customerSelect.invalid) {
      isValid = false;
      this.notificationService.errorMsg('Customer is a required field');
    } else if (this.ehrEquipmentSearchForm.invalid) {
      isValid = false;
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.ehrEquipmentSearchForm));
    }
    return isValid;
  }

  public trackActiveData(index: number, data: EhrEquipmentRecord) {
    return data.id;
  }

  public equipmentEnabledChanged(data: EhrEquipmentRecord, i: number): void {
    this.ehrInternalApiService.setEquipmentEhrEnabled(data.id, data.isEhrEnabled)
      .pipe(takeUntil(this.destroy$))
      .subscribe((item) => {
        data.isEhrEnabled = item.isEhrEnabled;
        data.ehrEnabledString = (item.isEhrEnabled) ? 'Enabled' : 'Disabled';
        this.notificationService.successMsg('Equipment updated');
      });
  }

  private getDisplayProperties(equipmentRecord: EhrEquipmentRecord) {
    if (!this.utilService.isArrayNullOrEmpty(equipmentRecord.product)) {
      equipmentRecord.longItemDescription = equipmentRecord.product[0].longItemDescription;
      equipmentRecord.manufacturer = equipmentRecord.product[0].manufacturer;
      equipmentRecord.commonModel = equipmentRecord.product[0].commonModel;
      equipmentRecord.nameplateModel = equipmentRecord.product[0].nameplateModel;
      equipmentRecord.manufacturerCatalogNumber = equipmentRecord.product[0].manufacturerCatalogNumber;
      equipmentRecord.shortItemDescription = equipmentRecord.product[0].shortItemDescription;
      if (this.utilService.isStringNullOrEmpty(equipmentRecord.enterpriseProductIdentifier)) {
        equipmentRecord.enterpriseProductIdentifier = equipmentRecord.itemId + ' ' + equipmentRecord.mtfOrgID;
      }
      if (this.utilService.isNullOrUndefined(equipmentRecord.isEhrEnabled)) {
        equipmentRecord.isEhrEnabled = false;
      }
      equipmentRecord.ehrEnabledString = (equipmentRecord.isEhrEnabled) ? 'Enabled' : 'Disabled';
    }
  }

  public setStatus(status: boolean): void {
    this.ehrSearch.isEhrEnabled = status;
  }
}
