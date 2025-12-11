import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RequestInfoComponent} from './request-info.component';
import {LoggerService, LoginService} from '@lc-services/*';
import {LcDateInputComponent, LcSelectInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {CurrentUserProfile} from '../../../../../../models/current-user-profile.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {of} from 'rxjs';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';

describe('RequestInfoComponent', () => {
  let component: RequestInfoComponent;
  let fixture: ComponentFixture<RequestInfoComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        BsDatepickerModule.forRoot()
      ],
      declarations: [
        RequestInfoComponent,
        LcTextInputComponent,
        LcSelectInputComponent,
        LcTextAreaInputComponent,
        LcDateInputComponent
      ],
      providers: [
        HttpClient, HttpHandler, LoggerService, CurrencyPipe,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);

    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
    const requestService: RequestService = TestBed.inject(RequestService);
    requestService.startNewEquipmentRequest();
    const requestApiService = TestBed.inject(RequestApiService);
    spyOn(requestApiService, 'getEquipmentRequestTypes').and.returnValue(of([]));
    spyOn(requestApiService, 'getEquipmentRequestReasons').and.returnValue(of([]));
    spyOn(requestApiService, 'getCriticalCodes').and.returnValue(of([{
      criticalCodes: []
    }]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RequestInfoComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }), 10000);
});
