import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AssociatedWorkOrdersComponent} from './associated-work-orders.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../../../directives/directives.module';
import {FormsModule} from '@angular/forms';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('AssociatedWorkOrdersComponent', () => {
  let component: AssociatedWorkOrdersComponent;
  let fixture: ComponentFixture<AssociatedWorkOrdersComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        DirectivesModule,
        FormsModule,
        BrowserAnimationsModule
      ],
      declarations: [AssociatedWorkOrdersComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssociatedWorkOrdersComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    runA11yTests(fixture.nativeElement, loggerService);
  }));
});
