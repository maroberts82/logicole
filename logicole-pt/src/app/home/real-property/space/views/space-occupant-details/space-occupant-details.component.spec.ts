import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceOccupantDetailsComponent} from './space-occupant-details.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {SpaceService} from '../../../services/space.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {SpaceApiService} from '../../../services/space-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {CommonComponentsModule} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';

describe('SpaceOccupantDetailsComponent', () => {
  let component: SpaceOccupantDetailsComponent;
  let fixture: ComponentFixture<SpaceOccupantDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [CommonComponentsModule.forRoot(),
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [
        SpaceOccupantDetailsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: StateNavigationService, StateNavigationServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceOccupantDetailsComponent);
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
