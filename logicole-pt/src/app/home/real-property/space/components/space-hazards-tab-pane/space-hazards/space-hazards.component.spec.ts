import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceService} from '../../../../services/space.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SpaceApiService} from '../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SpaceHazardsComponent} from './space-hazards.component';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('SpaceHazardsComponent', () => {
  let component: SpaceHazardsComponent;
  let fixture: ComponentFixture<SpaceHazardsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
      ],
      declarations: [
        SpaceHazardsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceHazardsComponent);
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
