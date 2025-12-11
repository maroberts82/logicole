import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewSpaceComponent} from './new-space.component';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../services/space.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SpaceApiService} from '../../../services/space-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {LoggerService} from '@lc-logger-service';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('NewSpaceComponent', () => {
  let component: NewSpaceComponent;
  let fixture: ComponentFixture<NewSpaceComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
      ],
      declarations: [
        NewSpaceComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewSpaceComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }), 10000);
  });
});
