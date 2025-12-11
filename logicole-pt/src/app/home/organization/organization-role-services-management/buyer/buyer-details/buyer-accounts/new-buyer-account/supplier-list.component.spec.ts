import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SupplierListComponent} from './supplier-list.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {BuyerAccountService} from '../services/buyer-account.service';
import {BuyerAccountServiceMock} from '../services/buyer-account.service.mock';
import {BuyerService} from '../../../services/buyer.service';
import {BuyerServiceMock} from '../../../services/buyer.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../../services/core/notification.service.mock';
import {ArraySortPipePipe} from '../../../../../../../pipes/array-sort-pipe.pipe';
import {CommonComponentsModule} from '@lc-common-components';
import {SellerApiService} from '../../../../../../order/seller/services/seller-api.service';
import {SellerApiServiceMock} from '../../../../../../order/seller/services/seller-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {BuyerApiService} from '../../../services/buyer-api.service';
import {BuyerApiServiceMock} from '../../../services/buyer-api.service.mock';


describe('SupplierListComponent', () => {
  let component: SupplierListComponent;
  let fixture: ComponentFixture<SupplierListComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
      ],
      providers: [LoggerService, ArraySortPipePipe,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: BuyerAccountService, useClass: BuyerAccountServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: BuyerApiService, useClass: BuyerApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SellerApiService, useClass: SellerApiServiceMock}],
      declarations: [SupplierListComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SupplierListComponent);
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
