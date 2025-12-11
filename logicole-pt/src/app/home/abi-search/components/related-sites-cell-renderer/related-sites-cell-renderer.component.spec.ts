import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RelatedSitesCellRendererComponent} from './related-sites-cell-renderer.component';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';

describe('RelatedSitesCellRendererComponent', () => {
  let component: RelatedSitesCellRendererComponent;
  let fixture: ComponentFixture<RelatedSitesCellRendererComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [RelatedSitesCellRendererComponent],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RelatedSitesCellRendererComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
