import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { AcquisitionContentReviewComponent } from './acquisition-content-review.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoginService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {RequestService} from '../../services/request.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiService} from '../../services/request-api.service';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('AcquisitionContentReviewComponent', () => {
  let component: AcquisitionContentReviewComponent;
  let fixture: ComponentFixture<AcquisitionContentReviewComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [AcquisitionContentReviewComponent],
      providers: [
        LoggerService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        PermissionService
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(AcquisitionContentReviewComponent);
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
  }));
});
