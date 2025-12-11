import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcDataReplacementComponent} from './lc-data-replacement.component';
import {a11yTests, prettyPrintA11Y} from '../../accessibility';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';


describe('LcDataReplacementComponent', () => {
  let fixture: ComponentFixture<LcDataReplacementComponent>;
  let component: LcDataReplacementComponent;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule, NgxBootstrapModule
      ],
      declarations: [
        LcDataReplacementComponent
      ],
      providers: [
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDataReplacementComponent);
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

        });
    }));
  });
});
