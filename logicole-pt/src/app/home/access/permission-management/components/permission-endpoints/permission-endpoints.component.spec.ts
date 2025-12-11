import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {PermissionEndpointsComponent} from './permission-endpoints.component';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CurrencyPipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PermissionApiService} from '../../services/permission-api.service';
import {PermissionApiServiceMock} from '../../services/permission-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionDetailed} from '../../../../../models/permission-detailed.model';
import {UtilService} from '../../../../../services/util.service';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('PermissionEndpointsComponent', () => {
  let component: PermissionEndpointsComponent;
  let fixture: ComponentFixture<PermissionEndpointsComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        LcSwitchComponent,
        PermissionEndpointsComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        UtilService,
        CurrencyPipe,
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(PermissionEndpointsComponent);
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
