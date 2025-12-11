import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcFloorPlanSvgComponent} from './lc-floor-plan-svg.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {FloorPlanApiService} from '../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../services/floor-plan-api.service.mock';
import {DrawingLookupApiService} from '../../../services/drawing-lookup-api.service';
import {DrawingLookupApiServiceMock} from '../../../services/drawing-lookup-api.service.mock';
import {LcColorPickerComponent} from '../../form-other/lc-color-picker/lc-color-picker.component';
import {HttpClientModule} from '@angular/common/http';
import {LoaderService} from '../../../services/loader.service';
import {HttpTestModule} from '@lc-test-modules';

describe('LcFloorPlanSvgComponent', () => {
  let component: LcFloorPlanSvgComponent;
  let fixture: ComponentFixture<LcFloorPlanSvgComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        HttpTestModule,
        PipesModule.forRoot()
      ],
      declarations: [
        LcFloorPlanSvgComponent,
        LcColorPickerComponent
      ],
      providers: [
        LoaderService,
        LoggerService,
        {provide: DrawingLookupApiService, useClass: DrawingLookupApiServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcFloorPlanSvgComponent);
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
