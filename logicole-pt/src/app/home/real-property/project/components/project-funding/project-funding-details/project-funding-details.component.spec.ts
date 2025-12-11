import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ProjectFundingDetailsComponent } from './project-funding-details.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {ProjectFundingComponent} from '../project-funding.component';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {CurrencyPipe} from '@angular/common';
import {LoaderService} from '../../../../../../services/loader.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {AuthenticationService, NotificationService} from '../../../../../../services/core';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../../models/project.model';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';

describe('ProjectFundingDetailsComponent', () => {
  let component: ProjectFundingDetailsComponent;
  let fixture: ComponentFixture<ProjectFundingDetailsComponent>;
  let loggerService: LoggerService;


  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        FormsModule,
        HttpClientTestingModule,
        BrowserAnimationsModule
      ],
      declarations: [
        ProjectFundingComponent,
        LcElementCheckerDirective
      ],
      providers: [
        CurrencyPipe, LoaderService, DmlesDatePipe,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectFundingDetailsComponent);
    component = fixture.componentInstance;
    component.project = new Project();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});

