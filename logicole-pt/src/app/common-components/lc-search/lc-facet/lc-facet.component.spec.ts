import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcFacetComponent} from './lc-facet.component';
import {FormsModule} from '@angular/forms';
import {FacetConfiguration} from '@lc-app-models';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcFacetComponent', () => {
  let component: LcFacetComponent;
  let fixture: ComponentFixture<LcFacetComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot(), BrowserAnimationsModule],
      providers: [LoggerService],
      declarations: [LcFacetComponent]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcFacetComponent);
    component = fixture.componentInstance;
    component.configuration = new FacetConfiguration();
    component.facetOptions = [];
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
