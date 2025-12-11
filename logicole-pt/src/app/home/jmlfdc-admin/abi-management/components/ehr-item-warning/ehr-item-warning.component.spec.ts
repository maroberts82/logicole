import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {EhrItemWarningComponent} from './ehr-item-warning.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('EhrItemWarningComponent', () => {
  let component: EhrItemWarningComponent;
  let fixture: ComponentFixture<EhrItemWarningComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        ToastrModule.forRoot()
      ],
      declarations: [EhrItemWarningComponent],
      providers: [
        LoggerService
      ]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrItemWarningComponent);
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
