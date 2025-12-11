import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {OrganizationServicesComponent} from './organization-services.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CurrencyPipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {OrganizationApiService} from '../../services/organization-api.service';
import {OrganizationApiServiceMock} from '../../services/organization-api.service.mock';
import {Organization} from '@lc-app-models';
import {of} from 'rxjs';
import {LcSwitchComponent} from '../../../../common-components/lc-switch/lc-switch.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../services/util.service';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';

describe('OrganizationServicesComponent', () => {
  let component: OrganizationServicesComponent;
  let fixture: ComponentFixture<OrganizationServicesComponent>;
  let loggerService: LoggerService;
  let organizationApiService: OrganizationApiService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot()
      ],
      declarations: [
        OrganizationServicesComponent,
        LcSwitchComponent
      ],
      providers: [
        LoggerService,
        UtilService,
        CurrencyPipe,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}

      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    organizationApiService = TestBed.inject(OrganizationApiService);
    spyOn(organizationApiService, 'getServiceProviders').and.returnValue(of([]));
    spyOn(organizationApiService, 'saveOrgServiceProviders').and.returnValue(of(new Organization()));
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(OrganizationServicesComponent);
    component = fixture.componentInstance;
    component.organization = new Organization();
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
