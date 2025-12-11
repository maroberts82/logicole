import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {CatalogComponent} from './catalog.component';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../pipes/pipes.module';
import {LoggerService} from '@lc-services/*';
import {CatalogSearchService} from './services/catalog-search.service';
import {CatalogItemOfferSearchPipe} from './pipes/catalog-item-offer-search.pipe';
import {CartApiService} from '../../cart/services/cart-api.service';
import {CatalogSearchApiService} from './services/catalog-search-api.service';
import {CartService} from '../../cart/services/cart.service';
import {BuyerService} from '../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CatalogSearchProductApiService} from './services/catalog-search-product-api.service';
import {ServicesModule} from '../../../../services/services.module';
import {ViewOrderApiService} from '../../view-orders/services/view-order-api.service';
import {FileManagerService} from '../../../../services/file-manager.service';
import {ListApiService} from '../../lists/services/list-api.service';
import {ListService} from '../../lists/services/list.service';
import {WishlistApiService} from '../../lists/services/wishlist-api.service';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {InventoryServiceMock} from '../../../inventory/services/inventory.service.mock';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {AbiCollectionManagerApiService} from '../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service';
import {AbiCollectionManagerApiServiceMock} from '../../../jmlfdc-admin/abi-management/services/abi-collection-manager-api.service.mock';

describe('CatalogComponent', () => {
  let component: CatalogComponent;
  let fixture: ComponentFixture<CatalogComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule.forRoot(), HttpTestModule.forRoot(), ServicesModule.forRoot(),
        ToastrModule.forRoot(), NavigationTestModule.forRoot()],
      declarations: [CatalogComponent, CatalogItemOfferSearchPipe, LcElementCheckerDirective],
      providers: [CatalogSearchService, CatalogSearchApiService, CatalogSearchProductApiService,
        {provide: InventoryService, useClass: InventoryServiceMock},
        {provide: AbiCollectionManagerApiService, useClass: AbiCollectionManagerApiServiceMock},
        CartService, CartApiService, ViewOrderApiService, BuyerService, BuyerApiService, FileManagerService, ListService, ListApiService, WishlistApiService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    }).compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
