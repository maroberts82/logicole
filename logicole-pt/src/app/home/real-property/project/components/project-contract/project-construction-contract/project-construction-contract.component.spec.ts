import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectConstructionContractComponent} from './project-construction-contract.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../../models/project.model';
import {runA11yTests} from '../../../../../../spec-helper/a11y-tests.spec';
import {LoginService, NotificationService} from '../../../../../../services/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {FormsModule} from '@angular/forms';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';
import {CurrencyPipe} from '@angular/common';

describe('ProjectConstructionContractComponent', () => {
  let component: ProjectConstructionContractComponent;
  let fixture: ComponentFixture<ProjectConstructionContractComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule
      ],
      declarations: [
        ProjectConstructionContractComponent,
        LcElementCheckerDirective
      ],
      providers: [
        CurrencyPipe,
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectConstructionContractComponent);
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

