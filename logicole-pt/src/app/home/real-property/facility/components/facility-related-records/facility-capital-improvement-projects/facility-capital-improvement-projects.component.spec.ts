import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityCapitalImprovementProjectsComponent} from './facility-capital-improvement-projects.component';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {ProjectApiService} from '../../../../services/project-api.service';
import {ProjectApiServiceMock} from '../../../../services/project-api.service.mock';
import {ProjectService} from '../../../../services/project.service';
import {ProjectServiceMock} from '../../../../services/project.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {CommonComponentsModule} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {Facility} from '../../../../models/facility.model';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('FacilityCapitalImprovementProjectsComponent', () => {
  let component: FacilityCapitalImprovementProjectsComponent;
  let fixture: ComponentFixture<FacilityCapitalImprovementProjectsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule
      ],
      declarations: [
        FacilityCapitalImprovementProjectsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: ProjectApiService, useClass: ProjectApiServiceMock},
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityCapitalImprovementProjectsComponent);
    component = fixture.componentInstance;
    component.facility = new Facility();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));

});
