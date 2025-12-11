import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {ProjectImpactDetailsComponent} from './project-impact-details.component';
import {runA11yTests} from '../../../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {ProjectService} from '../../../../../services/project.service';
import {ProjectServiceMock} from '../../../../../services/project.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ProjectLookupService} from '../../../../../services/project-lookup.service';
import {ProjectLookupServiceMock} from '../../../../../services/project-lookup.service.mock';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {DatePipe} from '@angular/common';
import {ProjectImpact} from '../../../../models/project-impact.model';

describe('ProjectImpactDetailsComponent', () => {
  let component: ProjectImpactDetailsComponent;
  let fixture: ComponentFixture<ProjectImpactDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [ ProjectImpactDetailsComponent ],
      providers: [
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: ProjectLookupService, useClass: ProjectLookupServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        DatePipe
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectImpactDetailsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
    component.impact = new ProjectImpact();
    component.isEditing = true;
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
