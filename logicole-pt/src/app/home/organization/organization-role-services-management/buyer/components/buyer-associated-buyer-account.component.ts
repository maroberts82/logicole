import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {BuyerService} from '../services/buyer.service';
import {RouteConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'buyer-associated-buyer-account',
  templateUrl: 'buyer-associated-buyer-account.component.html'
})
export class BuyerAssociatedBuyerAccountComponent implements OnInit, OnDestroy {

  @ViewChild('supplierListComponentWrapper', {static: true})
  public supplierListWrapperComponent: LcDataWrapperComponent;
  public supplierListWrapperSettings: LcDataWrapperSettings = {
    id: 'supplierListComponentWrapper',
    title: 'Authorized Suppliers',
    titleIcon: '',
    headerButtons: [
      {
        actionId: 'manageBuyerAccountsButton',
        text: 'Manage',
        icon: 'fa-user-edit',
        tooltipSettings: {
          ariaLabel: 'Click here to manage Authorized Suppliers associated with this Customer Account',
          text: 'Click here to manage Authorized Suppliers associated with this Customer Account',
          placement: 'right'
        }
      }
    ],
    dataFields: [
      {label: 'Name', name: 'sellerName', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'sellerTypeDescription', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {
          header: 'Name',
          fieldName: 'sellerName'
        },
        {
          header: 'Type',
          fieldName: 'sellerTypeDescription'
        },
        {
          header: 'Minimum Order Value',
          fieldName: 'minimumOrderValue'
        },
        {
          header: 'Maximum Order Value',
          fieldName: 'maximumOrderValue'
        }
      ],
      generateHeaders: true,
      fileName: 'Authorized Suppliers',
      exportAsExcelCsv: false,
    },
    sortSettings: {defaultSortField: 'sellerName'},
    paginationSettings: {
      itemsPerPage: 5
    },
    showRefresh: true
  };
  public authorizedSuppliersListPagingSelections: Array<number> = [5, 10, 25, 50];

  @ViewChild('associatedBuyerAccountForm') public associatedBuyerAccountForm: NgForm;

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService, public buyerService: BuyerService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {
    this.buyerService.supplierListWrapperComponent = this.supplierListWrapperComponent;
    this.loadAuthorizedSuppliersData();
    this.subscribeToRefreshAuthorizedSuppliersData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public manageBuyerAccounts() {
    if (this.buyerService.informationSectionEditable || this.buyerService.contactSectionEditable || this.buyerService.addressSectionEditable) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
      this.navigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_SUPPLIER_ACCOUNTS);
    }
  }

  public suppliersDataDisplayUpdated(data: any): void {
    this.buyerService.associatedBuyerSellerAccounts = data.length ? data : [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'manageBuyerAccountsButton':
        this.manageBuyerAccounts();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public loadAuthorizedSuppliersData() {
    this.buyerService.loadBuyerAccounts();
  }

  private subscribeToRefreshAuthorizedSuppliersData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.buyerService.refreshAuthorizedSuppliersDataRequired$,
      this.loadAuthorizedSuppliersData.bind(this)
    );
  }
}
