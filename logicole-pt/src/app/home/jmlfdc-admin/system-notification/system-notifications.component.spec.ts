import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {SystemNotificationsComponent} from './system-notifications.component';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {SystemNotificationService} from './services/system-notification.service';
import {SystemNotificationApiService} from './services/system-notification-api.service';
import {PipesModule} from '../../../pipes/pipes.module';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SystemNotificationApiServiceMock} from './services/system-notification-api.service.mock';
import {FormsModule} from '@angular/forms';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StorageService} from '../../../services/storage.service';
import {WindowService} from '../../../services/window.service';
import {WindowServiceMock} from '../../../services/window.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {NgxBootstrapModule} from '../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('SystemNotificationsComponent', () => {
  let component: SystemNotificationsComponent;
  let fixture: ComponentFixture<SystemNotificationsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule,
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        SystemNotificationsComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, SystemNotificationService, StorageService, UtilService, CurrencyPipe,
        ArraySortPipePipe, StringArrayCaseInsensitiveSortPipe,
        {provide: SystemNotificationApiService, useClass: SystemNotificationApiServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SystemNotificationsComponent);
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
