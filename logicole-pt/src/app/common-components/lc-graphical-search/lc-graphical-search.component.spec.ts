import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {runA11yTests} from '../../spec-helper/a11y-tests.spec';
import {LcGraphicalSearchComponent} from './lc-graphical-search.component';
import {StateNavigationService} from '../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../services/state-navigation.service.mock';
import {PipesModule} from '../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {LcFloorPlanViewerComponent} from '../lc-floor-plan-viewer/lc-floor-plan-viewer.component';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {FloorPlanApiService} from '../../services/floor-plan-api.service';
import {FloorPlanApiServiceMock} from '../../services/floor-plan-api.service.mock';
import {FileManagerService} from '../../services/file-manager.service';
import {FileManagerServiceMock} from '../../services/file-manager.service.mock';
import {NotificationService} from '../../services/core';
import {NotificationServiceMock} from '../../services/core/notification.service.mock';
import {LoaderService} from '../../services/loader.service';
import {HttpTestModule} from '@lc-test-modules';

describe('LcGraphicalSearchComponent', () => {
  let component: LcGraphicalSearchComponent;
  let fixture: ComponentFixture<LcGraphicalSearchComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        HttpTestModule,
        NgxBootstrapModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        LcButtonComponent,
        LcDataWrapperComponent,
        LcFloorPlanViewerComponent,
        LcGraphicalSearchComponent
      ],
      providers: [
        LoaderService,
        LoggerService,
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: FloorPlanApiService, useClass: FloorPlanApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcGraphicalSearchComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
