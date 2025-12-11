import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';

import {CommunicationsOutboundConfigComponent} from './communications-outbound-config.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CommunicationsOutboundService} from './services/communications-outbound.service';
import {CommunicationsTransmitApiService} from '../services/communications-transmit-api.service';

import {CommunicationsTransmitApiServiceMock} from '../services/communications-transmit-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {LcNumberInputComponent, LcTextInputComponent} from '@lc-common-components';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';

describe('CommunicationsOutboundConfigComponent', () => {
  let component: CommunicationsOutboundConfigComponent;
  let fixture: ComponentFixture<CommunicationsOutboundConfigComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot()
      ],
      declarations: [
        CommunicationsOutboundConfigComponent,
        LcNumberInputComponent,
        LcTextInputComponent,
        LcElementCheckerDirective
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        CommunicationsOutboundService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CommunicationsTransmitApiService, useClass: CommunicationsTransmitApiServiceMock},
        LoggerService,
        NotificationService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommunicationsOutboundConfigComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
