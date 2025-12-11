import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrDmlssPurchaseOrderStatusComponent} from './ehr-dmlss-purchase-order-status.component';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility/index';
import {LoggerService} from '../../../../../services/logger/index';
import {CommunicationsEhrApiService} from '../../services/communications-ehr-api.service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {CommunicationsEhrApiServiceMock} from '../../services/communications-ehr-api.service.mock';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {NotificationService} from '../../../../../services/core/index';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';

describe('EhrDmlssPurchaseOrderStatusComponent', () => {
  let component: EhrDmlssPurchaseOrderStatusComponent;
  let fixture: ComponentFixture<EhrDmlssPurchaseOrderStatusComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule ],
      declarations: [
        EhrDmlssPurchaseOrderStatusComponent,
        LcElementCheckerDirective
      ],
      providers: [
        DatePipe, LoggerService, CommunicationsEhrService, UtilService, CurrencyPipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: CommunicationsEhrApiService, useClass: CommunicationsEhrApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrDmlssPurchaseOrderStatusComponent);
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
