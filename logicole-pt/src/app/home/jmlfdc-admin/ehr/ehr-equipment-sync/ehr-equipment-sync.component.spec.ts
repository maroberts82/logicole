import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrEquipmentSyncComponent} from './ehr-equipment-sync.component';
import {EhrInternalApiService} from '../services/ehr-internal-api.service';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcButtonComponent, LcDataWrapperComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {EhrInternalApiServiceMock} from '../services/ehr-internal-api-service.mock';
import {LoginService, NotificationService} from '../../../../services/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {LcSiteCustomerComponent} from '../components/lc-site-customer/lc-site-customer.component';
import {LcSwitchComponent} from '../../../../common-components/lc-switch/lc-switch.component';
import {ArraySortPipePipe} from '../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../pipes/string-array-case-insensitive-sort.pipe';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {NgxBootstrapModule} from '../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EhrEquipmentSyncComponent', () => {
  let component: EhrEquipmentSyncComponent;
  let fixture: ComponentFixture<EhrEquipmentSyncComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        EhrEquipmentSyncComponent,
        LcSiteCustomerComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcSwitchComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrEquipmentSyncComponent);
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
