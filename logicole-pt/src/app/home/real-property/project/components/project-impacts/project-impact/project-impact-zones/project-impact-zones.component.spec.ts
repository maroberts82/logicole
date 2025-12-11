import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ProjectImpactZonesComponent} from './project-impact-zones.component';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {ProjectService} from '../../../../../services/project.service';
import {ProjectServiceMock} from '../../../../../services/project.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {runA11yTests} from '../../../../../../../spec-helper/a11y-tests.spec';

describe('ProjectImpactZonesComponent', () => {
  let component: ProjectImpactZonesComponent;
  let fixture: ComponentFixture<ProjectImpactZonesComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [ ProjectImpactZonesComponent ],
      providers: [
        {provide: ProjectService, useClass: ProjectServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProjectImpactZonesComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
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
