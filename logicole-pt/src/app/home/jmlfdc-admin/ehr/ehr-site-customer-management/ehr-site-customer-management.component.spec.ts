import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EhrSiteCustomerManagementComponent} from './ehr-site-customer-management.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {DmlssHostApiServiceMock} from '../../dmlss-host/services/dmlss-host-api.service.mock';
import {LcButtonComponent, LcDataWrapperComponent, LcLoadingIconComponent} from '@lc-common-components';
import {DmlssHostApiService} from '../../dmlss-host/services/dmlss-host-api.service';
import {PipesModule} from '../../../../pipes/pipes.module';
import {EhrInternalApiService} from '../services/ehr-internal-api.service';
import {EhrInternalApiServiceMock} from '../services/ehr-internal-api-service.mock';
import {EhrExternalApiServiceMock} from '../services/ehr-external-api.service.mock';
import {EhrExternalApiService} from '../services/ehr-external-api.service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {LoginService, NotificationService} from '../../../../services/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {DirectivesModule} from '../../../../directives/directives.module';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {NgxBootstrapModule} from '../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('EhrSiteCustomerManagementComponent', () => {
  let component: EhrSiteCustomerManagementComponent;
  let fixture: ComponentFixture<EhrSiteCustomerManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        DirectivesModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        EhrSiteCustomerManagementComponent,
        LcButtonComponent,
        LcLoadingIconComponent,
        LcDataWrapperComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: EhrInternalApiService, useClass: EhrInternalApiServiceMock},
        {provide: EhrExternalApiService, useClass: EhrExternalApiServiceMock},
        {provide: DmlssHostApiService, useClass: DmlssHostApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrSiteCustomerManagementComponent);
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
