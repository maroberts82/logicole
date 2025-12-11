import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {NO_ERRORS_SCHEMA} from '@angular/core';

import {CartComponent} from './cart.component';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {SidePanelService} from '../../../services/side-panel.service';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {OrderPipesModule} from '../pipes/order-pipes.module';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {CatalogSearchService} from '../catalog/catalog-search/services/catalog-search.service';
import {CatalogSearchProductApiService} from '../catalog/catalog-search/services/catalog-search-product-api.service';
import {CatalogSearchApiService} from '../catalog/catalog-search/services/catalog-search-api.service';
import {ListApiService} from '../lists/services/list-api.service';
import {ListService} from '../lists/services/list.service';
import {WishlistApiService} from '../lists/services/wishlist-api.service';
import {AnimationBuilder} from '@angular/animations';


describe('CartComponent', () => {
  let component: CartComponent;
  let fixture: ComponentFixture<CartComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, PipesModule, NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(), ToastrModule.forRoot(), OrderPipesModule],
      declarations: [CartComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [FilterOnPipe, SidePanelService, CatalogSearchService, CatalogSearchApiService,
        CatalogSearchProductApiService, BuyerService, BuyerApiService, AnimationBuilder,
        ListService, ListApiService, WishlistApiService],
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CartComponent);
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
