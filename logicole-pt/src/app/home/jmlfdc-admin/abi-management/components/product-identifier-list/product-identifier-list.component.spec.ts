import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProductIdentifierListComponent} from './product-identifier-list.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcReadonlyLabelValueComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('ProductIdentifierListComponent', () => {
  let component: ProductIdentifierListComponent;
  let fixture: ComponentFixture<ProductIdentifierListComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        ProductIdentifierListComponent,
        LcTextInputComponent,
        LcButtonComponent,
        LcReadonlyLabelValueComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProductIdentifierListComponent);
    component = fixture.componentInstance;
    component.pilDisabled = false;
    component.pilId = 'test';
    component.pilModel = [];
    component.label = 'test';
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
