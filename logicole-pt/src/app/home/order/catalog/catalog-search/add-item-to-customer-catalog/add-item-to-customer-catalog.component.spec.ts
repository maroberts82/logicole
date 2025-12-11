import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AddItemToCustomerCatalogComponent} from './add-item-to-customer-catalog.component';
import {LoggerService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CatalogSearchService} from '../services/catalog-search.service';
import {CatalogSearchApiService} from '../services/catalog-search-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NewCatalogItemOfferSearchPipe} from '../pipes/new-catalog-item-offer-search.pipe';
import {CartService} from '../../../cart/services/cart.service';
import {CartApiService} from '../../../cart/services/cart-api.service';
import {BuyerService} from '../../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {CatalogSearchProductApiService} from '../services/catalog-search-product-api.service';
import {ViewOrderApiService} from '../../../view-orders/services/view-order-api.service';
import {SellerApiService} from '../../../seller/services/seller-api.service';
import {WishlistApiService} from '../../../lists/services/wishlist-api.service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CatalogLookupService} from '../services/catalog-lookup.service';
import {AbiCollectionManagerApiServiceMock} from '../../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service.mock';
import {AbiCollectionManagerApiService} from '../../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonComponentsModule} from '@lc-common-components';

describe('AddItemToCustomerCatalogComponent', () => {
  let component: AddItemToCustomerCatalogComponent;
  let fixture: ComponentFixture<AddItemToCustomerCatalogComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), NavigationTestModule.forRoot(),
        ToastrModule.forRoot(), BrowserAnimationsModule, CommonComponentsModule.forRoot()],
      declarations: [AddItemToCustomerCatalogComponent, NewCatalogItemOfferSearchPipe, LcElementCheckerDirective],
      providers: [BuyerService, BuyerApiService, CatalogSearchService, CatalogSearchApiService, CatalogSearchProductApiService,
        CartService, CartApiService, ViewOrderApiService, SellerApiService, WishlistApiService, CatalogLookupService,
        {provide: AbiCollectionManagerApiService, useClass: AbiCollectionManagerApiServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(AddItemToCustomerCatalogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
