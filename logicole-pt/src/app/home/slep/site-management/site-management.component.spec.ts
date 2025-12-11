import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {SlepSiteManagementComponent} from './site-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SiteManagementApiService} from './services/site-management-api.service';
import {SiteManagementStateService} from './services/site-management-state.service';
import {SlepApiService} from '../services/slep-api.service';
import {SlepApiMockService} from '../services/slep-api-mock.service';
import {SiteManagementApiMockService} from './services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('SlepSiteManagementComponent', () => {
  let component: SlepSiteManagementComponent;
  let fixture: ComponentFixture<SlepSiteManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      declarations: [ SlepSiteManagementComponent ],
      providers: [
        LoggerService, SiteManagementStateService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SlepSiteManagementComponent);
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
