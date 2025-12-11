import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {BuyerAccountCreateComponent} from './buyer-account-create.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BuyerServiceMock} from '../../services/buyer.service.mock';
import {BuyerService} from '../../services/buyer.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {OrganizationService} from '../../../../services/organization.service';
import {OrganizationApiServiceMock} from '../../../../services/organization-api.service.mock';
import {Buyer} from '@lc-buyer-models';
import {CommonComponentsModule} from '@lc-common-components';
import {CurrencyPipe} from '@angular/common';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {HttpTestModule} from '@lc-test-modules';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('BuyerAccountCreateComponent', () => {
  let component: BuyerAccountCreateComponent;
  let fixture: ComponentFixture<BuyerAccountCreateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, BrowserAnimationsModule,
      CommonComponentsModule.forRoot(), HttpTestModule.forRoot()],
      providers: [LoggerService, CurrencyPipe,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: BuyerService, useClass: BuyerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: OrganizationService, useClass: OrganizationApiServiceMock}
      ],
      declarations: [BuyerAccountCreateComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BuyerAccountCreateComponent);
    component = fixture.componentInstance;
    component.buyerService.currentBuyer = new Buyer();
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
