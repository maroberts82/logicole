import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ListsComponent} from './lists.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {LoggerService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ListService} from './services/list.service';
import {CartService} from '../cart/services/cart.service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CatalogSearchApiService} from '../catalog/catalog-search/services/catalog-search-api.service';
import {CatalogSearchProductApiService} from '../catalog/catalog-search/services/catalog-search-product-api.service';
import {CatalogSearchService} from '../catalog/catalog-search/services/catalog-search.service';
import {CartApiService} from '../cart/services/cart-api.service';
import {ServicesModule} from '../../../services/services.module';
import {ViewOrderApiService} from '../view-orders/services/view-order-api.service';
import {ListApiService} from './services/list-api.service';
import {OrderPipesModule} from '../pipes/order-pipes.module';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {WishlistApiService} from './services/wishlist-api.service';

describe('ListsComponent', () => {
  let component: ListsComponent;
  let fixture: ComponentFixture<ListsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule.forRoot(), HttpTestModule.forRoot(), ServicesModule.forRoot(), ToastrModule.forRoot(),
        NavigationTestModule.forRoot(), OrderPipesModule
      ],
      declarations: [ListsComponent],
      providers: [CartService, CartApiService, ViewOrderApiService, CatalogSearchService, CatalogSearchApiService,
        CatalogSearchProductApiService, ListService, ListApiService, BuyerService, BuyerApiService, WishlistApiService],
      schemas: [NO_ERRORS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ListsComponent);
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
