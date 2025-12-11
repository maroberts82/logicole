import { Component, OnInit } from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {UpdateSellerInOffersApiService} from './services/update-seller-in-offers-api.service';
import {UpdateSeller} from './models/update-seller';

@Component({
  selector: 'lc-update-seller-in-offers',
  templateUrl: './update-seller-in-offers.component.html',
  styles: []
})
export class UpdateSellerInOffersComponent implements OnInit {

  public singleSupplierSortOrder: string;
  public searchSingleSuppliersText: string;
  public fieldToSearchSingleSuppliers: string;
  public loadingSingleSellers: boolean = false;
  public singleSellers: Array<UpdateSeller> = [];
  public searchFieldsSingleSuppliers = [
    {field: '', label: 'All Fields'},
    {field: 'name', label: 'Name'},
    {field: 'sellerType', label: 'Type'}];
  public supplierSortOrder: string;
  public searchSuppliersText: string;
  public fieldToSearchSuppliers: string;
  public loadingSellers: boolean = false;
  public sellers: Array<UpdateSeller> = [];
  public searchFieldsSuppliers = [
    {field: '', label: 'All Fields'},
    {field: 'name', label: 'Name'},
    {field: 'sellerType', label: 'Type'}];
  public supplierNameEntered: string;
  public singleSupplierSelected: UpdateSeller;
  private messageHeaderSuccess: string = 'Update Suppliers Successful';
  private messageHeaderError: string = 'Update Suppliers Error';
  private messageLocation: string = 'toast-top-center';
  public numberOfferDocsUpdated: number = 0;
  public numberSellerDocsUpdated: number = 0;
  public numberBuyerAccountDocsUpdated: number = 0;
  public collapseAllSuppliers: boolean = false;
  public collapseSingleSupplier: boolean = false;
  public listStartIndexSingleSeller: number;
  public listEndIndexSingleSeller: number;
  public PAGE_SIZE_SINGLE_SELLER: number = 15;
  public listStartIndexAllSellers: number;
  public listEndIndexAllSellers: number;
  public PAGE_SIZE_ALL_SELLERS: number = 15;

  constructor(private updateSellerService: UpdateSellerInOffersApiService,
              private notificationService: NotificationService,
              private logger: LoggerService) { }

  public ngOnInit() {
    this.supplierSortOrder = 'name';
    this.singleSupplierSortOrder = 'name';
    this.fieldToSearchSingleSuppliers =  this.searchFieldsSingleSuppliers[0].field;
    this.fieldToSearchSuppliers =  this.searchFieldsSuppliers[0].field;
    this.loadSellerNames();
  }

