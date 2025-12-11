import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {DrawingDiscrepancyTableComponent} from './drawing-discrepancy-table.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../../../services/floor-plan-api.service.mock';
import {DrawingServiceMock} from '../../../../../services/drawing.service.mock';
import {DrawingService} from '../../../../../services/drawing.service';
import {FloorService} from '../../../../../services/floor.service';
import {FloorServiceMock} from '../../../../../services/floor.service.mock';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {SpaceService} from '../../../../../services/space.service';
import {SpaceServiceMock} from '../../../../../services/space.service.mock';
import {SpaceApiService} from '../../../../../services/space-api.service';

describe('DrawingDiscrepancyTableComponent', () => {
  let component: DrawingDiscrepancyTableComponent;
  let fixture: ComponentFixture<DrawingDiscrepancyTableComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        DrawingDiscrepancyTableComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingDiscrepancyTableComponent);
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
