import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SpaceOccupancyComponent} from './space-occupancy.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {SpaceService} from '../../../../services/space.service';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {SpaceApiService} from '../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('SpaceOccupancyComponent', () => {
  let component: SpaceOccupancyComponent;
  let fixture: ComponentFixture<SpaceOccupancyComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
      ],
      declarations: [
        SpaceOccupancyComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceOccupancyComponent);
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
