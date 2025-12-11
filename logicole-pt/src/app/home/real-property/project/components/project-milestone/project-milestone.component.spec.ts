import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ProjectMilestoneComponent} from './project-milestone.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../models/project.model';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {FormsModule} from '@angular/forms';
import {ProjectLookupApiService} from '../../../services/project-lookup-api.service';
import {ProjectLookupApiServiceMock} from '../../../services/project-lookup-api.service.mock';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ProjectMilestoneComponent', () => {
  let component: ProjectMilestoneComponent;
  let fixture: ComponentFixture<ProjectMilestoneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [
        ProjectMilestoneComponent,
      ],
      providers: [
        LoggerService,
        {provide: ProjectLookupApiService, useClass: ProjectLookupApiServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectMilestoneComponent);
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
