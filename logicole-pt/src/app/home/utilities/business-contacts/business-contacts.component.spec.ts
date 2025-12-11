import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {BusinessContactsComponent} from './business-contacts.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../services/permission.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {BusinessContactsService} from './services/business-contacts.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {BusinessContactsApiService} from './services/business-contacts-api-service';
import {BusinessContactsApiServiceMock} from './services/business-contacts-api-service.mock';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe} from '@angular/common';

describe('BusinessContactsComponent', () => {
  let component: BusinessContactsComponent;
  let fixture: ComponentFixture<BusinessContactsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        BusinessContactsComponent,
        LcDataWrapperComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, BusinessContactsService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: BusinessContactsApiService, useClass: BusinessContactsApiServiceMock},
        {provide: UtilService, useClass: UtilService},
        {provide: CurrencyPipe, useClass: CurrencyPipe}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(BusinessContactsComponent);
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
