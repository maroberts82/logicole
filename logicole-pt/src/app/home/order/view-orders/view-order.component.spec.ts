import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {ViewOrderComponent} from './view-order.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {ViewOrdersService} from './services/vieworders.service';
import {ViewOrdersSearchPipe} from './services/vieworder.pipe';
import {CommonComponentsModule} from '@lc-common-components';
import {CommonModule} from '@angular/common';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BreadcrumbService} from '../../../services/breadcrumb.service';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {ViewOrderApiService} from './services/view-order-api.service';
import {FilterOnPipe} from '../../../pipes/filter-on.pipe';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FinanceAdminApiService} from '../../finance/services/finance-admin-api.service';
import {CartService} from '../cart/services/cart.service';
import {CartApiService} from '../cart/services/cart-api.service';
import {SellerService} from '../seller/services/seller.service';
import {SellerApiService} from '../seller/services/seller-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {SidePanelService} from '../../../services/side-panel.service';
import {SearchUtilityService} from '../../../services/search-utility.service';

describe('ViewOrderComponent', () => {
  let component: ViewOrderComponent;
  let fixture: ComponentFixture<ViewOrderComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [PipesModule, FormsModule, CommonModule, CommonComponentsModule,
        BrowserAnimationsModule,
        NavigationTestModule.forRoot(), HttpTestModule.forRoot(), ToastrModule.forRoot()],
      providers: [LoggerService, SidePanelService, SearchUtilityService, ViewOrdersService, ViewOrderApiService, StateNavigationService, BreadcrumbService,
        BuyerService, BuyerApiService, FilterOnPipe, FinanceAdminApiService, SellerService, SellerApiService, CartService, CartApiService
      ],
      declarations: [ViewOrderComponent, ViewOrdersSearchPipe],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewOrderComponent);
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
