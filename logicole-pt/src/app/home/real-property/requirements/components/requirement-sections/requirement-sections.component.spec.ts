import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Requirement} from '../../models/requirement.model';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {FormsModule} from '@angular/forms';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {RequirementSectionsComponent} from './requirement-sections.component';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {RequirementsApiServiceMock} from '../../../services/requirements-api.service.mock';

describe('RequirementSectionsComponent', () => {
  let component: RequirementSectionsComponent;
  let fixture: ComponentFixture<RequirementSectionsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        RequirementSectionsComponent,
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RequirementsApiService, useClass: RequirementsApiServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementSectionsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.requirement = new Requirement();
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
