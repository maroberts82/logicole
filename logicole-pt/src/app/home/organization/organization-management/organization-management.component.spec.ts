import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {OrganizationManagementComponent} from './organization-management.component';
import {FormsModule} from '@angular/forms';
import {LoggerService, LoginService, MainNavService, NotificationService, StateNavigationService} from '@lc-services/*';
import {OrganizationService} from '../services/organization.service';
import {OrganizationApiService} from '../services/organization-api.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {OrganizationApiServiceMock} from '../services/organization-api.service.mock';
import {MainNavServiceMock} from '../../main-nav/main-nav.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {WindowService} from '../../../services/window.service';
import {WindowServiceMock} from '../../../services/window.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {OrganizationServiceMock} from '../services/organization.service.mock';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';

describe('OrganizationManagementComponent', () => {
  let component: OrganizationManagementComponent;
  let fixture: ComponentFixture<OrganizationManagementComponent>;
  let loggerService: LoggerService;
  const childComponent = jasmine.createSpyObj('orgTreeComponent', ['expandAll']);

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule
      ],
      declarations: [OrganizationManagementComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, DmlesSimpleTreeService, UtilService, CurrencyPipe,
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}

      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationManagementComponent);
    component = fixture.componentInstance;
    component.orgTreeComponent = childComponent;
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
