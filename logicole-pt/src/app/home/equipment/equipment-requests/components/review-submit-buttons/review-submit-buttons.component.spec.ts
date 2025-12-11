import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ReviewSubmitButtonsComponent} from './review-submit-buttons.component';
import {PermissionService} from '../../../../../services/permission.service';
import {RequestService} from '../../services/request.service';
import {RequestApiService} from '../../services/request-api.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {LoginService} from '../../../../../services/core';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';

describe('ReviewSubmitButtonsComponent', () => {
  let component: ReviewSubmitButtonsComponent;
  let fixture: ComponentFixture<ReviewSubmitButtonsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ReviewSubmitButtonsComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        PermissionService
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReviewSubmitButtonsComponent);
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
