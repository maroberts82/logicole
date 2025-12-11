import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectAdditionalDetailsComponent} from './project-additional-details.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {AuthenticationService, NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {ProjectLookupApiServiceMock} from '../../../services/project-lookup-api.service.mock';
import {ProjectLookupApiService} from '../../../services/project-lookup-api.service';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {ProjectApiService} from '../../../services/project-api.service';
import {ProjectApiServiceMock} from '../../../services/project-api.service.mock';
import {DatePipe} from '@angular/common';
import {Project} from '../../models/project.model';

describe('ProjectAdditionalDetailsComponent', () => {
  let component: ProjectAdditionalDetailsComponent;
  let fixture: ComponentFixture<ProjectAdditionalDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        ProjectAdditionalDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        DatePipe,
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: ProjectApiService, useClass: ProjectApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: ProjectLookupApiService, useClass: ProjectLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectAdditionalDetailsComponent);
    component = fixture.componentInstance;
    component.project = new Project({projectClassification: {typeRefList: []}} as any);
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

