import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {NewBuyerAccountComponent} from './new-buyer-account.component';
import {LoggerService, LoginService, NotificationService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {BuyerAccountService} from '../services/buyer-account.service';
import {LoginServiceMock} from '../../../../../../../services/core/login.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {BuyerAccountServiceMock} from '../services/buyer-account.service.mock';
import {BuyerService} from '../../../services/buyer.service';
import {BuyerServiceMock} from '../../../services/buyer.service.mock';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {BuyerApiServiceMock} from '../../../services/buyer-api.service.mock';
import {BuyerApiService} from '../../../services/buyer-api.service';
import {SellerApiService} from '../../../../../../order/seller/services/seller-api.service';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';


describe('NewBuyerAccountComponent', () => {
  let component: NewBuyerAccountComponent;
  let fixture: ComponentFixture<NewBuyerAccountComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ NewBuyerAccountComponent ],
      imports: [],
      providers: [LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        NotificationService, ProfileApiService, BuyerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: BuyerApiService, useClass: BuyerApiServiceMock},
        SellerApiService,
        {provide: BuyerAccountService, useClass: BuyerAccountServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
        ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewBuyerAccountComponent);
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
