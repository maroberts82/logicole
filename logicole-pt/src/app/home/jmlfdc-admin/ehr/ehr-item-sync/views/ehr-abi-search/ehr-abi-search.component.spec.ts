import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrAbiSearchComponent} from './ehr-abi-search.component';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {OfferApiService} from '../../services/offer-api.service';
import {LoggerService} from '@lc-logger-service';
import {OfferApiServiceMock} from '../../services/offer-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AbiCatalogApiService} from '../../services/abi-catalog-api.service';
import {AbiCatalogApiServiceMock} from '../../services/abi-catalog-api.service.mock';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {LcSiteCustomerComponent} from '../../../components/lc-site-customer/lc-site-customer.component';
import {LcButtonComponent, LcDataWrapperComponent, LcNumberInputComponent, LcReadonlyLabelValueComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LoginService, NotificationService} from '../../../../../../services/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {EhrInternalApiService} from '../../../services/ehr-internal-api.service';
import {EhrInternalApiServiceMock} from '../../../services/ehr-internal-api-service.mock';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EhrAbiSearchComponent', () => {
  let component: EhrAbiSearchComponent;
  let fixture: ComponentFixture<EhrAbiSearchComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        EhrAbiSearchComponent,
        LcSiteCustomerComponent,
        LcReadonlyLabelValueComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcNumberInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        EhrItemSyncService, LoggerService, UtilService, CurrencyPipe,
        ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: OfferApiService, useClass: OfferApiServiceMock},
        {provide: AbiCatalogApiService, useClass: AbiCatalogApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrAbiSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
