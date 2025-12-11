import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EhrPurchaseOrderStatusDetailsComponent} from './ehr-purchase-order-status-details.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility/index';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {FormsModule} from '@angular/forms';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {LoggerService} from '../../../../../services/logger/index';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {NotificationService} from '../../../../../services/core/index';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommunicationsEhrApiService} from '../../services/communications-ehr-api.service';
import {CommunicationsEhrApiServiceMock} from '../../services/communications-ehr-api.service.mock';
import {EhrPurchaseOrderStatusComponent} from '../../components/ehr-purchase-order-status/ehr-purchase-order-status.component';
import {EhrDmlssPurchaseOrderStatusComponent} from '../../components/ehr-dmlss-purchase-order-status/ehr-dmlss-purchase-order-status.component';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('EhrPurchaseOrderStatusDetailsComponent', () => {
  let component: EhrPurchaseOrderStatusDetailsComponent;
  let fixture: ComponentFixture<EhrPurchaseOrderStatusDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        EhrPurchaseOrderStatusDetailsComponent,
        EhrDmlssPurchaseOrderStatusComponent,
        EhrPurchaseOrderStatusComponent,
        LcElementCheckerDirective,
        LcElementCheckerDirective
      ],
      providers: [
        DatePipe, LoggerService, CommunicationsEhrService,
        UtilService, CurrencyPipe,
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: CommunicationsEhrApiService, useClass: CommunicationsEhrApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrPurchaseOrderStatusDetailsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  }, 15000);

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
