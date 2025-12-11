import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectAssociatedRequirementsComponent} from './project-associated-requirements.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../../models/project.model';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {RequirementsApiService} from '../../../../services/requirements-api.service';
import {RequirementsApiServiceMock} from '../../../../services/requirements-api.service.mock';
import {RequirementsService} from '../../../../services/requirements.service';
import {RequirementServiceMock} from '../../../../services/requirements.service.mock';

describe('ProjectAssociatedRequirementsComponent', () => {
  let component: ProjectAssociatedRequirementsComponent;
  let fixture: ComponentFixture<ProjectAssociatedRequirementsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        ProjectAssociatedRequirementsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: RequirementsApiService, useClass: RequirementsApiServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectAssociatedRequirementsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.project = new Project();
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
