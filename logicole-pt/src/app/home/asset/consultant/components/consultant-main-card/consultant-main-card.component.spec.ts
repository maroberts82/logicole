import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import { ConsultantMainCardComponent } from './consultant-main-card.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ConsultantService} from '../../services/consultant.service';
import {ConsultantServiceMock} from '../../services/consultant.service.mock';

describe('ConsultantMainCardComponent', () => {
  let component: ConsultantMainCardComponent;
  let fixture: ComponentFixture<ConsultantMainCardComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ FormsModule ],
      declarations: [ ConsultantMainCardComponent ],
      providers: [
        LoggerService,
        {provide: ConsultantService, useClass: ConsultantServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ConsultantMainCardComponent);
    component = fixture.componentInstance;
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
          logger.error(`${error}`);
        });
    }));
  });
});
