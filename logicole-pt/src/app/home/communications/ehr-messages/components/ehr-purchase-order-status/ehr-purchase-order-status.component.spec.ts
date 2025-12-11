import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EhrPurchaseOrderStatusComponent} from './ehr-purchase-order-status.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CommunicationsEhrApiService} from '../../services/communications-ehr-api.service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {CommunicationsEhrApiServiceMock} from '../../services/communications-ehr-api.service.mock';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {NotificationService} from '@lc-services/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommunicationsEhrService} from '../../services/communications-ehr.service';
import {MainNavService} from '../../../../main-nav/main-nav.service';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {MainNavServiceMock} from '../../../../main-nav/main-nav.service.mock';

describe('EhrPurchaseOrderStatusComponent', () => {
  let component: EhrPurchaseOrderStatusComponent;
  let fixture: ComponentFixture<EhrPurchaseOrderStatusComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        EhrPurchaseOrderStatusComponent,
        LcElementCheckerDirective
      ],
      providers: [
        DatePipe, LoggerService, CommunicationsEhrService, UtilService, CurrencyPipe,
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: CommunicationsEhrApiService, useClass: CommunicationsEhrApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrPurchaseOrderStatusComponent);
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
