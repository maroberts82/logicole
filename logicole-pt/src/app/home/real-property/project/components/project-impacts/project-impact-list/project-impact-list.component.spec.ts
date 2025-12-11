import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectImpactListComponent} from './project-impact-list.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../../models/project.model';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {FormsModule} from '@angular/forms';
import {ProjectService} from '../../../../services/project.service';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {ProjectLookupApiServiceMock} from '../../../../services/project-lookup-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';

describe('ProjectImpactComponent', () => {
  let component: ProjectImpactListComponent;
  let fixture: ComponentFixture<ProjectImpactListComponent>;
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
        ProjectImpactListComponent,
      ],
      providers: [
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: ProjectLookupService, useClass: ProjectLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectImpactListComponent);
    loggerService = TestBed.inject(LoggerService);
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