  public loadSellerNames() {
    this.loadingSellers = true;
    this.loadingSingleSellers = true;
    this.getSellerNames().toPromise().then(result => {
          this.sellers = [];
          for (let i = 0; i < result.length; i++) {
            const newSeller = new UpdateSeller(result[i].seller.sellerName, result[i].sellerTypeDescription, false);
            this.sellers.push(newSeller);
          }
          this.singleSellers = [];
          for (let i = 0; i < result.length; i++) {
            const newSeller = new UpdateSeller(result[i].seller.sellerName, result[i].sellerTypeDescription, false);
            this.singleSellers.push(newSeller);
          }
          this.loadingSellers = false;
          this.loadingSingleSellers = false;
        },
        error => {
          this.loadingSellers = false;
          this.loadingSingleSellers = false;
          this.notificationService.errorMsg('Error getting the list of Suppliers');
          this.logger.error(`Error getting the list of Suppliers: ${error}`);
          return;
        }
    );
  }
  public getSellerNames() {
    return this.updateSellerService.getSellerList();
  }
  public updateSellerNames() {
    if ((!this.singleSupplierSelected || !this.singleSupplierSelected.name) && !this.supplierNameEntered) {
      this.notificationService.errorMsg('You must select a Supplier that will be used to replace the list of Suppliers.  Or, you can enter the Supplier name to be used.',
                                        this.messageHeaderError, {positionClass: this.messageLocation});
    } else if (!this.areAnySuppliersSelectedForUpdate()) {
      this.notificationService.errorMsg('You must select one or more Suppliers to update.',
                                        this.messageHeaderError, {positionClass: this.messageLocation});
    } else if (this.isSingleSupplierInList()) {
      this.notificationService.errorMsg('One of the Suppliers to be updated matches the Supplier you are using to replace it.  Please de-select that Supplier.',
                                        this.messageHeaderError, {positionClass: this.messageLocation});
    } else {
      this.updateSellers();
      this.notificationService.successMsg('Offers containing the selected Suppliers have been updated to use the Supplier indicated.',
                                          this.messageHeaderSuccess, {positionClass: this.messageLocation});
    }

  }
  public updateSellers() {
    this.loadingSellers = true;
    this.loadingSingleSellers = true;
    this.updateSellersInOffers().toPromise().then(result => {
          if (result.success) {
            this.numberOfferDocsUpdated = result.numberOffersUpdated;
            this.numberSellerDocsUpdated = result.numberSellerDeleted;
            this.numberBuyerAccountDocsUpdated = result.numberBuyerAccountsUpdated;
            this.loadSellerNames();
            this.singleSupplierSelected = null;
            this.supplierNameEntered = null;
          } else {
            this.numberOfferDocsUpdated = 0;
            this.numberSellerDocsUpdated = 0;
            this.numberBuyerAccountDocsUpdated = 0;
          }
        },
        error => {
          this.loadingSellers = false;
          this.loadingSingleSellers = false;
          this.notificationService.errorMsg('Error updating the Suppliers in Offers');
          this.logger.error(`Error updating the Suppliers in Offers: ${error}`);
          return;
        }
    );
  }
  public updateSellersInOffers() {
    return this.updateSellerService.updateSellersAndOffers((this.supplierNameEntered ? this.supplierNameEntered.toUpperCase() : this.singleSupplierSelected.name),
                                                          this.getSelectedSuppliers());
  }
  public isSingleSupplierInList() {
    if (this.supplierNameEntered) {
      for (let i = 0; i < this.sellers.length; i++) {
        if (this.sellers[i].name === this.supplierNameEntered && this.sellers[i].selected) {
          return true;
        }
      }
    } else {
      for (let i = 0; i < this.sellers.length; i++) {
        if (this.sellers[i].name === this.singleSupplierSelected.name && this.sellers[i].selected) {
          return true;
        }
      }
    }
    return false;
  }
  public areAnySuppliersSelectedForUpdate() {
    let found: boolean = false;
    for (let i = 0; i < this.sellers.length; i++) {
      if (this.sellers[i].selected) {
        found = true;
        break;
      }
    }
    return found;
  }
  public supplierNameWasEntered() {
    this.singleSupplierSelected = null;
    for (let i = 0; i < this.singleSellers.length; i++) {
      this.singleSellers[i].selected = false;
    }
  }
  public getSelectedSuppliersAsString() {
    let suppliers: string = '';
    for (let i = 0; i < this.sellers.length; i++) {
      if (this.sellers[i].selected) {
        suppliers += this.sellers[i].name + ' ';
      }
    }
    return suppliers;
  }
  public getSelectedSuppliers() {
    const suppliers: Array<string> = [];
    for (let i = 0; i < this.sellers.length; i++) {
      if (this.sellers[i].selected) {
        suppliers.push(this.sellers[i].name);
      }
    }
    return suppliers;
  }
  public pickMultipleSuppliers(name) {
    name.selected = !name.selected;
  }
  public pickSingleSupplier(supplier) {
    for (let i = 0; i < this.singleSellers.length; i++) {
      if (this.singleSellers[i].name === supplier.name) {
        this.singleSellers[i].selected = !this.singleSellers[i].selected;
        this.singleSupplierSelected = (this.singleSellers[i].selected ? supplier : null);
      } else {
        this.singleSellers[i].selected = false;   // single select
      }
    }
    this.supplierNameEntered = null;
  }
}
