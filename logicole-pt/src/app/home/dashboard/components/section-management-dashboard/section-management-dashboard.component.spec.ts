import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionApiService} from '../../../access/permission-management/services/permission-api.service';
import {PermissionApiServiceMock} from '../../../access/permission-management/services/permission-api.service.mock';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {DashboardService} from '../../services/dashboard.service';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {SectionManagementDashboardComponent} from './section-management-dashboard.component';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {SectionService} from '../../../real-property/services/section.service';
import {SectionServiceMock} from '../../../real-property/services/section.service.mock';

describe('SectionManagementDashboardComponent', () => {
  let component: SectionManagementDashboardComponent;
  let fixture: ComponentFixture<SectionManagementDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule
      ],
      declarations: [SectionManagementDashboardComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SectionService, useClass: SectionServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SectionManagementDashboardComponent);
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
