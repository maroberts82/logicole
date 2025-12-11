import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceCommunicationsComponent} from './space-communications.component';
import {SpaceService} from '../../../../services/space.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceServiceMock} from '../../../../services/space.service.mock';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {SpaceApiService} from '../../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../../services/space-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {FormsModule} from '@angular/forms';
import {SpaceLookupApiService} from '../../../../services/space-lookup-api.service';
import {SpaceLookupApiServiceMock} from '../../../../services/space-lookup-api.service.mock';

describe('SpaceCommunicationsComponent', () => {
  let component: SpaceCommunicationsComponent;
  let fixture: ComponentFixture<SpaceCommunicationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
      ],
      declarations: [
        SpaceCommunicationsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: SpaceLookupApiService, useClass: SpaceLookupApiServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceCommunicationsComponent);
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
