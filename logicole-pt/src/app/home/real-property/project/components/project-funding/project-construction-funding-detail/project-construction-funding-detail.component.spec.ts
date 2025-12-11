import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProjectConstructionFundingDetailComponent} from './project-construction-funding-detail.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CurrencyPipe} from '@angular/common';
import {LoaderService} from '../../../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {AuthenticationServiceMock} from '../../../../../../services/core/authentication.service.mock';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {Project} from '../../../models/project.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {StringArrayConcatPipe} from '../../../../../../pipes/string-array-concat.pipe';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';

describe('ProjectConstructionFundingDetailComponent', () => {
  let component: ProjectConstructionFundingDetailComponent;
  let fixture: ComponentFixture<ProjectConstructionFundingDetailComponent>;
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
        StringArrayConcatPipe,
        ProjectConstructionFundingDetailComponent
      ],
      providers: [
        LoaderService, CurrencyPipe, StringArrayConcatPipe, DmlesDatePipe,
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
      .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectConstructionFundingDetailComponent);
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
