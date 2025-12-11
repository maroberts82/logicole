import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DueInComponent} from './duein.component';
import {LoggerService, LoginService} from '@lc-services/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {DueInService} from './services/duein.service';
import {DueInApiService} from './services/duein-api.service';
import {CartService} from '../../order/cart/services/cart.service';
import {CartApiService} from '../../order/cart/services/cart-api.service';
import {BuyerService} from '../../organization/organization-role-services-management/buyer/services/buyer.service';
import {BuyerApiService} from '../../organization/organization-role-services-management/buyer/services/buyer-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';
import {CartServiceMock} from '../../order/cart/services/cart.service.mock';
import {BuyerServiceMock} from '../../organization/organization-role-services-management/buyer/services/buyer.service.mock';
import {DueInServiceMock} from './services/duein.service.mock';
import {DueInApiServiceMock} from './services/duein-api.service.mock';
import {CartApiServiceMock} from '../../order/cart/services/cart-api.service.mock';
import {BuyerApiServiceMock} from '../../organization/organization-role-services-management/buyer/services/buyer-api.service.mock';
import {SidePanelService} from '../../../services/side-panel.service';
import {DatePipe} from '@angular/common';
import {SearchUtilityService} from '../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../services/search-utility.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {Transition} from '@uirouter/core';
import {ViewOrdersService} from '../../order/view-orders/services/vieworders.service';
import {VieworderServiceMock} from '../../order/view-orders/services/vieworder.service.mock';
import {WindowServiceMock} from '../../../services/window.service.mock';
import {WindowService} from '../../../services/window.service';
import {ReceiptService} from '../receipts/services/receipt.service';
import {ReceiptServiceMock} from '../receipts/services/receipt.service.mock';
import {ReceiptDetailServiceMock} from '../receipts/services/receipt-detail.service.mock';
import {ReceiptDetailService} from '../receipts/services/receipt-detail-service';

describe('DueInComponent', () => {
  let component: DueInComponent;
  let fixture: ComponentFixture<DueInComponent>;
  let loggerService: LoggerService;
  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot(),
        NavigationTestModule.forRoot(),
        HttpTestModule.forRoot(),
        BrowserAnimationsModule],
      declarations: [DueInComponent],
      providers: [
        LoggerService,
        SidePanelService,
        DatePipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: DueInService, useClass: DueInServiceMock},
        {provide: DueInApiService, useClass: DueInApiServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: BuyerApiService, useClass: BuyerApiServiceMock},
        {provide: CartService, useClass: CartServiceMock},
        {provide: CartApiService, useClass: CartApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ViewOrdersService, useClass: VieworderServiceMock},
        {provide: ReceiptService, useClass: ReceiptServiceMock},
        {provide: ReceiptDetailService, useClass: ReceiptDetailServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        }
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DueInComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
