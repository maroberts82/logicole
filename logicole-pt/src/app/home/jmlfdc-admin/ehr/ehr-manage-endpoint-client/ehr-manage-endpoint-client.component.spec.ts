import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrManageEndpointClientComponent} from './ehr-manage-endpoint-client.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {CommunicationsEhrApiServiceMock} from '../../../communications/ehr-messages/services/communications-ehr-api.service.mock';
import {CommunicationsEhrApiService} from '../../../communications/ehr-messages/services/communications-ehr-api.service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {FormsModule} from '@angular/forms';
import {NotificationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';

describe('EhrManageEndpointClientComponent', () => {
  let component: EhrManageEndpointClientComponent;
  let fixture: ComponentFixture<EhrManageEndpointClientComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [EhrManageEndpointClientComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: CommunicationsEhrApiService, useClass: CommunicationsEhrApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrManageEndpointClientComponent);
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
