import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcExportFileComponent as LcExportFileComponent} from './lc-export-file.component';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CurrencyPipe} from '@angular/common';

describe('LcExportFileComponent', () => {
  let component: LcExportFileComponent;
  let fixture: ComponentFixture<LcExportFileComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NgxBootstrapModule.forRoot()],
      declarations: [LcExportFileComponent],
      providers: [LoggerService, CurrencyPipe]
    });
    loggerService = TestBed.inject(LoggerService);
    }));

    beforeEach(() => {
        fixture = TestBed.createComponent(LcExportFileComponent);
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
