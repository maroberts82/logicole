import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CurrencyPipe} from '@angular/common';
import {LoggerService, NotificationService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {PermissionBiReportsComponent} from './permission-bi-reports.component';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';

describe('PermissionBiReportsComponent', () => {
  let component: PermissionBiReportsComponent;
  let fixture: ComponentFixture<PermissionBiReportsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        PermissionBiReportsComponent,
        LcSwitchComponent
      ],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PermissionBiReportsComponent);
    component = fixture.componentInstance;
    component.permission = new PermissionDetailed();
    fixture.detectChanges();
    loggerService = TestBed.inject(LoggerService);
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
