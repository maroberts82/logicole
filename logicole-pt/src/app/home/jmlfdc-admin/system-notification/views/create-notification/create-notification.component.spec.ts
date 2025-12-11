import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CreateNotificationComponent} from './create-notification.component';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {SystemNotificationService} from '../../services/system-notification.service';
import {SystemNotificationApiService} from '../../services/system-notification-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SystemNotificationApiServiceMock} from '../../services/system-notification-api.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StorageService} from '../../../../../services/storage.service';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('CreateNotificationComponent', () => {
  let component: CreateNotificationComponent;
  let fixture: ComponentFixture<CreateNotificationComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ CreateNotificationComponent ],
      imports: [
        FormsModule,
        ReactiveFormsModule,
        NgxBootstrapModule.forRoot()
      ],
      providers: [
        LoggerService,
        SystemNotificationService, StorageService, UtilService, CurrencyPipe,
        {provide: SystemNotificationApiService, useClass: SystemNotificationApiServiceMock},
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CreateNotificationComponent);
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
