import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequirementJournalsComponent} from './requirement-journals.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {Requirement} from '../../models/requirement.model';
import {RequirementsService} from '../../../services/requirements.service';
import {RequirementServiceMock} from '../../../services/requirements.service.mock';

describe('RequirementJournalsComponent', () => {
  let component: RequirementJournalsComponent;
  let fixture: ComponentFixture<RequirementJournalsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
      ],
      declarations: [
        RequirementJournalsComponent,
      ],
      providers: [
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequirementsService, useClass: RequirementServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequirementJournalsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;

    const requirement = new Requirement();
    requirement.journals = [];
    component.requirement = requirement;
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
