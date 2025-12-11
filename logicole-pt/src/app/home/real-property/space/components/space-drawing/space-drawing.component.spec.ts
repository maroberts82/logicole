import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {SpaceDrawingComponent} from './space-drawing.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {SpaceApiService} from '../../../services/space-api.service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {FileManagerService} from '../../../../../services/file-manager.service';
import {FileManagerServiceMock} from '../../../../../services/file-manager.service.mock';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {SpaceService} from '../../../services/space.service';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('SpaceDrawingComponent', () => {
  let component: SpaceDrawingComponent;
  let fixture: ComponentFixture<SpaceDrawingComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        CommonComponentsModule.forRoot()
      ],
      declarations: [
        SpaceDrawingComponent
      ],
      providers: [
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceDrawingComponent);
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
