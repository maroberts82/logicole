import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {TrainingComponent} from './training.component';
import {LoggerService, LoginService} from '@lc-services/*';
import {LcButtonComponent, LcCurrencyInputComponent, LcNumberInputComponent, LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {RequestService} from '../../../services/request.service';
import {RequestApiService} from '../../../services/request-api.service';
import {RequestServiceMock} from '../../../services/request.service.mock';
import {RequestApiServiceMock} from '../../../services/request-api.service.mock';
import {CurrentUserProfile} from '../../../../../../models/current-user-profile.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {of} from 'rxjs';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginServiceMock} from '../../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';

describe('TrainingComponent', () => {
  let component: TrainingComponent;
  let fixture: ComponentFixture<TrainingComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        TrainingComponent,
        LcSelectInputComponent,
        LcNumberInputComponent,
        LcCurrencyInputComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock}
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
    spyOn(requestApiService, 'getTraineeTypes').and.returnValue(of([]));
    spyOn(requestApiService, 'getTrainingLocations').and.returnValue(of());
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(TrainingComponent);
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
