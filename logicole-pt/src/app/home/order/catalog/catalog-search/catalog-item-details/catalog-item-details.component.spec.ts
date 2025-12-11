import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {CatalogItemDetailsComponent} from './catalog-item-details.component';
import {FormsModule} from '@angular/forms';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {LoggerService} from '@lc-services/*';
import {CatalogSearchService} from '../../../catalog/catalog-search/services/catalog-search.service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CartApiService} from '../../../cart/services/cart-api.service';
import {CatalogSearchApiService} from '../../../catalog/catalog-search/services/catalog-search-api.service';
import {CartService} from '../../../cart/services/cart.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {BuyerApiService} from '../../../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {BuyerService} from '../../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {CatalogSearchProductApiService} from '../../../catalog/catalog-search/services/catalog-search-product-api.service';
import {ViewOrderApiService} from '../../../view-orders/services/view-order-api.service';
import {ListApiService} from '../../../lists/services/list-api.service';
import {ListService} from '../../../lists/services/list.service';
import {WishlistApiService} from '../../../lists/services/wishlist-api.service';
import {CommonComponentsModule} from '@lc-common-components';


describe('CatalogItemDetailsComponent', () => {
  let component: CatalogItemDetailsComponent;
  let fixture: ComponentFixture<CatalogItemDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(), ToastrModule.forRoot(), PipesModule.forRoot(), CommonComponentsModule.forRoot()],
      declarations: [CatalogItemDetailsComponent],
      providers: [CatalogSearchService, CatalogSearchApiService, CatalogSearchProductApiService, CartService,
        CartApiService, ViewOrderApiService, FileManagerService, BuyerService, BuyerApiService, ListService, ListApiService, WishlistApiService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CatalogItemDetailsComponent);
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
