import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PurchaseCardNewComponent} from './purchase-card-new.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {CurrencyPipe} from '@angular/common';
import {NotificationService, ProfileApiService, ProfileService, StateNavigationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {ProfileServiceMock} from '../../../services/core/profile.service.mock';
import {FinanceService} from '../services/finance.service';
import {FinanceServiceMock} from '../services/finance.service.mock';
import {FormsModule} from '@angular/forms';
import {ProfileApiServiceMock} from '../../../services/core/profile-api.service.mock';
import {FinanceAdminService} from '../services/finance-admin.service';
import {FinanceAdminServiceMock} from '../services/finance-admin.service.mock';
import {PurchaseCardApiService} from '../services/purchase-card-api.service';
import {PurchaseCardApiServiceMock} from '../services/puchase-card-api.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {LcCrossFieldValidatorDirective} from 'app/directives/lc-cross-field-validator.directive';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';


describe('PurchaseCardNewComponent', () => {
  let component: PurchaseCardNewComponent;
  let fixture: ComponentFixture<PurchaseCardNewComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        PurchaseCardNewComponent,
        LcCrossFieldValidatorDirective,
      ],
      providers: [
        CurrencyPipe,
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: FinanceService, useClass: FinanceServiceMock},
        {provide: FinanceAdminService, useClass: FinanceAdminServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PurchaseCardApiService, useClass: PurchaseCardApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PurchaseCardNewComponent);
    loggerService = TestBed.inject(LoggerService);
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
