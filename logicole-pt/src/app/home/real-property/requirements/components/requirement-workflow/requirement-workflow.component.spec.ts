import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {RequirementsApiServiceMock} from '../../../services/requirements-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {Requirement} from '../../models/requirement.model';
import {RequirementWorkflowComponent} from './requirement-workflow.component';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {ProjectLookupService} from '../../../services/project-lookup.service';
import {ProjectLookupServiceMock} from '../../../services/project-lookup.service.mock';

describe('RequirementWorkflowComponent', () => {
  let component: RequirementWorkflowComponent;
  let fixture: ComponentFixture<RequirementWorkflowComponent>;
  let loggerService: LoggerService;
  let requirement: Requirement;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
        HttpClientTestingModule,
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [RequirementWorkflowComponent],
      providers: [
        SidePanelService,
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: ProjectLookupService, useClass: ProjectLookupServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequirementsApiService, useClass: RequirementsApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementWorkflowComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    requirement = new Requirement();
    requirement.id = 'id';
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
