import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcButtonComponent, LcDataWrapperComponent, LcTextInputComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {FloorPlanLayerComponent} from './floor-plan-layer.component';
import {DrawingLookupApiService} from '../../../../../../services/drawing-lookup-api.service';
import {DrawingLookupApiServiceMock} from '../../../../../../services/drawing-lookup-api.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('FloorPlanLayerComponent', () => {
  let component: FloorPlanLayerComponent;
  let fixture: ComponentFixture<FloorPlanLayerComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        FloorPlanLayerComponent,
        LcButtonComponent,
        LcDataWrapperComponent,
        LcElementCheckerDirective,
        LcTextInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: DrawingLookupApiService, useClass: DrawingLookupApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FloorPlanLayerComponent);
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
