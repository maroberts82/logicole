import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {InvitationManagementDashboardComponent} from './invitation-management-dashboard.component';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {DashboardService} from '../../services/dashboard.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {PermissionApiService} from '../../../access/permission-management/services/permission-api.service';
import {PermissionApiServiceMock} from '../../../access/permission-management/services/permission-api.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('InvitationManagementDashboardComponent', () => {
  let component: InvitationManagementDashboardComponent;
  let fixture: ComponentFixture<InvitationManagementDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule
      ],
      declarations: [InvitationManagementDashboardComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InvitationManagementDashboardComponent);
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
