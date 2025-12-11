import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ReviewStatusResultLabelComponent} from './review-status-result-label.component';
import {RequestService} from '../../services/request.service';
import {RequestApiService} from '../../services/request-api.service';
import {RequestServiceMock} from '../../services/request.service.mock';
import {RequestApiServiceMock} from '../../services/request-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';

describe('ReviewStatusResultLabelComponent', () => {
  let component: ReviewStatusResultLabelComponent;
  let fixture: ComponentFixture<ReviewStatusResultLabelComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ReviewStatusResultLabelComponent],
      providers: [
        LoggerService,
        {provide: RequestService, useClass: RequestServiceMock},
        {provide: RequestApiService, useClass: RequestApiServiceMock},
        DmlesDateTimePipe
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ReviewStatusResultLabelComponent);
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
