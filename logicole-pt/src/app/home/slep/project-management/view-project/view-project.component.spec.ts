import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ViewProjectComponent} from './view-project.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ProjectManagementApiService} from '../services/project-management-api.service';
import {ProjectManagementStateService} from '../services/project-management-state.service';
import {SlepApiService} from '../../services/slep-api.service';
import {SlepApiMockService} from '../../services/slep-api-mock.service';
import {ProjectManagementApiMockService} from '../services/project-management-api-mock.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {Transition} from '@uirouter/core';
import {PipesModule} from '../../../../pipes/pipes.module';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DatePipe} from '@angular/common';

describe('ViewProjectComponent', () => {
  let component: ViewProjectComponent;
  let fixture: ComponentFixture<ViewProjectComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule, PipesModule.forRoot() ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      declarations: [ ViewProjectComponent ],
      providers: [
        LoggerService, ProjectManagementStateService, DatePipe,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProjectManagementApiService, useClass: ProjectManagementApiMockService},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SlepApiService, useClass: SlepApiMockService},
        {provide: Transition, useValue: { params: function () { return {slepProject: '123'}; }}}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ViewProjectComponent);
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
