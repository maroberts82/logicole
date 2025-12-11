import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {EhrCustomersBySite} from '../../models/ehr-customers-by-site';
import {UtilService} from '../../../../../services/util.service';
import {LoginService, NotificationService} from '../../../../../services/core';
import {EhrInternalApiService} from '../../services/ehr-internal-api.service';
import {SelectOption} from '../../../../../models/select-option.model';
import {NgControl} from '@angular/forms';

@Component({
  selector: 'lc-site-customer',
  templateUrl: './lc-site-customer.component.html',
  styles: []
})
export class LcSiteCustomerComponent implements OnInit {

  public loadingEhrSiteCustomers: boolean = false;
  private siteCustomers: EhrCustomersBySite[] = [];
  public siteOptions: SelectOption[] = [];
  public customerOptions: SelectOption[] = [];
  @Input() public selectedSite: SelectOption;
  @Input() public selectedCustomer: SelectOption;
  @Input() public listSelector: string = '';
  @Output() public siteChange = new EventEmitter<string>();
  @Output() public customerChange = new EventEmitter<string>();

  @ViewChild('siteSelect', { static: true }) public siteSelect: NgControl;
  @ViewChild('customerSelect', { static: true }) public customerSelect: NgControl;

  public selectedSiteCustomer: EhrCustomersBySite = new EhrCustomersBySite();


  constructor(public logger: LoggerService, private utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private ehrCustomerApiService: EhrInternalApiService) { }

  public ngOnInit() {
    this.selectedSite.value ? '' : this.selectedSite = null;
    this.selectedCustomer.value ? '' : this.selectedCustomer = null
    this.loadEhrSiteCustomers();
  }
  public loadEhrSiteCustomers(): void {
    this.loadingEhrSiteCustomers = true;
      this.ehrCustomerApiService.getEhrSiteCustmers(this.listSelector).subscribe((siteCustomers) => {
      this.siteCustomers = this.utilService.sortByName(siteCustomers, 'siteOrgId');
      siteCustomers.forEach((sc) => {
        this.siteOptions.push({
          text: sc.siteOrgId + ' - ' + sc.siteOrgName,
          value: sc.siteOrgId
        });
      });
      this.loadingEhrSiteCustomers = false;
    });
  }

/*  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['selectedSite']) {
      const change = changes['selectedSite'];
    }
  }*/

  public setSelectedSite(selectedSite: SelectOption) {
    this.selectedSite = selectedSite;
    this.customerOptions = [];
    this.siteCustomers.forEach((sc) => {
      if (this.selectedSite.value === sc.siteOrgId) {
        this.selectedSiteCustomer = sc;
        this.customerOptions = this.utilService.sortByName(sc.customers.map(customer => {
          return {
            text: customer.customerOrgId + ' - ' + customer.customerOrgName,
            value: customer.customerOrgId
          };
        }),"value");
      }
    });
    this.siteChange.emit(selectedSite.value);
  }

  public emitCustomerChange(selectedCustomer: SelectOption) {
    this.selectedCustomer = selectedCustomer;
    this.customerChange.emit(selectedCustomer.value);
  }
}
