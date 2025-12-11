import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProjectFundingSummaryComponent} from './project-funding-summary.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../../models/project.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthenticationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {LoaderService} from '../../../../../../services/loader.service';

describe('ProjectFundingSummaryComponent', () => {
  let component: ProjectFundingSummaryComponent;
  let fixture: ComponentFixture<ProjectFundingSummaryComponent>;
  let loggerService: LoggerService;


  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpClientTestingModule
      ],
      declarations: [
        ProjectFundingSummaryComponent
      ],
      providers: [
        LoaderService,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectFundingSummaryComponent);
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
