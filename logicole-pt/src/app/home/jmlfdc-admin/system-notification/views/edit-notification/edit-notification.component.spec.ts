import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {EditNotificationComponent} from './edit-notification.component';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {FormBuilder, FormsModule, ReactiveFormsModule} from '@angular/forms';
import {SystemNotificationService} from '../../services/system-notification.service';
import {SystemNotificationApiService} from '../../services/system-notification-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {SystemNotification} from '../../models/system-notification';
import {JmlfdcAdminService} from '../../../jmlfdc-admin-service.service';
import {SystemNotificationApiServiceMock} from '../../services/system-notification-api.service.mock';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StorageService} from '../../../../../services/storage.service';
import {WindowService} from '../../../../../services/window.service';
import {WindowServiceMock} from '../../../../../services/window.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';

describe('EditNotificationComponent', () => {
  let component: EditNotificationComponent;
  let fixture: ComponentFixture<EditNotificationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ReactiveFormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [EditNotificationComponent],
      providers: [
        LoggerService, JmlfdcAdminService, FormBuilder, SystemNotificationService,
        StorageService, UtilService, CurrencyPipe,
        {provide: WindowService, useClass: WindowServiceMock},
        {provide: SystemNotificationApiService, useClass: SystemNotificationApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {

    fixture = TestBed.createComponent(EditNotificationComponent);
    component = fixture.componentInstance;

    component.systemNotification = new SystemNotification();
    component.bsRangeValue = [new Date(component.systemNotification.startDate),
      new Date(component.systemNotification.endDate)];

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
