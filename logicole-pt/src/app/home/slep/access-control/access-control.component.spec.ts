import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {AccessControlComponent} from './access-control.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {SlepPipesModule} from '../pipes/slep-pipes.module';
import {AccessControlApiService} from './services/access-control-api.service';
import {SlepApiService} from '../services/slep-api.service';
import {SlepApiMockService} from '../services/slep-api-mock.service';
import {AccessControlApiMockService} from './services/access-control-api-mock.service';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';
import {SiteManagementApiMockService} from '../site-management/services/site-management-api-mock.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';

describe('AccessControlComponent', () => {
  let component: AccessControlComponent;
  let fixture: ComponentFixture<AccessControlComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        SlepPipesModule
      ],
      declarations: [AccessControlComponent],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        {provide: AccessControlApiService, useClass: AccessControlApiMockService},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SiteManagementApiService, useClass: SiteManagementApiMockService},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AccessControlComponent);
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
