import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {COBieApiService} from '../../../services/cobie-api.service';
import {COBieApiServiceMock} from '../../../services/cobie-api.service.mock';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationService, StateNavigationService} from '../../../../../services/core';
import {COBieImportComponent} from './cobie-import.component';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('COBieImportComponent', () => {
  let component: COBieImportComponent;
  let fixture: ComponentFixture<COBieImportComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        COBieImportComponent
      ],
      providers: [
        LoggerService,
        {provide: COBieApiService, useClass: COBieApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(COBieImportComponent);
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
