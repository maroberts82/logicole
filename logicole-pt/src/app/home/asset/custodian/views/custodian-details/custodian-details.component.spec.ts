import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CustodianDetailsComponent} from './custodian-details.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {InterceptorService} from '../../../../../services/interceptor.service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {Transition} from '@uirouter/core';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CustodianService} from '../../services/custodian.service';
import {CustodianServiceMock} from '../../services/custodian.service.mock';
import {CustodianApiService} from '../../services/custodian-api.service';
import {CustodianApiServiceMock} from '../../services/custodian-api.service.mock';
import {AssetClassificationApiService} from '../../../classification/services/asset-classification-api.service';
import {AssetClassificationApiServiceMock} from '../../../classification/services/asset-classification-api.service.mock';
import {AssetClassificationService} from '../../../classification/services/asset-classification.service';
import {AssetClassificationServiceMock} from '../../../classification/services/asset-classification.service.mock';
import {AssetManagementBulkUpdateServiceMock} from '../../../asset-management/services/asset-management-bulk-update.service.mock';
import {AssetManagementBulkUpdateService} from '../../../asset-management/services/asset-management-bulk-update.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';

describe('CustodianDetailsComponent', () => {
  let component: CustodianDetailsComponent;
  let fixture: ComponentFixture<CustodianDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        CustodianDetailsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        CurrencyPipe,
        DatePipe,
        InterceptorService,
        LoggerService,
        {provide: AssetManagementBulkUpdateService, useClass: AssetManagementBulkUpdateServiceMock},
        {provide: AssetClassificationApiService, useClass: AssetClassificationApiServiceMock},
        {provide: AssetClassificationService, useClass: AssetClassificationServiceMock},
        {provide: CustodianService, useClass: CustodianServiceMock},
        {provide: CustodianApiService, useClass: CustodianApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {
          provide: Transition, useValue: {
            params: function () {
            }
          }
        },
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CustodianDetailsComponent);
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
          expect(results.violations.length).toBeLessThanOrEqual(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
