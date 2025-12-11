import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ProjectImpactOccupantsComponent} from './project-impact-occupants.component';
import {ProjectService} from '../../../../../services/project.service';
import {ProjectServiceMock} from '../../../../../services/project.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {runA11yTests} from '../../../../../../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {ProjectImpact} from '../../../../models/project-impact.model';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';

describe('ProjectImpactOccupantsComponent', () => {
  let component: ProjectImpactOccupantsComponent;
  let fixture: ComponentFixture<ProjectImpactOccupantsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [ProjectImpactOccupantsComponent],
      providers: [
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectImpactOccupantsComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    fixture.detectChanges();
    component.impact = new ProjectImpact();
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
