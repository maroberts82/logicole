import {Component, OnInit} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {AbiProduct} from '../../models/abi-product';
import {AbiProductSelectionService} from '../../services/abi-product-selection.service';
import {AbiService} from '../../services/abi.service';

@Component({
  selector: 'lc-preferred-product',
  templateUrl: './preferred-product.component.html'
})
export class PreferredProductComponent implements OnInit {

  public selectedProduct: AbiProduct = new AbiProduct();
  public preferredProduct: AbiProduct = new AbiProduct();
  public showBackToAbiSearchButton: boolean;

  constructor(private abiProductSelectionsService: AbiProductSelectionService, private abiService: AbiService,
              private navigationService: StateNavigationService, private notificationService: NotificationService) {
    this.selectedProduct = this.abiProductSelectionsService.products[0];
  }

  public ngOnInit(): void {
    this.getPreferredProducts(this.selectedProduct);
    this.showBackToAbiSearchButton = !this.navigationService.isPreviousState(RouteConstants.ABI_SEARCH.name);
  }

  public getPreferredProducts(abiProduct): void {
    this.abiService.getPreferredProducts(abiProduct).subscribe(result => {
        if (result) {
          let resultsArray: Array<AbiProduct> = [];
          resultsArray = this.abiService.parseAbiProductSummaryResults(result);
          this.preferredProduct = resultsArray[0];

          if (!this.preferredProduct) {
            this.notificationService.warningMsg('The preferred product\'s info was not found');
          }
        }
      },
      error => {
        this.notificationService.errorMsg('An error occurred while performing search.');
      }
    );
  }

  public getAbiRelatedSiteRecords(abiProduct): void {
    this.abiProductSelectionsService.products = [abiProduct];
    this.navigationService.navigateToState(RouteConstants.ABI_RELATED_SITE_RECORDS);
  }

  public getAbiSiteEquipmentRecords(abiProduct): void {
    this.abiProductSelectionsService.products = [abiProduct];
    this.navigationService.navigateToState(RouteConstants.ABI_SITE_EQUIPMENT);
  }

  public goToPreviousState(): void {
    this.navigationService.back();
  }

  public goToAbiSearch(): void {
    this.navigationService.navigateToState(RouteConstants.ABI_SEARCH);
  }

}
