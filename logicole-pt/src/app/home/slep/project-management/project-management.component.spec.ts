import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ProjectManagementComponent} from './project-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from './services/project-management-api.service';
import {ProjectManagementStateService} from './services/project-management-state.service';
import {ProjectManagementApiMockService} from './services/project-management-api-mock.service';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DatePipe} from '@angular/common';
import {PipesModule} from '../../../pipes/pipes.module';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';

describe('ProjectManagementComponent', () => {
  let component: ProjectManagementComponent;
  let fixture: ComponentFixture<ProjectManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule, PipesModule.forRoot() ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      declarations: [ ProjectManagementComponent ],
      providers: [
        LoggerService, ProjectManagementStateService, DatePipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectManagementApiService, useClass: ProjectManagementApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectManagementComponent);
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
