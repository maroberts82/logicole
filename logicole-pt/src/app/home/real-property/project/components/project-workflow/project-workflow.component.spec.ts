import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {Project} from '../../models/project.model';
import {ProjectApiServiceMock} from '../../../services/project-api.service.mock';
import {ProjectApiService} from '../../../services/project-api.service';
import {ProjectWorkflowComponent} from './project-workflow.component';
import {ProjectMilestoneComponent} from '../project-milestone/project-milestone.component';
import {HttpTestModule} from '@lc-test-modules';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('ProjectWorkflowComponent', () => {
  let component: ProjectWorkflowComponent;
  let fixture: ComponentFixture<ProjectWorkflowComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
        HttpTestModule.forRoot(),
      ],
      declarations: [ProjectWorkflowComponent, ProjectMilestoneComponent],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProjectApiService, useClass: ProjectApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectWorkflowComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.project = new Project({id: '123', comments: []} as Project);
    fixture.detectChanges();
  });

  afterEach(() => {
    loggerService = null;
    component = null;
    fixture = null;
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
