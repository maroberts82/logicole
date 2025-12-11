import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {BuyerAccountComponent} from './buyer-account.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BuyerService} from '../../services/buyer.service';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {BuyerAccountService} from './services/buyer-account.service';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BuyerAccountServiceMock} from './services/buyer-account.service.mock';
import {BuyerServiceMock} from '../../services/buyer.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {OrderPipesModule} from '../../../../../order/pipes/order-pipes.module';
import {BuyerApiServiceMock} from '../../services/buyer-api.service.mock';
import {FilterOnPipe} from '../../../../../../pipes/filter-on.pipe';
import {BuyerApiService} from '../../services/buyer-api.service';
import {SellerService} from '../../../../../order/seller/services/seller.service';
import {SellerApiService} from '../../../../../order/seller/services/seller-api.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('BuyerAccountComponent', () => {
  let component: BuyerAccountComponent;
  let fixture: ComponentFixture<BuyerAccountComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule, FormsModule, PipesModule, OrderPipesModule.forRoot(),
        BrowserAnimationsModule
        ],
      declarations: [ BuyerAccountComponent ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [FilterOnPipe, LoggerService,
        {provide: BuyerApiService, useClass: BuyerApiServiceMock},
        SellerService, SellerApiService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: BuyerAccountService, useClass: BuyerAccountServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BuyerAccountComponent);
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
