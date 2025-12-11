import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ProjectFundingComponent } from './project-funding.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CurrencyPipe} from '@angular/common';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {AuthenticationService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../services/loader.service';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {Project} from '../../models/project.model';
import {ProjectService} from '../../../services/project.service';
import {ProjectServiceMock} from '../../../services/project.service.mock';

describe('ProjectFundingComponent', () => {
  let component: ProjectFundingComponent;
  let fixture: ComponentFixture<ProjectFundingComponent>;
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
    fixture = TestBed.createComponent(ProjectFundingComponent);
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
