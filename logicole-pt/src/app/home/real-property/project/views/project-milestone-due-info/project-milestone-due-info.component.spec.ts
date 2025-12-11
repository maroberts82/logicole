import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ProjectMilestoneDueInfoComponent} from './project-milestone-due-info.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {ReactiveFormsModule} from '@angular/forms';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {ProjectApiService} from '../../../services/project-api.service';
import {ProjectApiServiceMock} from '../../../services/project-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ProjectMilestoneDueInfoComponent', () => {
  let component: ProjectMilestoneDueInfoComponent;
  let fixture: ComponentFixture<ProjectMilestoneDueInfoComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        ReactiveFormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        ProjectMilestoneDueInfoComponent
      ],
      providers: [
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: ProjectApiService, useClass: ProjectApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectMilestoneDueInfoComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});

