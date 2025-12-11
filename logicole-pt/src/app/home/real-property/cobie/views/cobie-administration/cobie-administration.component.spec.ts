import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {PipesModule} from 'app/pipes/pipes.module';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {FileManagerService} from 'app/services/file-manager.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FileManagerServiceMock} from 'app/services/file-manager.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {UtilServiceMock} from 'app/services/util.service.mock';
import {UtilService} from 'app/services/util.service';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SearchUtilityServiceMock} from '../../../../../services/search-utility.service.mock';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {COBieApiService} from '../../../services/cobie-api.service';
import {COBieApiServiceMock} from '../../../services/cobie-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {COBieAdministrationComponent} from './cobie-administration.component';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';

describe('COBieAdministrationComponent', () => {
  let component: COBieAdministrationComponent;
  let fixture: ComponentFixture<COBieAdministrationComponent>;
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
        COBieAdministrationComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        SidePanelService,
        {provide: COBieApiService, useClass: COBieApiServiceMock},
        {provide: FileManagerService, useClass: FileManagerServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: SearchUtilityService, useClass: SearchUtilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: WindowService, useClass: WindowServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(COBieAdministrationComponent);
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
