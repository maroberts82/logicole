import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceWorkOrdersComponent} from './space-work-orders.component';
import {SpaceService} from '../../../../services/space.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {FormsModule} from '@angular/forms';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';

describe('SpaceWorkOrdersComponent', () => {
  let component: SpaceWorkOrdersComponent;
  let fixture: ComponentFixture<SpaceWorkOrdersComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SpaceWorkOrdersComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceWorkOrdersComponent);
    component = fixture.componentInstance;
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
