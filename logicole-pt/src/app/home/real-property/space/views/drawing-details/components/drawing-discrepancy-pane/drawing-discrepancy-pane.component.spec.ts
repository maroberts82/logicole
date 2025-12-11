import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcButtonComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {DrawingDiscrepancyPaneComponent} from './drawing-discrepancy-pane.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../../../pipes/pipes.module';
import {SpaceService} from '../../../../../services/space.service';
import {SpaceServiceMock} from '../../../../../services/space.service.mock';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../../services/space-api.service.mock';
import {UtilService} from '../../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../../services/util.service.mock';
import {StateNavigationServiceMock} from '../../../../../../../services/state-navigation.service.mock';
import {DrawingService} from '../../../../../services/drawing.service';
import {DrawingServiceMock} from '../../../../../services/drawing.service.mock';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../../../../../../services/floor-plan-api.service.mock';
import {FloorService} from '../../../../../services/floor.service';
import {FloorServiceMock} from '../../../../../services/floor.service.mock';
import {DrawingDiscrepancyTableComponent} from '../drawing-discrepancy-table/drawing-discrepancy-table.component';
import {LcElementCheckerDirective} from '../../../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../../services/permission.service.mock';

describe('DrawingDiscrepancyPaneComponent', () => {
  let component: DrawingDiscrepancyPaneComponent;
  let fixture: ComponentFixture<DrawingDiscrepancyPaneComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        DrawingDiscrepancyPaneComponent,
        DrawingDiscrepancyTableComponent,
        LcButtonComponent,
        LcElementCheckerDirective
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        LoggerService,
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: FloorService, useClass: FloorServiceMock},
        {provide: DrawingService, useClass: DrawingServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DrawingDiscrepancyPaneComponent);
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
