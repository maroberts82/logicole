import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProjectJournalsComponent} from './project-journals.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../models/project.model';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('ProjectJournalsComponent', () => {
  let component: ProjectJournalsComponent;
  let fixture: ComponentFixture<ProjectJournalsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
      ],
      declarations: [
        ProjectJournalsComponent,
      ],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectJournalsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;

    const project = new Project();
    project.journals = [];
    component.project = project;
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
