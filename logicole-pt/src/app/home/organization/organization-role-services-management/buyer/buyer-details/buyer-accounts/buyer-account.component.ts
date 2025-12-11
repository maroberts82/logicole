import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {BuyerService} from '../../services/buyer.service';
import {BuyerAccountService} from './services/buyer-account.service';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {BuyerSellerAccountDTO} from '../../../../../order/models/buyer-seller-account-dto.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {BuyerAccountType} from '../../../../../order/models/buyer-account-type';
import {UtilService} from '../../../../../../services/util.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {BuyerAccountConfigurationComponent} from './buyer-account-configuration/buyer-account-configuration.component';

@Component({
  selector: 'manage-buyer-accounts',
  templateUrl: './buyer-account.component.html',
  styles: []
})
export class BuyerAccountComponent implements OnInit, OnDestroy {

  public buyerAccountType: any = BuyerAccountType;
  public fieldToSearch: any;
  public searchFields = [
    {field: '', label: 'All Fields'},
    {field: 'sellerName', label: 'Name'},
    {field: 'sellerTypeDescription', label: 'Type'}];
  public searchText: string;
  public listStartIndex: number;
  public listEndIndex: number;
  public PAGE_SIZE: number = 10;
  public sortOrder: string;
  public valid: boolean;

  @ViewChild('buyerAccountConfigurationComponent')
  public buyerAccountConfigurationComponent: BuyerAccountConfigurationComponent;

  @ViewChild('supplierAccountsListComponentWrapper', {static: true})
  public supplierAccountsListWrapperComponent: LcDataWrapperComponent;
  public supplierAccountsListWrapperSettings: LcDataWrapperSettings = {
    id: 'supplierAccountsListComponentWrapper',
    title: 'Authorized Suppliers',
    titleIcon: 'fas fa-user-tag',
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
        }
      ],
      generateHeaders: true,
      fileName: 'Authorized Suppliers',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true
  };
  public supplierAccountsListPagingSelections: Array<number> = [5, 10, 25, 50];

  public customerAccountInfoForm: NgForm;

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              public buyerService: BuyerService,
              public buyerAccountService: BuyerAccountService,
              public orderBy: ArraySortPipePipe,
              public notificationService: NotificationService,
              public utilService: UtilService) { }

  public ngOnInit() {
    if (this.buyerAccountService.currentBuyerSellerAccount === null) {
      this.buyerAccountService.currentBuyerSellerAccount = new BuyerSellerAccountDTO();
    }
    this.sortOrder = 'sellerName';
    this.fieldToSearch =  this.searchFields[0].field;
    this.getCustomerAccounts();

    this.buyerAccountService.message = null;
    this.buyerAccountService.sellerName = null;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getCustomerAccounts() {
    if (this.buyerService.currentBuyer.id) {
      this.buyerAccountService.loadAssociatedBuyerAccounts()
        .pipe(
          finalize(() => {
          }),
          takeUntil(this.destroy$))
        .subscribe((result) => {
        if (result) {
          this.buyerAccountService.associatedBuyerSellerAccounts = this.orderBy.transform(result, this.sortOrder);
          this.supplierAccountsListWrapperComponent.populateDataList(this.buyerAccountService.associatedBuyerSellerAccounts);
          this.buyerAccountService.selectCustomer(this.buyerAccountService.associatedBuyerSellerAccounts[0]);
        }
      });
    }
  }

  public deleteCustomerAccountYesClicked() {
    this.buyerAccountService.deleteCustomerAccount()
      .pipe(
      finalize(() => {
      }),
      takeUntil(this.destroy$))
      .subscribe(result => {
        this.supplierAccountsListWrapperComponent.populateDataList(this.buyerAccountService.associatedBuyerSellerAccounts);
        this.buyerAccountService.selectCustomer(this.buyerAccountService.associatedBuyerSellerAccounts[0]);
    });
  }

  public addCustomerAccount() {
    this.buyerAccountService.currentBuyerSellerAccount = new BuyerSellerAccountDTO();
    this.buyerAccountService.currentBuyerSellerAccount.buyerId = this.buyerService.currentBuyer.id;
    this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_SELECT_NEW_SUPPLIER);
  }

  public goBack(): void {
    this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES);
  }

  public supplierAccountsListDataDisplayUpdated(data: any): void {
    this.buyerAccountService.associatedBuyerSellerAccounts = data.length ? data : [];
  }

  public saveCustomerAccount(): void {
    if (this.customerAccountInfoForm && this.customerAccountInfoForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.customerAccountInfoForm));
      return;
    }
    this.buyerAccountService.saveCustomerAccount();
  }

  public selectAccount(account: BuyerSellerAccountDTO) {
    this.buyerAccountConfigurationComponent.ngOnInit();
    this.buyerAccountService.selectCustomer(account);
  }

  public trackById(index, account: BuyerSellerAccountDTO): string {
    return account.id;
  }

}
