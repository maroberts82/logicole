import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FacilityReportsComponent} from './facility-reports.component';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {Transition} from '@uirouter/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('FacilityReportsComponent', () => {
  let component: FacilityReportsComponent;
  let fixture: ComponentFixture<FacilityReportsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BrowserAnimationsModule,
        PipesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [ FacilityReportsComponent ],
      providers: [
        LoggerService,
        {provide: Transition, useValue: { params: function () {} } },
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    })
    .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityReportsComponent);
    component = fixture.componentInstance;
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
