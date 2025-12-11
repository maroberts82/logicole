import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {BuyerAccountConfigurationComponent} from './buyer-account-configuration.component';
import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BuyerAccountService} from '../services/buyer-account.service';
import {LoginServiceMock} from '../../../../../../../services/core/login.service.mock';
import {BuyerAccountServiceMock} from '../services/buyer-account.service.mock';
import {FormsModule} from '@angular/forms';
import {BuyerService} from '../../../services/buyer.service';
import {BuyerServiceMock} from '../../../services/buyer.service.mock';
import {BuyerSellerAccountDTO} from '../../../../../../order/models/buyer-seller-account-dto.model';
import {CommonComponentsModule} from '@lc-common-components';
import {CurrencyPipe} from '@angular/common';
import {BuyerAccountSearchPipe} from '../../../../../../order/pipes/buyer-account-search.pipe';
import {ToastrModule} from 'ngx-toastr';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';
import {SellerService} from '../../../../../../order/seller/services/seller.service';
import {SellerMockService} from '../../../../../../order/seller/services/seller-mock.service';

describe('BuyerAccountConfigurationComponent', () => {
  let component: BuyerAccountConfigurationComponent;
  let fixture: ComponentFixture<BuyerAccountConfigurationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, CommonComponentsModule.forRoot(), ToastrModule.forRoot()],
      declarations: [ BuyerAccountConfigurationComponent ],
      providers: [LoggerService, CurrencyPipe, BuyerAccountSearchPipe,
        {provide: BuyerAccountService, useClass: BuyerAccountServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: SellerService, useClass: SellerMockService},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        NotificationService,
        ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BuyerAccountConfigurationComponent);
    component = fixture.componentInstance;
    component.buyerAccountService.currentBuyerSellerAccount = new BuyerSellerAccountDTO();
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

