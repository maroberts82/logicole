import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {UserRequestManagementDashboardComponent} from './user-request-management-dashboard.component';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UserRequestApiService} from '../../../access/user-request-management/services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../../access/user-request-management/services/user-request-api.service.mock';
import {UserRequestManagementService} from '../../../access/user-request-management/services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../access/user-request-management/services/user-request-management-service.mock';

describe('UserRequestManagementDashboardComponent', () => {
  let component: UserRequestManagementDashboardComponent;
  let fixture: ComponentFixture<UserRequestManagementDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule
      ],
      declarations: [UserRequestManagementDashboardComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(UserRequestManagementDashboardComponent);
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
