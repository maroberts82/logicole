import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcButtonGroupComponent} from './lc-button-group.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';

describe('LcButtonGroupComponent', () => {
  let component: LcButtonGroupComponent;
  let fixture: ComponentFixture<LcButtonGroupComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NgxBootstrapModule.forRoot()],
      declarations: [LcButtonGroupComponent],
      providers: [
        LoggerService
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcButtonGroupComponent);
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
          loggerService.error(`${error}`);
        });
    }));
  });


});
